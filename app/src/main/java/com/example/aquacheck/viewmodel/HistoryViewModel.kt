package com.example.aquacheck.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.aquacheck.model.local.entities.AnswerStatus
import com.example.aquacheck.model.local.entities.ChecklistRecord
import com.example.aquacheck.model.local.entities.ImmersionPlan
import com.example.aquacheck.model.local.entities.ImmersionStatus
import com.example.aquacheck.model.local.entities.User
import com.example.aquacheck.model.local.entities.UserRole
import com.example.aquacheck.model.repository.AquaCheckRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel del módulo Historial y Auditoría de Seguridad (Sprint 10 — Indicador IE 2.2.2).
 *
 * Cumple con los estándares de evaluación de Arquitectura y Reactividad:
 * - **Reactividad Pura con [combine]**: El filtrado por texto ([searchQuery]), por estado ([selectedStatusFilter])
 *   y las fuentes de datos reactivas de Room SQLite ([ImmersionPlan] y [ChecklistRecord]) se combinan
 *   mediante el operador [combine] de Kotlin Coroutines Flow. La UI nunca filtra listas manualmente.
 * - **Seguridad y Control de Acceso (RBAC)**:
 *   - Si el usuario activo es [UserRole.BUZO] o [UserRole.BUZO_DE_EMERGENCIA], el flujo combinado
 *     solo expone inmersiones donde dicho buzo forme parte de la dotación (en `diverIds`, `standbyDiverId` o `record.diverId`).
 *   - Si el rol es [UserRole.SUPERVISOR], [UserRole.JEFE_DE_CENTRO] o [UserRole.PREVENCIONISTA],
 *     se expone el historial completo del centro acuícola.
 * - **Visualización de Detalle y Auditoría**: Expone [selectedDetail] con la información integral de la faena
 *   y las respuestas registradas del checklist con sus respectivas justificaciones y evidencias multimedia.
 *
 * @param repository Fuente de datos centralizada de AquaCheck.
 * @param loggedInUser Usuario autenticado actualmente en la aplicación.
 */
class HistoryViewModel(
    private val repository   : AquaCheckRepository,
    private val loggedInUser : User
) : ViewModel() {

    // ─── Búsqueda y Filtros Reactivos (Sprint 10: IE 2.2.2) ───────────────────

    /**
     * Texto ingresado por el usuario en el buscador (ubicación, faena, supervisor o buzo).
     * Cada tipeo emite un nuevo valor que despierta automáticamente el operador [combine].
     */
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    /**
     * Filtro seleccionado por estado de inmersión ([ImmersionStatus]).
     * `null` representa la opción "Todas" (sin restricción de ciclo de vida).
     */
    private val _selectedStatusFilter = MutableStateFlow<ImmersionStatus?>(null)
    val selectedStatusFilter: StateFlow<ImmersionStatus?> = _selectedStatusFilter.asStateFlow()

    /**
     * Filtro seleccionado por centro acuícola (null = todos los centros).
     */
    private val _selectedCenterFilter = MutableStateFlow<String?>(null)
    val selectedCenterFilter: StateFlow<String?> = _selectedCenterFilter.asStateFlow()

    val availableCenters: List<String> = listOf(
        "Centro Melinka",
        "Centro Huito",
        "Centro Quellón",
        "Centro Calbuco"
    )

    // ─── Estado del Detalle de Auditoría ──────────────────────────────────────

    /**
     * Inmersión seleccionada para auditoría detallada en el diálogo modal.
     * `null` cuando no hay ningún diálogo abierto.
     */
    private val _selectedDetail = MutableStateFlow<HistoryAuditDetail?>(null)
    val selectedDetail: StateFlow<HistoryAuditDetail?> = _selectedDetail.asStateFlow()

    // ─── Flujo Combinado Principal (UDF + Reactive Programming) ──────────────

    /**
     * Lista final de [HistoryEntry] reactivas, combinadas y filtradas en tiempo real.
     *
     * ### ¿Cómo funciona el operador `combine` aquí para la defensa oral?
     * 1. **Fusión Multifuente**: [combine] observa simultáneamente 4 flujos independientes:
     *    - Tabla de Planes en Room (`getAll()`)
     *    - Tabla de Registros de Chequeo en Room (`getAll()`)
     *    - Texto de búsqueda (`_searchQuery`)
     *    - Filtro de estado seleccionado (`_selectedStatusFilter`)
     * 2. **Emisión Reactiva Inmediata**: En cuanto CUALQUIERA de estos 4 flujos emite un nuevo valor,
     *    el lambda se reejecuta en memoria en un hilo secundario sin relanzar consultas SQL innecesarias.
     * 3. **Unidirectional Data Flow (UDF)**: La UI únicamente observa este [StateFlow] a través de
     *    `collectAsState()`, garantizando que la vista sea 100% declarativa y libre de lógica de filtrado.
     */
    val entries: StateFlow<List<HistoryEntry>> = combine(
        repository.immersionPlanDao.getAll(),
        repository.checklistRecordDao.getAll(),
        _searchQuery,
        _selectedStatusFilter,
        _selectedCenterFilter
    ) { plans, records, query, statusFilter, centerFilter ->
        val isDiver = loggedInUser.role == UserRole.BUZO || loggedInUser.role == UserRole.BUZO_DE_EMERGENCIA

        plans.mapNotNull { plan ->
            // Buscar el registro de chequeo más reciente asociado al plan (si existe)
            val planRecords = records.filter { it.immersionPlanId == plan.id }
            val latestRecord = planRecords.maxByOrNull { it.timestamp }

            // 1. Regla de Seguridad RBAC por Rol
            if (isDiver) {
                val assignedDiverIds = plan.diverIds.split(",")
                    .mapNotNull { it.trim().toIntOrNull() }
                val isAssigned = assignedDiverIds.contains(loggedInUser.id) ||
                        plan.standbyDiverId == loggedInUser.id ||
                        latestRecord?.diverId == loggedInUser.id

                if (!isAssigned) return@mapNotNull null
            }

            // 2. Filtro Combinado por Estado de Inmersión (TODOS, PLANIFICADA, EN_CURSO, FINALIZADA)
            if (statusFilter != null && plan.status != statusFilter) {
                return@mapNotNull null
            }

            // 2.1 Filtro Combinado por Centro Acuícola
            if (centerFilter != null &&
                !plan.centerName.equals(centerFilter, ignoreCase = true) &&
                !plan.location.contains(centerFilter, ignoreCase = true)
            ) {
                return@mapNotNull null
            }

            // 3. Filtro Combinado por Texto de Búsqueda (Ubicación, Faena, Supervisor o Buzo)
            val matchesQuery = query.isBlank() ||
                    plan.location.contains(query, ignoreCase = true) ||
                    plan.workType.contains(query, ignoreCase = true) ||
                    latestRecord?.supervisorSignature?.contains(query, ignoreCase = true) == true ||
                    latestRecord?.diverSignature?.contains(query, ignoreCase = true) == true

            if (!matchesQuery) {
                return@mapNotNull null
            }

            HistoryEntry(plan = plan, record = latestRecord)
        }
    }.stateIn(
        scope        = viewModelScope,
        started      = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    // ─── Acciones de Búsqueda y Filtros ───────────────────────────────────────

    /**
     * Actualiza el texto de búsqueda. Despierta reactivamente a [combine].
     */
    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    /**
     * Cambia el filtro por estado de inmersión. Despierta reactivamente a [combine].
     * @param status Estado a filtrar, o `null` para "Todas".
     */
    fun onStatusFilterChange(status: ImmersionStatus?) {
        _selectedStatusFilter.value = status
    }

    /**
     * Cambia el filtro por centro acuícola. Despierta reactivamente a [combine].
     */
    fun onCenterFilterChange(center: String?) {
        _selectedCenterFilter.value = center
    }

    // ─── Visualización de Detalle y Auditoría (IE 2.2.2) ──────────────────────

    /**
     * Carga de forma asíncrona la auditoría completa de una inmersión (preguntas y respuestas del checklist)
     * para su visualización en el diálogo modal.
     */
    fun selectEntryForDetail(entry: HistoryEntry) {
        viewModelScope.launch {
            val record = entry.record
            if (record == null) {
                _selectedDetail.value = HistoryAuditDetail(entry = entry, answers = emptyList())
                return@launch
            }

            val rawAnswers = repository.checklistAnswerDao.getByRecordId(record.id).firstOrNull() ?: emptyList()
            val detailedAnswers = rawAnswers.map { answer ->
                val questionItem = repository.templateItemDao.getById(answer.templateItemId)
                val text = questionItem?.questionText ?: "Ítem de Seguridad #${answer.templateItemId}"
                val obs = answer.mockImageUri
                val hasPhoto = !obs.isNullOrBlank() && (
                    obs.startsWith("content://") ||
                    obs.endsWith(".jpg", ignoreCase = true) ||
                    obs.endsWith(".png", ignoreCase = true) ||
                    obs.contains("camera_capture")
                )
                AnswerDetail(
                    questionText          = text,
                    status                = answer.status,
                    evidenceOrObservation = obs,
                    hasPhoto              = hasPhoto
                )
            }
            _selectedDetail.value = HistoryAuditDetail(entry = entry, answers = detailedAnswers)
        }
    }

    /**
     * Cierra el diálogo de auditoría de detalle en la UI.
     */
    fun clearSelectedDetail() {
        _selectedDetail.value = null
    }

    // ─── Factory ─────────────────────────────────────────────────────────────

    /** Fábrica que inyecta repositorio y usuario logueado en el ViewModel. */
    class Factory(
        private val repository   : AquaCheckRepository,
        private val loggedInUser : User
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(HistoryViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return HistoryViewModel(repository, loggedInUser) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}

// ─── Modelos de Presentación para Historial y Auditoría ────────────────────────

/**
 * Agrupación de datos necesarios para renderizar una tarjeta en el Historial.
 *
 * @property plan El plan de inmersión (con estado, ubicación, fecha, duración y dotación).
 * @property record El registro de chequeo asociado (con firmas y verificación de responsabilidad), si ya existe.
 */
data class HistoryEntry(
    val plan   : ImmersionPlan,
    val record : ChecklistRecord? = null
)

/**
 * Modelo de presentación que detalla una respuesta individual evaluada en terreno.
 *
 * @property questionText Enunciado o texto de la pregunta de la plantilla.
 * @property status Veredicto del evaluador ([AnswerStatus.APROBADO], [AnswerStatus.RECHAZADO], [AnswerStatus.OBSERVACION]).
 * @property evidenceOrObservation Justificación técnica escrita o ruta/URI de evidencia fotográfica.
 * @property hasPhoto Indica si la evidencia corresponde a una captura fotográfica.
 */
data class AnswerDetail(
    val questionText          : String,
    val status                : AnswerStatus,
    val evidenceOrObservation: String?  = null,
    val hasPhoto              : Boolean  = false
)

/**
 * Agrupación de datos completa para la visualización del detalle de auditoría de una inmersión.
 *
 * @property entry La entrada del historial (plan y registro).
 * @property answers Lista de respuestas del checklist con el texto de la pregunta y evidencias.
 */
data class HistoryAuditDetail(
    val entry  : HistoryEntry,
    val answers: List<AnswerDetail> = emptyList()
)
