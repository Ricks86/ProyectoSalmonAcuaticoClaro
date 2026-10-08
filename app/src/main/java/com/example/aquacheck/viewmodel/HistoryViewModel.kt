package com.example.aquacheck.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.aquacheck.model.local.entities.ChecklistRecord
import com.example.aquacheck.model.local.entities.ImmersionPlan
import com.example.aquacheck.model.local.entities.ImmersionStatus
import com.example.aquacheck.model.local.entities.User
import com.example.aquacheck.model.local.entities.UserRole
import com.example.aquacheck.model.repository.AquaCheckRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

/**
 * ViewModel del módulo Historial.
 *
 * Combina [ImmersionPlan] finalizados con sus [ChecklistRecord] asociados para construir
 * las [HistoryEntry] que la UI mostrará como tarjetas de historial.
 *
 * Implementa filtrado por rol:
 * - **BUZO / BUZO_DE_EMERGENCIA**: solo ven las faenas donde ellos fueron el buzo inspeccionado.
 * - **Todos los demás roles** (SUPERVISOR, JEFE_DE_CENTRO, PREVENCIONISTA): ven el historial completo.
 *
 * El filtrado adicional por texto de búsqueda ocurre en memoria (sobre la lista ya cargada),
 * lo que evita consultas SQL adicionales para un MVP con pocos registros.
 *
 * @param repository Fuente de datos centralizada.
 * @param loggedInUser El usuario cuya sesión está activa. Determina qué filtro aplicar.
 */
class HistoryViewModel(
    private val repository   : AquaCheckRepository,
    private val loggedInUser : User
) : ViewModel() {

    // ─── Búsqueda / Filtro ────────────────────────────────────────────────────

    /**
     * Texto de búsqueda ingresado por el usuario en la barra de filtros.
     * Al cambiar, el Flow combinado [entries] se recomputa automáticamente.
     */
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // ─── Datos del historial ──────────────────────────────────────────────────

    /**
     * Lista reactiva de planes de inmersión finalizados.
     * Es el "universo" de datos sobre el que se aplica el filtrado por rol.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    private val finishedPlans: StateFlow<List<ImmersionPlan>> =
        repository.immersionPlanDao.getByStatus(ImmersionStatus.FINALIZADA)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /**
     * Registros de chequeo relevantes para el usuario activo.
     *
     * El operador [flatMapLatest] cancela y relanza la subscripción del Flow interno
     * cada vez que cambia el valor de [finishedPlans], garantizando que siempre
     * se observe el conjunto de datos correcto.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    private val relevantRecords: StateFlow<List<ChecklistRecord>> =
        (if (loggedInUser.role == UserRole.BUZO || loggedInUser.role == UserRole.BUZO_DE_EMERGENCIA) {
            repository.checklistRecordDao.getRecordsForFinishedPlansByDiver(loggedInUser.id)
        } else {
            repository.checklistRecordDao.getRecordsForFinishedPlans()
        }).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /**
     * Lista final de [HistoryEntry] ya combinadas, filtradas por texto de búsqueda y listas para la UI.
     *
     * La función [combine] fusiona los tres Flows en uno. Cada vez que cualquiera
     * de los tres cambia, el bloque lambda se re-ejecuta y la UI recompone.
     *
     * El cruce se hace en memoria: se busca el [ChecklistRecord] cuyo `immersionPlanId`
     * coincide con el [ImmersionPlan.id] del plan finalizado.
     */
    val entries: StateFlow<List<HistoryEntry>> = combine(
        finishedPlans,
        relevantRecords,
        searchQuery
    ) { plans, records, query ->
        plans.mapNotNull { plan ->
            val record = records.firstOrNull { it.immersionPlanId == plan.id }
            // Solo incluir planes que tengan al menos un registro de chequeo.
            record?.let {
                HistoryEntry(plan = plan, record = it)
            }
        }.filter { entry ->
            // Filtrar por texto de búsqueda sobre ubicación y tipo de faena.
            query.isBlank() ||
            entry.plan.location.contains(query, ignoreCase = true) ||
            entry.plan.workType.contains(query, ignoreCase = true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // ─── Acciones ─────────────────────────────────────────────────────────────

    /** Actualiza el texto de búsqueda. Dispara la recomputación de [entries]. */
    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    // ─── Factory ─────────────────────────────────────────────────────────────

    /** Fábrica que inyecta repositorio y usuario logueado. */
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

// ─── Modelo de presentación ───────────────────────────────────────────────────

/**
 * Agrupación de datos necesarios para renderizar una tarjeta en el Historial.
 *
 * Combina un [ImmersionPlan] finalizado con su [ChecklistRecord] asociado en un
 * solo objeto, evitando que la UI tenga que cruzar listas por su cuenta.
 *
 * @property plan El plan de inmersión finalizado.
 * @property record El registro de chequeo que certifica que se realizó la revisión.
 */
data class HistoryEntry(
    val plan   : ImmersionPlan,
    val record : ChecklistRecord
)
