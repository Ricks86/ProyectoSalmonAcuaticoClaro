package com.example.aquacheck.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.aquacheck.model.domain.SafetyTrafficLightEngine
import com.example.aquacheck.model.local.entities.DepthRange
import com.example.aquacheck.model.local.entities.FaenaResult
import com.example.aquacheck.model.local.entities.ImmersionLevel
import com.example.aquacheck.model.local.entities.ImmersionPlan
import com.example.aquacheck.model.local.entities.ImmersionStatus
import com.example.aquacheck.model.local.entities.Template
import com.example.aquacheck.model.local.entities.User
import com.example.aquacheck.model.local.entities.UserRole
import com.example.aquacheck.model.repository.AquaCheckRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel del módulo Planificador de Inmersiones.
 *
 * Cumple con el Principio de Desacoplamiento MVVM y los indicadores IE 2.1.2 e IE 2.2.1:
 * - Toda la lógica de validación de negocio reside en este ViewModel, NUNCA en la UI.
 * - Expone el estado del formulario de forma inmutable mediante [PlanFormState].
 * - Gestiona la asignación obligatoria de personal marítimo (Supervisor, Buzos principales y Buzo de emergencia).
 * - Valida campos obligatorios y rangos de seguridad antes de permitir la persistencia en Room.
 * - Limpia los errores de validación de manera reactiva en cuanto el usuario corrige cada campo.
 *
 * @param repository Fuente de datos centralizada.
 */
class PlannerViewModel(private val repository: AquaCheckRepository) : ViewModel() {

    // ─── Datos de consulta ────────────────────────────────────────────────────

    /**
     * Lista reactiva de todos los planes de inmersión, ordenada por fecha descendente.
     */
    val allPlans: StateFlow<List<ImmersionPlan>> = repository.immersionPlanDao.getAll()
        .stateIn(
            scope        = viewModelScope,
            started      = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    /**
     * Lista de plantillas de seguridad disponibles para ser asociadas al nuevo plan.
     */
    val templates: StateFlow<List<Template>> = repository.templateDao.getAll()
        .stateIn(
            scope        = viewModelScope,
            started      = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    /**
     * Lista de todos los usuarios registrados en el sistema, para la asignación de personal.
     */
    val allUsers: StateFlow<List<User>> = repository.userDao.getAll()
        .stateIn(
            scope        = viewModelScope,
            started      = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // ─── Estado reactivo del formulario (UI State con Dotación de Personal) ────

    private val initialDate: String = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
    private val initialTime: String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

    private val _formState = MutableStateFlow(
        PlanFormState(
            selectedDate = initialDate,
            selectedTime = initialTime
        )
    )
    val formState: StateFlow<PlanFormState> = _formState.asStateFlow()

    // Compatibilidad para observadores individuales de fecha y hora
    val selectedDate: StateFlow<String> get() = MutableStateFlow(_formState.value.selectedDate).asStateFlow()
    val selectedTime: StateFlow<String> get() = MutableStateFlow(_formState.value.selectedTime).asStateFlow()

    /**
     * Señal de un solo disparo que notifica a la UI si la creación del plan fue exitosa.
     */
    private val _planSaved = MutableStateFlow(false)
    val planSaved: StateFlow<Boolean> = _planSaved.asStateFlow()

    init {
        // Preseleccionar automáticamente la primera plantilla en cuanto esté disponible en Room
        viewModelScope.launch {
            templates.collect { tpls ->
                if (_formState.value.selectedTpl == null && tpls.isNotEmpty()) {
                    _formState.value = _formState.value.copy(
                        selectedTpl   = tpls.first(),
                        templateError = null
                    )
                }
            }
        }

        // Preseleccionar dotación inicial de buceo si está disponible en la BD
        viewModelScope.launch {
            allUsers.collect { users ->
                val current = _formState.value
                val defaultSupervisor = current.selectedSupervisor ?: users.find { it.role == UserRole.SUPERVISOR }
                val defaultDivers = if (current.selectedDivers.isEmpty()) {
                    users.filter { it.role == UserRole.BUZO }.take(1)
                } else current.selectedDivers
                val defaultStandby = current.selectedStandbyDiver ?: users.find { it.role == UserRole.BUZO_DE_EMERGENCIA }

                _formState.value = current.copy(
                    selectedSupervisor   = defaultSupervisor,
                    selectedDivers       = defaultDivers,
                    selectedStandbyDiver = defaultStandby
                )
            }
        }
    }

    // ─── Mutaciones Reactivas de Estado ───────────────────────────────────────

    /**
     * Actualiza el estado del formulario de forma inmutable y limpia reactivamente
     * los mensajes de error de los campos modificados por el usuario.
     */
    fun updateFormState(updated: PlanFormState) {
        val current = _formState.value
        _formState.value = updated.copy(
            locationError     = if (updated.location != current.location) null else updated.locationError,
            workTypeError     = if (updated.workType != current.workType) null else updated.workTypeError,
            durationError     = if (updated.duration != current.duration) null else updated.durationError,
            dateTimeError     = if (updated.selectedDate != current.selectedDate || updated.selectedTime != current.selectedTime) null else updated.dateTimeError,
            templateError     = if (updated.selectedTpl != current.selectedTpl) null else updated.templateError,
            supervisorError   = if (updated.selectedSupervisor != current.selectedSupervisor) null else updated.supervisorError,
            diversError       = if (updated.selectedDivers != current.selectedDivers) null else updated.diversError,
            standbyDiverError = if (updated.selectedStandbyDiver != current.selectedStandbyDiver) null else updated.standbyDiverError
        )
    }

    /** Lista oficial de centros ficticios de AquaChile disponibles para faenas. */
    val availableCenters: List<String> = listOf(
        "Centro Melinka",
        "Centro Huito",
        "Centro Quellón",
        "Centro Calbuco"
    )

    /** Actualiza el estado de Capitanía de Puerto (Abierto / Cerrado por mal clima). */
    fun setPortClosed(closed: Boolean) {
        _formState.value = _formState.value.copy(
            isPortClosed = closed,
            portClosedError = if (closed) {
                "Capitanía de Puerto CERRADA por mal clima: el inicio o cierre de faenas está bloqueado."
            } else null
        )
    }

    /** Actualiza el centro acuícola seleccionado para la faena. */
    fun setCenterName(center: String) {
        _formState.value = _formState.value.copy(centerName = center)
    }

    /** Actualiza el rango de profundidad (1-10 m, 11-20 m, 21-30 m, 31-40 m). */
    fun setDepthRange(range: DepthRange) {
        _formState.value = _formState.value.copy(depthRange = range)
    }

    /** Agrega un buzo a la lista de buzos principales asignados a la inmersión. */
    fun addDiver(diver: User) {
        val current = _formState.value
        val assignmentErrors = SafetyTrafficLightEngine.validateDiverAssignment(
            divers = listOf(diver),
            standbyDiver = current.selectedStandbyDiver,
            isPortClosed = false
        )
        if (assignmentErrors.isNotEmpty()) {
            _formState.value = current.copy(diversError = assignmentErrors.joinToString("\n"))
            return
        }
        if (!current.selectedDivers.any { it.id == diver.id }) {
            _formState.value = current.copy(
                selectedDivers = current.selectedDivers + diver,
                diversError    = null
            )
        }
    }

    /** Remueve un buzo de la lista de buzos asignados. */
    fun removeDiver(diverId: Int) {
        val current = _formState.value
        val remaining = current.selectedDivers.filter { it.id != diverId }
        _formState.value = current.copy(
            selectedDivers = remaining,
            diversError    = if (remaining.isEmpty()) "Debe asignar al menos un buzo a la faena" else null
        )
    }

    /** Asigna el Supervisor responsable en superficie. */
    fun setSupervisor(supervisor: User) {
        _formState.value = _formState.value.copy(
            selectedSupervisor = supervisor,
            supervisorError    = null
        )
    }

    /** Asigna el Buzo de Emergencia en standby. */
    fun setStandbyDiver(standbyDiver: User) {
        _formState.value = _formState.value.copy(
            selectedStandbyDiver = standbyDiver,
            standbyDiverError    = null
        )
    }

    /** Actualiza la fecha de inmersión seleccionada interactivamente desde el DatePickerDialog. */
    fun setSelectedDate(date: String) {
        _formState.value = _formState.value.copy(selectedDate = date, dateTimeError = null)
    }

    /** Actualiza la hora de inicio seleccionada interactivamente desde el TimePicker. */
    fun setSelectedTime(time: String) {
        _formState.value = _formState.value.copy(selectedTime = time, dateTimeError = null)
    }

    // ─── Lógica de Validación de Negocio ──────────────────────────────────────

    /**
     * Valida integralmente todos los campos obligatorios del formulario antes del guardado.
     *
     * Reglas de validación:
     * 1. [location]: Obligatorio, mínimo 3 caracteres (ej. "Jaula 12 — Sector B").
     * 2. [workType]: Obligatorio, no puede estar vacío (ej. "Cosecha", "Inspección").
     * 3. [duration]: Obligatorio, numérico entero entre 5 y 180 minutos (rango seguro de inmersión).
     * 4. [selectedDate] y [selectedTime]: Obligatorio haber seleccionado fecha y hora.
     * 5. [selectedTpl]: Obligatorio haber seleccionado una plantilla de seguridad.
     * 6. [selectedSupervisor]: Obligatorio asignar un Supervisor de Buceo acreditado.
     * 7. [selectedDivers]: Obligatorio asignar al menos un Buzo principal.
     * 8. [selectedStandbyDiver]: Obligatorio asignar un Buzo de Emergencia en superficie.
     *
     * @return `true` si todos los campos cumplen las reglas de negocio; `false` si hay errores.
     */
    fun validateForm(): Boolean {
        val current = _formState.value

        val locError = if (current.location.trim().length < 3) {
            "Debe indicar la jaula o sector (mínimo 3 caracteres)"
        } else null

        val workError = if (current.workType.trim().isBlank()) {
            "Especifique el tipo de faena a realizar"
        } else null

        val durationInt = current.duration.toIntOrNull()
        val durError = if (durationInt == null || durationInt < 5 || durationInt > 180) {
            "Ingrese una duración válida entre 5 y 180 min"
        } else null

        val dateError = if (current.selectedDate.isBlank() || current.selectedTime.isBlank()) {
            "Debe seleccionar la fecha y hora de la faena"
        } else null

        val tplError = if (current.selectedTpl == null) {
            "Debe seleccionar una plantilla de seguridad para el checklist"
        } else null

        val supError = if (current.selectedSupervisor == null) {
            "Debe asignar un supervisor para la inmersión"
        } else null

        val divError = when {
            current.selectedDivers.isEmpty() -> "Debe asignar al menos un buzo a la faena"
            else -> {
                val diverIssues = SafetyTrafficLightEngine.validateDiverAssignment(
                    divers = current.selectedDivers,
                    standbyDiver = null,
                    isPortClosed = false
                )
                if (diverIssues.isNotEmpty()) diverIssues.joinToString("\n") else null
            }
        }

        val standbyError = when {
            current.selectedStandbyDiver == null -> "Debe asignar un buzo de emergencia en standby"
            current.selectedDivers.any { it.id == current.selectedStandbyDiver.id } ->
                "El buzo de emergencia debe ser distinto del buzo principal"
            !current.selectedStandbyDiver.isEnabled ->
                "El buzo de emergencia ${current.selectedStandbyDiver.name} no está habilitado"
            SafetyTrafficLightEngine.isDiverInRestPeriod(current.selectedStandbyDiver.lastDiveTimestamp) ->
                "El buzo de emergencia ${current.selectedStandbyDiver.name} está en descanso de 24 h (Próx: ${SafetyTrafficLightEngine.formatNextAvailableDateTime(current.selectedStandbyDiver.lastDiveTimestamp)})"
            else -> null
        }

        val portError = if (current.isPortClosed) {
            "Capitanía de Puerto CERRADA por mal clima: no se puede iniciar ni cerrar la faena."
        } else null

        val hasErrors = locError != null || workError != null || durError != null ||
                dateError != null || tplError != null || supError != null ||
                divError != null || standbyError != null || portError != null

        _formState.value = current.copy(
            locationError     = locError,
            workTypeError     = workError,
            durationError     = durError,
            dateTimeError     = dateError,
            templateError     = tplError,
            supervisorError   = supError,
            diversError       = divError,
            standbyDiverError = standbyError,
            portClosedError   = portError
        )

        return !hasErrors
    }

    // ─── Persistencia en Room ─────────────────────────────────────────────────

    /**
     * Valida y persiste un nuevo [ImmersionPlan] en Room si supera todas las reglas.
     */
    fun saveNewPlan(formState: PlanFormState = _formState.value): Boolean {
        updateFormState(formState)
        if (!validateForm()) {
            return false
        }

        val validState = _formState.value
        val durationMins = validState.duration.toIntOrNull() ?: 60
        val scheduledDateTime = "${validState.selectedDate} ${validState.selectedTime}".trim()
        val diverIdsStr = validState.selectedDivers.joinToString(",") { it.id.toString() }

        viewModelScope.launch {
            repository.immersionPlanDao.insert(
                ImmersionPlan(
                    date                 = scheduledDateTime,
                    location             = validState.location.trim(),
                    assignedEquipment    = "Equipo por asignar en terreno",
                    workType             = validState.workType.trim(),
                    immersionLevel       = validState.level,
                    navyApproved         = false,
                    durationMinutes      = durationMins,
                    tableRecommendations = validState.tables.trim(),
                    templateId           = validState.selectedTpl?.id,
                    status               = ImmersionStatus.PLANIFICADA,
                    supervisorId         = validState.selectedSupervisor?.id,
                    diverIds             = diverIdsStr,
                    standbyDiverId       = validState.selectedStandbyDiver?.id,
                    centerName           = validState.centerName,
                    depthRange           = validState.depthRange,
                    finalResult          = FaenaResult.PENDIENTE
                )
            )
            _planSaved.value = true

            // Reiniciar el formulario
            val users = allUsers.value
            _formState.value = PlanFormState(
                selectedDate         = initialDate,
                selectedTime         = initialTime,
                selectedTpl          = templates.value.firstOrNull(),
                selectedSupervisor   = users.find { it.role == UserRole.SUPERVISOR },
                selectedDivers       = users.filter { it.role == UserRole.BUZO }.take(1),
                selectedStandbyDiver = users.find { it.role == UserRole.BUZO_DE_EMERGENCIA }
            )
        }
        return true
    }

    /**
     * Sobrecarga de conveniencia.
     */
    fun saveNewPlan(
        location             : String,
        workType             : String,
        immersionLevel       : ImmersionLevel,
        durationMinutes      : Int,
        tableRecommendations : String,
        templateId           : Int?,
        scheduledDateTime    : String = "${_formState.value.selectedDate} ${_formState.value.selectedTime}"
    ) {
        val tpl = templates.value.find { it.id == templateId } ?: _formState.value.selectedTpl
        val state = PlanFormState(
            location             = location,
            workType             = workType,
            duration             = durationMinutes.toString(),
            tables               = tableRecommendations,
            level                = immersionLevel,
            selectedTpl          = tpl,
            selectedDate         = scheduledDateTime.split(" ").getOrNull(0) ?: _formState.value.selectedDate,
            selectedTime         = scheduledDateTime.split(" ").getOrNull(1) ?: _formState.value.selectedTime
        )
        saveNewPlan(state)
    }

    /** Reinicia la señal [planSaved]. */
    fun onPlanSaveHandled() {
        _planSaved.value = false
    }

    // ─── Factory ─────────────────────────────────────────────────────────────

    class Factory(private val repository: AquaCheckRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(PlannerViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return PlannerViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}

/**
 * Estado inmutable que encapsula todos los campos del formulario de creación de inmersiones,
 * incluyendo la asignación de personal marítimo y los errores de validación visual reactiva.
 *
 * @property location Ubicación de la faena en el centro de cultivo.
 * @property workType Tipo de trabajo submarino a ejecutar.
 * @property duration Duración estimada en minutos como texto para el TextField numérico.
 * @property tables Indicaciones de tablas de descompresión o recomendaciones técnicas.
 * @property level Categoría técnica de la inmersión (Básico, Intermedio, Comercial, Especialista).
 * @property selectedTpl Plantilla de seguridad seleccionada para el checklist.
 * @property selectedDate Fecha programada mediante DatePicker ("dd/MM/yyyy").
 * @property selectedTime Hora de inicio programada mediante TimePicker ("HH:mm").
 * @property selectedSupervisor Supervisor de Buceo asignado responsable de la faena.
 * @property selectedDivers Lista de Buzos Principales asignados al descenso.
 * @property selectedStandbyDiver Buzo de Emergencia asignado en superficie.
 */
data class PlanFormState(
    val location            : String = "",
    val workType            : String = "",
    val duration            : String = "60",
    val tables              : String = "",
    val level               : ImmersionLevel = ImmersionLevel.BASICO,
    val selectedTpl         : Template? = null,
    val selectedDate        : String = "",
    val selectedTime        : String = "",
    val selectedSupervisor  : User? = null,
    val selectedDivers      : List<User> = emptyList(),
    val selectedStandbyDiver: User? = null,
    val centerName          : String = "Centro Melinka",
    val depthRange          : DepthRange = DepthRange.RANGO_11_20,
    val isPortClosed        : Boolean = false,
    val locationError       : String? = null,
    val workTypeError       : String? = null,
    val durationError       : String? = null,
    val dateTimeError       : String? = null,
    val templateError       : String? = null,
    val supervisorError     : String? = null,
    val diversError         : String? = null,
    val standbyDiverError   : String? = null,
    val portClosedError     : String? = null
) : java.io.Serializable {
    val hasErrors: Boolean
        get() = locationError != null || workTypeError != null || durationError != null ||
                dateTimeError != null || templateError != null || supervisorError != null ||
                diversError != null || standbyDiverError != null || portClosedError != null
}
