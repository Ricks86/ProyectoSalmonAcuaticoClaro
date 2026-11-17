package com.example.aquacheck.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.aquacheck.model.local.entities.ImmersionPlan
import com.example.aquacheck.model.local.entities.ImmersionStatus
import com.example.aquacheck.model.local.entities.User
import com.example.aquacheck.model.network.ExternalMarineWeatherClient
import com.example.aquacheck.model.repository.AquaCheckRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel del Dashboard principal.
 *
 * Expone los datos necesarios para que [DashboardScreen] construya su contenido:
 * el usuario logueado (para el saludo personalizado) y los planes de inmersión
 * organizados por estado (para las tarjetas de resumen).
 *
 * Recibe el [loggedInUser] como parámetro de constructor en lugar de observarlo
 * desde un repositorio, porque ya fue resuelto por [AuthViewModel] antes de navegar
 * al Dashboard.
 *
 * @param repository Fuente de datos para los [ImmersionPlan].
 * @param loggedInUser El usuario cuya sesión está activa.
 */
class DashboardViewModel(
    repository: AquaCheckRepository,
    val loggedInUser: User
) : ViewModel() {

    /**
     * Todos los planes de inmersión ordenados por fecha descendente.
     * Las tarjetas de resumen del Dashboard filtran desde este flujo.
     */
    val allPlans: StateFlow<List<ImmersionPlan>> = repository.immersionPlanDao.getAll()
        .stateIn(
            scope        = viewModelScope,
            started      = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    /**
     * Planes con estado [ImmersionStatus.PLANIFICADA]: faenas programadas pero aún no iniciadas.
     * Se usa en la tarjeta "Planes Programados" del Dashboard.
     */
    val plannedPlans: StateFlow<List<ImmersionPlan>> =
        repository.immersionPlanDao.getByStatus(ImmersionStatus.PLANIFICADA)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /**
     * Planes con estado [ImmersionStatus.EN_CURSO]: faenas activas en este momento.
     * El Dashboard los destaca visualmente como alertas de alta prioridad.
     */
    val activePlans: StateFlow<List<ImmersionPlan>> =
        repository.immersionPlanDao.getByStatus(ImmersionStatus.EN_CURSO)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Rol oficial del usuario autenticado en el sistema. */
    val userRole: com.example.aquacheck.model.local.entities.UserRole get() = loggedInUser.role

    /**
     * Porcentaje de conformidad de seguridad simulado para el centro (ej. 98.4%).
     * Representa el ratio de ítems aprobados sin observaciones críticas en los pre-chequeos.
     */
    val complianceRate: String = "98.4%"

    /** Cantidad simulada de capturas fotográficas registradas como evidencia operativa. */
    val photoEvidenceCount: Int = 14

    /**
     * Condiciones oceanográficas y ambientales obtenidas en vivo desde Open-Meteo Marine API.
     *
     * @property waterTemp Temperatura actual registrada en la zona acuícola.
     * @property visibility Rango de visibilidad horizontal submarina estimada.
     * @property current Velocidad y clasificación de la corriente marina.
     * @property windSpeed Velocidad del viento en superficie (km/h).
     * @property weatherCondition Condición del cielo/meteorológica (despejado, lluvia, etc.).
     * @property waveHeight Altura del oleaje en metros.
     * @property isLive Indica si los datos provienen en tiempo real de la API externa pública.
     * @property source Nombre de la fuente externa para trazabilidad.
     */
    data class EnvironmentalConditions(
        val waterTemp       : String = "10.2 °C",
        val visibility      : String = "6.0 m (Óptima)",
        val current         : String = "0.3 kn (Baja)",
        val windSpeed       : String = "12 km/h",
        val weatherCondition: String = "Parcialmente nublado",
        val waveHeight      : String = "0.2 m (Calma)",
        val isLive          : Boolean = false,
        val source          : String = "Open-Meteo Marine API"
    )

    private val _environmentalConditions = MutableStateFlow(EnvironmentalConditions())

    /** Flujo reactivo con las lecturas ambientales actuales para el Dashboard. */
    val environmentalConditions: StateFlow<EnvironmentalConditions> = _environmentalConditions.asStateFlow()

    init {
        loadLiveWeather()
    }

    /**
     * Consulta asíncrona a la API Externa de Open-Meteo para Puerto Montt / Seno de Reloncaví.
     */
    fun loadLiveWeather() {
        viewModelScope.launch {
            val liveData = ExternalMarineWeatherClient.fetchLiveMarineContext()
            _environmentalConditions.value = EnvironmentalConditions(
                waterTemp        = liveData.temperatureStr,
                visibility       = "6.0 m (Óptima)",
                current          = "0.3 kn (Baja)",
                windSpeed        = liveData.windSpeedStr,
                weatherCondition = liveData.weatherConditionStr,
                waveHeight       = liveData.waveHeightStr,
                isLive           = liveData.isLive,
                source           = liveData.sourceDescription
            )
        }
    }

    /**
     * Estado operativo del buzo de emergencia asignado a la faena.
     *
     * @property diverName Nombre del buzo de standby en superficie.
     * @property status Estado de preparación (ej. "Stand-by").
     * @property detail Equipamiento y disponibilidad en embarcación de apoyo.
     * @property isReady Indicador booleano de disponibilidad inmediata para inmersión.
     */
    data class StandbyDiverStatus(
        val diverName: String  = "Carlos Miranda",
        val status   : String  = "Stand-by",
        val detail   : String  = "Equipado al 100% en superficie",
        val isReady  : Boolean = true
    )

    /** Información del buzo de emergencia para la tarjeta de supervisión. */
    val standbyDiverStatus = StandbyDiverStatus()

    /**
     * Planes con estado [ImmersionStatus.FINALIZADA]: historial de faenas concluidas.
     * Usado en la tarjeta "Historial" del Dashboard.
     */
    val finishedPlans: StateFlow<List<ImmersionPlan>> =
        repository.immersionPlanDao.getByStatus(ImmersionStatus.FINALIZADA)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // ─── Factory ─────────────────────────────────────────────────────────────

    /** Fábrica que inyecta tanto el repositorio como el usuario logueado. */
    class Factory(
        private val repository: AquaCheckRepository,
        private val loggedInUser: User
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return DashboardViewModel(repository, loggedInUser) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
