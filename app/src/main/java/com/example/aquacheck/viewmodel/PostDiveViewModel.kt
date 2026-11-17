package com.example.aquacheck.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.aquacheck.model.domain.PostDiveTelemetryValidator
import com.example.aquacheck.model.domain.TelemetryValidationResult
import com.example.aquacheck.model.local.entities.ImmersionPlan
import com.example.aquacheck.model.local.entities.ImmersionStatus
import com.example.aquacheck.model.local.entities.PostDiveLog
import com.example.aquacheck.model.local.entities.SafetyAlert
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
 * ViewModel para el registro oficial de la Bitácora Post-Inmersión y auditoría de descompresión.
 *
 * Conecta los datos de telemetría de la faena con el [PostDiveTelemetryValidator] para
 * detectar violaciones a los límites normativos de descenso (24 m/min) y ascenso (9 m/min),
 * generando automáticamente alertas inborrables para el Jefe de Centro en caso de infracción.
 *
 * @param repository Repositorio central de datos.
 * @param planId Identificador de la faena de inmersión.
 * @param loggedInUser Supervisor o Jefe de Centro a cargo del cierre de la bitácora.
 */
class PostDiveViewModel(
    private val repository: AquaCheckRepository,
    private val planId: Int,
    val loggedInUser: User
) : ViewModel() {

    private val validator = PostDiveTelemetryValidator()

    private val _plan = MutableStateFlow<ImmersionPlan?>(null)
    val plan: StateFlow<ImmersionPlan?> = _plan.asStateFlow()

    private val _primaryDiver = MutableStateFlow<User?>(null)
    val primaryDiver: StateFlow<User?> = _primaryDiver.asStateFlow()

    // ─── Campos del Formulario Telemétrico ────────────────────────────────────

    val depthText = MutableStateFlow("24.0")
    val bottomTimeText = MutableStateFlow("40")
    val descentSpeedText = MutableStateFlow("15.0")
    val ascentSpeedText = MutableStateFlow("7.5")
    val dataSourceText = MutableStateFlow("DISPOSITIVO_CENSUS")
    val observationsText = MutableStateFlow("")

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _saveSuccess = MutableStateFlow(false)
    val saveSuccess: StateFlow<Boolean> = _saveSuccess.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    /**
     * Evaluación telemétrica en vivo conforme el usuario escribe o importa datos.
     */
    val telemetryEvaluation: StateFlow<TelemetryValidationResult> = combine(
        depthText,
        bottomTimeText,
        descentSpeedText,
        ascentSpeedText
    ) { depth, time, descent, ascent ->
        val d = depth.toDoubleOrNull() ?: 0.0
        val t = time.toIntOrNull() ?: 0
        val desc = descent.toDoubleOrNull() ?: 0.0
        val asc = ascent.toDoubleOrNull() ?: 0.0
        validator.validateTelemetry(d, t, desc, asc)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = validator.validateTelemetry(24.0, 40, 15.0, 7.5)
    )

    init {
        loadPlanData()
    }

    private fun loadPlanData() {
        viewModelScope.launch {
            val loadedPlan = repository.immersionPlanDao.getById(planId)
            _plan.value = loadedPlan

            if (loadedPlan != null) {
                // Resolver buzo principal asignado a la faena
                val diverId = loadedPlan.diverIds
                    .split(",")
                    .mapNotNull { it.trim().toIntOrNull() }
                    .firstOrNull() ?: 1

                _primaryDiver.value = repository.userDao.getById(diverId)

                // Cargar bitácora previa si ya existe
                val existingLog = repository.postDiveLogDao.getByPlanId(planId)
                if (existingLog != null) {
                    depthText.value = existingLog.maxDepthMeters.toString()
                    bottomTimeText.value = existingLog.bottomTimeMinutes.toString()
                    descentSpeedText.value = existingLog.maxDescentSpeedMMin.toString()
                    ascentSpeedText.value = existingLog.maxAscentSpeedMMin.toString()
                    dataSourceText.value = existingLog.dataSource
                    observationsText.value = existingLog.observations
                }
            }
        }
    }

    /**
     * Simula la importación de datos telemétricos desde el computador de buceo Census.
     *
     * @param simulateViolation `true` para simular un ascenso riesgoso (> 9 m/min) para demostraciones docentes.
     */
    fun importCensusTelemetry(simulateViolation: Boolean) {
        dataSourceText.value = "DISPOSITIVO_CENSUS"
        if (simulateViolation) {
            depthText.value = "31.5"
            bottomTimeText.value = "45"
            descentSpeedText.value = "20.5"
            ascentSpeedText.value = "14.2" // Infracción crítica (> 9.0 m/min)
            observationsText.value = "Lectura importada vía Bluetooth desde Dispositivo Census #CN-8841. Alarma acústica por ascenso rápido registrada a los 12m."
        } else {
            depthText.value = "26.0"
            bottomTimeText.value = "35"
            descentSpeedText.value = "18.0" // Seguro (< 24.0 m/min)
            ascentSpeedText.value = "8.2"  // Seguro (< 9.0 m/min)
            observationsText.value = "Lectura importada vía Bluetooth desde Dispositivo Census #CN-8841. Perfil descompresivo sin novedades."
        }
    }

    /**
     * Guarda y certifica la bitácora post-inmersión en Room, generando automáticamente
     * alertas inborrables si se transgredieron los límites de velocidad.
     */
    fun savePostDiveLog(onSuccess: () -> Unit = {}) {
        val depth = depthText.value.toDoubleOrNull()
        val time = bottomTimeText.value.toIntOrNull()
        val descent = descentSpeedText.value.toDoubleOrNull()
        val ascent = ascentSpeedText.value.toDoubleOrNull()

        if (depth == null || time == null || descent == null || ascent == null) {
            _errorMessage.value = "Por favor ingrese valores numéricos válidos en todos los campos telemétricos."
            return
        }

        val eval = validator.validateTelemetry(depth, time, descent, ascent)
        val hasViolation = eval.hasAscentViolation || eval.hasDescentViolation

        viewModelScope.launch {
            _isSaving.value = true
            _errorMessage.value = null
            try {
                val diver = _primaryDiver.value
                val diverLabel = diver?.let { "${it.name} (RUT: ${it.rut.ifBlank { "N/A" }})" } ?: "Buzo Asignado"

                // 1. Guardar o actualizar la bitácora post-inmersión
                val log = PostDiveLog(
                    immersionPlanId = planId,
                    diverId = diver?.id ?: 1,
                    diverName = diverLabel,
                    recordedBySupervisor = "${loggedInUser.name} (${loggedInUser.role.displayName()})",
                    timestamp = System.currentTimeMillis(),
                    maxDepthMeters = depth,
                    bottomTimeMinutes = time,
                    maxDescentSpeedMMin = descent,
                    maxAscentSpeedMMin = ascent,
                    dataSource = dataSourceText.value,
                    observations = observationsText.value,
                    hasSpeedViolation = hasViolation
                )
                repository.postDiveLogDao.insert(log)

                // 2. Si hay violación de velocidad, generar alerta inborrable automática para el Jefe de Centro
                if (hasViolation) {
                    val alertType = if (eval.hasAscentViolation) "EXCESO_VELOCIDAD_ASCENSO" else "EXCESO_VELOCIDAD_DESCENSO"
                    val message = eval.violations.joinToString(" | ") + " [Faena #$planId - Buzo: $diverLabel]"

                    repository.safetyAlertDao.insert(
                        SafetyAlert(
                            immersionPlanId = planId,
                            alertType = alertType,
                            severity = eval.alertSeverity,
                            message = message,
                            createdAtTimestamp = System.currentTimeMillis(),
                            responsibleUser = "${loggedInUser.name} (${loggedInUser.role.displayName()})",
                            reviewStatus = "PENDIENTE_REVISION"
                        )
                    )
                }

                // 3. Actualizar estado de la faena a FINALIZADA
                repository.immersionPlanDao.updateStatus(planId, ImmersionStatus.FINALIZADA)

                _saveSuccess.value = true
                onSuccess()
            } catch (e: Exception) {
                _errorMessage.value = "Error al guardar bitácora: ${e.localizedMessage}"
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    // ─── Factory ─────────────────────────────────────────────────────────────

    class Factory(
        private val repository: AquaCheckRepository,
        private val planId: Int,
        private val loggedInUser: User
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(PostDiveViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return PostDiveViewModel(repository, planId, loggedInUser) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
