package com.example.aquacheck.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.aquacheck.model.domain.SafetyAnswerInput
import com.example.aquacheck.model.domain.SafetyTrafficLightEngine
import com.example.aquacheck.model.domain.TrafficLightColor
import com.example.aquacheck.model.domain.TrafficLightEvaluation
import com.example.aquacheck.model.local.entities.AnswerStatus
import com.example.aquacheck.model.local.entities.ChecklistAnswer
import com.example.aquacheck.model.local.entities.ChecklistRecord
import com.example.aquacheck.model.local.entities.ChecklistType
import com.example.aquacheck.model.local.entities.CriticalEquipmentType
import com.example.aquacheck.model.local.entities.ImmersionPlan
import com.example.aquacheck.model.local.entities.ImmersionStatus
import com.example.aquacheck.model.local.entities.TemplateItem
import com.example.aquacheck.model.local.entities.User
import com.example.aquacheck.model.local.entities.displayName
import com.example.aquacheck.model.repository.AquaCheckRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel del Checklist Digital de Seguridad.
 *
 * Cumple con el Principio de Desacoplamiento MVVM y los indicadores IE 2.1.2 e IE 2.2.1:
 * - Toda la lógica de validación de respuestas, firmas y observaciones reside en este ViewModel.
 * - Firma digital automática conectada a la cuenta activa autenticada ([loggedInUser]).
 * - Resuelve dinámicamente la dotación de buzos asignada al plan desde la base de datos.
 * - Valida las 4 reglas de negocio obligatorias antes de permitir el guardado y certificación:
 *   1. Todos los ítems evaluados con un veredicto ([AnswerStatus]).
 *   2. Ítems rechazados, con observación o con foto obligatoria deben tener justificación o evidencia.
 *   3. Firmas digitales válidas de Supervisor y Buzo(s).
 *   4. Declaración jurada de responsabilidad profesional aceptada por el Supervisor a cargo.
 *
 * @param repository Fuente de datos.
 * @param planId Id del [ImmersionPlan] cuyo checklist se ejecutará.
 * @param checklistType Tipo de chequeo ([ChecklistType.PRE] o [ChecklistType.POST]).
 * @param loggedInUser Usuario autenticado actualmente en la sesión (Supervisor / Jefe de Centro).
 * @param defaultDiverId Id de respaldo para compatibilidad de clave foránea.
 */
class ChecklistViewModel(
    private val repository    : AquaCheckRepository,
    private val planId        : Int,
    private val checklistType : ChecklistType,
    val loggedInUser          : User,
    private val defaultDiverId: Int = 1
) : ViewModel() {

    // ─── Estado de carga ──────────────────────────────────────────────────────

    private val _plan = MutableStateFlow<ImmersionPlan?>(null)
    val plan: StateFlow<ImmersionPlan?> = _plan.asStateFlow()

    private val _items = MutableStateFlow<List<TemplateItem>>(emptyList())
    val items: StateFlow<List<TemplateItem>> = _items.asStateFlow()

    // ─── Dotación de Buzo(s) Evaluado(s) ──────────────────────────────────────

    private val _assignedDivers = MutableStateFlow<List<User>>(emptyList())
    val assignedDivers: StateFlow<List<User>> = _assignedDivers.asStateFlow()

    // ─── Borrador de respuestas en memoria ────────────────────────────────────

    private val _answers = MutableStateFlow<Map<Int, DraftAnswer>>(emptyMap())
    val answers: StateFlow<Map<Int, DraftAnswer>> = _answers.asStateFlow()

    // ─── Motor Automático del Semáforo de Seguridad (Sprint 11) ───────────────

    private val safetyEngine = SafetyTrafficLightEngine()

    private val _isPortClosed = MutableStateFlow(false)

    /** Actualiza el estado de Capitanía de Puerto (Abierto / Cerrado por mal clima). */
    fun setPortClosed(closed: Boolean) {
        _isPortClosed.value = closed
    }

    /**
     * Evaluación en tiempo real del Semáforo de Seguridad.
     * Cruza de forma reactiva la dotación de buzos, los parámetros del checklist,
     * el rango de profundidad (>20 m) y el estado de Capitanía de Puerto.
     */
    val trafficLightEvaluation: StateFlow<TrafficLightEvaluation> = combine(
        _assignedDivers,
        _items,
        _answers,
        _plan,
        _isPortClosed
    ) { divers, items, answers, currentPlan, portClosed ->
        val safetyAnswers = answers.mapValues { (_, draft) ->
            SafetyAnswerInput(
                itemId = draft.itemId,
                status = draft.status,
                hasPhoto = draft.photoBitmap != null || !draft.mockImageUri.isNullOrBlank(),
                observation = draft.observation
            )
        }
        safetyEngine.evaluateSafety(
            divers = divers,
            items = items,
            answers = safetyAnswers,
            supervisorName = loggedInUser.name,
            depthRange = currentPlan?.depthRange ?: com.example.aquacheck.model.local.entities.DepthRange.RANGO_11_20,
            isPortClosed = portClosed
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TrafficLightEvaluation(
            color = TrafficLightColor.VERDE,
            isApprovalBlocked = false,
            reasons = listOf("Iniciando evaluación de seguridad...")
        )
    )

    // ─── Firmas de Conformidad y Autorización Automática ──────────────────────

    private val _supervisorSignature = MutableStateFlow("")
    val supervisorSignature: StateFlow<String> = _supervisorSignature.asStateFlow()

    private val _diverSignature = MutableStateFlow("")
    val diverSignature: StateFlow<String> = _diverSignature.asStateFlow()

    private val _supervisorSignatureError = MutableStateFlow<String?>(null)
    val supervisorSignatureError: StateFlow<String?> = _supervisorSignatureError.asStateFlow()

    private val _diverSignatureError = MutableStateFlow<String?>(null)
    val diverSignatureError: StateFlow<String?> = _diverSignatureError.asStateFlow()

    // ─── Declaración Jurada de Responsabilidad del Supervisor (DIRECTEMAR) ────

    private val _responsibilityAccepted = MutableStateFlow(false)
    val responsibilityAccepted: StateFlow<Boolean> = _responsibilityAccepted.asStateFlow()

    private val _responsibilityError = MutableStateFlow<String?>(null)
    val responsibilityError: StateFlow<String?> = _responsibilityError.asStateFlow()

    // ─── Mensaje de Error de Validación Global ────────────────────────────────

    private val _validationErrorMessage = MutableStateFlow<String?>(null)
    val validationErrorMessage: StateFlow<String?> = _validationErrorMessage.asStateFlow()

    /** Señal de éxito tras confirmar el checklist. */
    private val _checklistConfirmed = MutableStateFlow(false)
    val checklistConfirmed: StateFlow<Boolean> = _checklistConfirmed.asStateFlow()

    init {
        loadPlanAndItems()
    }

    // ─── Carga inicial ────────────────────────────────────────────────────────

    private fun loadPlanAndItems() {
        viewModelScope.launch {
            val loadedPlan = repository.immersionPlanDao.getById(planId) ?: return@launch
            _plan.value = loadedPlan

            // 1. Vincular firma digital automática del usuario autenticado (Supervisor / Jefe de Centro)
            _supervisorSignature.value = "${loggedInUser.name} (${loggedInUser.role.displayName()})"

            // 2. Resolver buzos asignados a la faena según diverIds del plan
            val diverIdList = if (loadedPlan.diverIds.isNotBlank()) {
                loadedPlan.diverIds.split(",").mapNotNull { it.trim().toIntOrNull() }
            } else {
                emptyList()
            }

            val divers = if (diverIdList.isNotEmpty()) {
                diverIdList.mapNotNull { repository.userDao.getById(it) }
            } else {
                val fallback = repository.userDao.getById(defaultDiverId)
                if (fallback != null) listOf(fallback) else emptyList()
            }

            _assignedDivers.value = divers
            _diverSignature.value = if (divers.isNotEmpty()) {
                divers.joinToString(", ") { "${it.name} (${it.role.displayName()})" }
            } else {
                "Dotación de Buceo Asignada"
            }

            // 3. Cargar plantilla y preguntas
            val templateId = loadedPlan.templateId ?: 1
            if (loadedPlan.templateId == null) {
                repository.immersionPlanDao.update(loadedPlan.copy(templateId = 1))
            }

            repository.templateItemDao.getByTemplateId(templateId).collect { loadedItems ->
                _items.value = loadedItems
                if (_answers.value.isEmpty()) {
                    _answers.value = loadedItems.associate { item ->
                        item.id to DraftAnswer(itemId = item.id)
                    }
                }
            }
        }
    }

    // ─── Acciones del Supervisor ──────────────────────────────────────────────

    /**
     * Actualiza el veredicto de un ítem en el borrador y limpia reactivamente el error.
     */
    fun updateAnswer(itemId: Int, status: AnswerStatus) {
        _answers.value = _answers.value.toMutableMap().apply {
            val current = this[itemId] ?: DraftAnswer(itemId)
            this[itemId] = current.copy(
                status           = status,
                observationError = null
            )
        }
    }

    /**
     * Registra la observación o justificación técnica para un ítem y limpia el error visual.
     */
    fun setObservation(itemId: Int, text: String) {
        _answers.value = _answers.value.toMutableMap().apply {
            val current = this[itemId] ?: DraftAnswer(itemId)
            this[itemId] = current.copy(
                observation      = text,
                observationError = null
            )
        }
    }

    /**
     * Asocia un URI obtenido del Photo Picker nativo (PickVisualMedia) a la respuesta.
     */
    fun setPhotoUri(itemId: Int, uri: String) {
        _answers.value = _answers.value.toMutableMap().apply {
            val current = this[itemId] ?: DraftAnswer(itemId)
            this[itemId] = current.copy(
                mockImageUri        = uri,
                photoBitmap         = null,
                observationError    = null,
                capturedAtTimestamp = System.currentTimeMillis()
            )
        }
    }

    /**
     * Asocia un Bitmap en memoria capturado con la cámara y su ruta persistente en disco.
     */
    fun setPhotoBitmap(itemId: Int, bitmap: Bitmap, persistedFilePath: String? = null) {
        _answers.value = _answers.value.toMutableMap().apply {
            val current = this[itemId] ?: DraftAnswer(itemId)
            this[itemId] = current.copy(
                mockImageUri        = persistedFilePath ?: "camera_capture_${System.currentTimeMillis()}.jpg",
                photoBitmap         = bitmap,
                observationError    = null,
                capturedAtTimestamp = System.currentTimeMillis()
            )
        }
    }

    /**
     * Registra notas u observaciones de comparación con la línea base de referencia técnica.
     */
    fun setBaselineComparisonNotes(itemId: Int, notes: String) {
        _answers.value = _answers.value.toMutableMap().apply {
            val current = this[itemId] ?: DraftAnswer(itemId)
            this[itemId] = current.copy(baselineComparisonNotes = notes)
        }
    }

    /**
     * Actualiza la firma del Supervisor y limpia el error visual correspondiente.
     */
    fun setSupervisorSignature(signature: String) {
        _supervisorSignature.value = signature
        if (_supervisorSignatureError.value != null) {
            _supervisorSignatureError.value = null
        }
    }

    /**
     * Actualiza la firma del Buzo y limpia el error visual correspondiente.
     */
    fun setDiverSignature(signature: String) {
        _diverSignature.value = signature
        if (_diverSignatureError.value != null) {
            _diverSignatureError.value = null
        }
    }

    /**
     * Alterna la aceptación de la declaración jurada de responsabilidad profesional de DIRECTEMAR.
     * Limpia reactivamente el error visual al marcar la casilla.
     */
    fun setResponsibilityAccepted(accepted: Boolean) {
        _responsibilityAccepted.value = accepted
        if (accepted) {
            _responsibilityError.value = null
        }
    }

    /**
     * Cierra el diálogo de alerta de validación emergente.
     */
    fun clearValidationErrorMessage() {
        _validationErrorMessage.value = null
    }

    // ─── Validación de Reglas de Negocio (Sprint 8: IE 2.1.2) ──────────────────

    /**
     * Evalúa las 4 reglas de negocio obligatorias para la certificación del checklist:
     *
     * Regla 1: Todos los ítems de la plantilla deben tener un veredicto seleccionado.
     * Regla 2: Ítems rechazados, con observación o con foto obligatoria deben tener
     *          evidencia fotográfica adjunta o una observación escrita justificativa.
     * Regla 3: Las firmas digitales de Supervisor y Buzo(s) deben estar presentes.
     * Regla 4: El Supervisor a cargo debe marcar obligatoriamente la Declaración Jurada de Responsabilidad.
     *
     * @return `true` si el checklist es 100% válido; `false` si se infringe alguna regla.
     */
    fun validateChecklist(): Boolean {
        // Regla 1: Verificar que no existan preguntas sin responder
        val unselectedItems = _items.value.filter { item ->
            val draft = _answers.value[item.id]
            draft?.status == null
        }
        if (unselectedItems.isNotEmpty()) {
            _validationErrorMessage.value = "Debe evaluar todos los ítems de la lista antes de certificar (faltan ${unselectedItems.size} preguntas)."
            return false
        }

        // Regla 2: Validar justificación técnica o foto en ítems con rechazo, observación o foto obligatoria
        var missingEvidenceOrObservation = false
        val updatedMap = _answers.value.toMutableMap()

        _items.value.forEach { item ->
            val draft = updatedMap[item.id] ?: DraftAnswer(item.id)
            val requiresJustification = draft.status == AnswerStatus.RECHAZADO ||
                    draft.status == AnswerStatus.OBSERVACION ||
                    item.requiresPhoto
            val hasEvidence = draft.photoBitmap != null || !draft.mockImageUri.isNullOrBlank()
            val hasObservation = draft.observation.trim().isNotBlank()

            if (requiresJustification && !hasEvidence && !hasObservation) {
                missingEvidenceOrObservation = true
                updatedMap[item.id] = draft.copy(
                    observationError = "Obligatorio adjuntar foto o escribir observación justificativa"
                )
            }
        }
        _answers.value = updatedMap

        if (missingEvidenceOrObservation) {
            _validationErrorMessage.value = "Los ítems rechazados, con observación o que requieren foto deben incluir una observación escrita o evidencia fotográfica."
            return false
        }

        // Regla 3: Firmas obligatorias de Supervisor y Buzo
        if (_supervisorSignature.value.trim().isBlank()) {
            _supervisorSignatureError.value = "Firma digital del Supervisor no disponible"
            _validationErrorMessage.value = "Falta la firma digital del Supervisor para certificar la faena ante DIRECTEMAR."
            return false
        }
        if (_diverSignature.value.trim().isBlank()) {
            _diverSignatureError.value = "Dotación de buzos no asignada al plan"
            _validationErrorMessage.value = "Debe contar con al menos un buzo asignado para certificar la faena ante DIRECTEMAR."
            return false
        }

        // Regla 4: Declaración jurada de responsabilidad del Supervisor obligatoria
        if (!_responsibilityAccepted.value) {
            _responsibilityError.value = "Debe marcar la declaración de responsabilidad para autorizar formalmente la faena."
            _validationErrorMessage.value = "Como Supervisor a cargo, debe aceptar la declaración jurada de responsabilidad para certificar y autorizar la inmersión."
            return false
        }

        return true
    }

    // ─── Persistencia y Cierre de Faena ───────────────────────────────────────

    /**
     * Persiste el checklist completo en Room SQLite tras verificar todas las reglas de negocio
     * y validar que el Semáforo de Seguridad no esté bloqueado en ROJO.
     */
    fun confirmChecklist(): Boolean {
        if (!validateChecklist()) {
            return false
        }

        // Validación del Semáforo de Seguridad
        if (trafficLightEvaluation.value.isApprovalBlocked) {
            _validationErrorMessage.value = "CERTIFICACIÓN BLOQUEADA: El semáforo de seguridad está en ROJO debido a condiciones críticas no conformes. Corrija los parámetros antes de autorizar la inmersión."
            return false
        }

        viewModelScope.launch {
            val primaryDiverId = _assignedDivers.value.firstOrNull()?.id ?: defaultDiverId

            // 1. Crear el encabezado firmado del registro con auditoría digital completa
            val recordId = repository.checklistRecordDao.insert(
                ChecklistRecord(
                    immersionPlanId        = planId,
                    diverId                = primaryDiverId,
                    supervisorId           = loggedInUser.id,
                    type                   = checklistType,
                    timestamp              = System.currentTimeMillis(),
                    supervisorSignature    = _supervisorSignature.value,
                    diverSignature         = _diverSignature.value,
                    responsibilityAccepted = _responsibilityAccepted.value
                )
            )

            // 2. Transformar respuestas a entidades definitivas con metadatos forenses
            val finalAnswers = _answers.value.values.map { draft ->
                val item = _items.value.find { it.id == draft.itemId }
                ChecklistAnswer(
                    recordId                = recordId.toInt(),
                    templateItemId          = draft.itemId,
                    status                  = draft.status ?: AnswerStatus.OBSERVACION,
                    mockImageUri            = draft.mockImageUri ?: draft.observation.ifBlank { null },
                    planId                  = planId,
                    equipmentType           = item?.equipmentType ?: CriticalEquipmentType.NONE,
                    capturedAtTimestamp     = if (draft.capturedAtTimestamp > 0) draft.capturedAtTimestamp else System.currentTimeMillis(),
                    responsibleUserName     = "${loggedInUser.name} (${loggedInUser.role.displayName()})",
                    baselineComparisonNotes = draft.baselineComparisonNotes
                )
            }
            repository.checklistAnswerDao.insertAll(finalAnswers)

            // 3. Actualizar estado del plan y resultado visible (Aprobada para revisión / Observada / Bloqueda)
            val nextStatus = when (checklistType) {
                ChecklistType.PRE  -> ImmersionStatus.EN_CURSO
                ChecklistType.POST -> ImmersionStatus.FINALIZADA
            }
            val result = trafficLightEvaluation.value.toFaenaResult()
            repository.immersionPlanDao.updateStatusAndResult(planId, nextStatus, result)

            // 3.1 Registrar marca de última inmersión para la regla de descanso de 24 horas
            if (nextStatus == ImmersionStatus.FINALIZADA) {
                val nowTs = System.currentTimeMillis()
                _assignedDivers.value.forEach { diver ->
                    repository.userDao.update(diver.copy(lastDiveTimestamp = nowTs))
                }
            }

            // 4. Notificar a la UI
            _checklistConfirmed.value = true
        }
        return true
    }

    /** Reinicia la señal [checklistConfirmed]. */
    fun onConfirmHandled() {
        _checklistConfirmed.value = false
    }

    // ─── Factory ─────────────────────────────────────────────────────────────

    class Factory(
        private val repository    : AquaCheckRepository,
        private val planId        : Int,
        private val checklistType : ChecklistType,
        private val loggedInUser  : User,
        private val defaultDiverId: Int = 1
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ChecklistViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return ChecklistViewModel(
                    repository, planId, checklistType, loggedInUser, defaultDiverId
                ) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}

// ─── Modelo de borrador en memoria ────────────────────────────────────────────

/**
 * Representación en memoria de la respuesta a un ítem mientras se evalúa en terreno.
 *
 * @property itemId Identificador de la pregunta [TemplateItem].
 * @property status Veredicto actual del Supervisor ([AnswerStatus]).
 * @property mockImageUri URI o ruta del archivo de evidencia.
 * @property photoBitmap Miniatura en memoria capturada por cámara rápida.
 * @property observation Justificación técnica escrita por el evaluador.
 * @property observationError Mensaje de error visual si falta foto u observación.
 */
data class DraftAnswer(
    val itemId                  : Int,
    val status                  : AnswerStatus? = null,
    val mockImageUri            : String?       = null,
    val photoBitmap             : Bitmap?       = null,
    val observation             : String        = "",
    val observationError        : String?       = null,
    val baselineComparisonNotes : String        = "",
    val capturedAtTimestamp     : Long          = 0L
)
