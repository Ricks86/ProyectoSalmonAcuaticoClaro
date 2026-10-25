package com.example.aquacheck.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.aquacheck.model.local.entities.ImmersionLevel
import com.example.aquacheck.model.local.entities.ImmersionPlan
import com.example.aquacheck.model.local.entities.ImmersionStatus
import com.example.aquacheck.model.local.entities.Template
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
 * Gestiona el ciclo de vida completo de un [ImmersionPlan]:
 * - Expone la lista de planes existentes al componente de listado.
 * - Recibe los datos del formulario de creación y los persiste en Room.
 * - Expone las plantillas disponibles para que el formulario muestre el selector.
 *
 * Separa la lógica de negocio (validación del formulario, inserción en BD)
 * de la UI (PlannerScreen), siguiendo el contrato MVVM.
 *
 * @param repository Fuente de datos centralizada.
 */
class PlannerViewModel(private val repository: AquaCheckRepository) : ViewModel() {

    // ─── Datos de consulta ────────────────────────────────────────────────────

    /**
     * Lista reactiva de todos los planes de inmersión, ordenada por fecha descendente.
     * La pestaña "Inmersiones Programadas" se suscribe a este Flow.
     */
    val allPlans: StateFlow<List<ImmersionPlan>> = repository.immersionPlanDao.getAll()
        .stateIn(
            scope        = viewModelScope,
            started      = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    /**
     * Lista de plantillas disponibles para ser seleccionadas al crear un plan.
     * Alimenta el Dropdown del formulario "Nueva Inmersión".
     */
    val templates: StateFlow<List<Template>> = repository.templateDao.getAll()
        .stateIn(
            scope        = viewModelScope,
            started      = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // ─── Estado del formulario (Recursos Nativos) ─────────────────────────────

    /**
     * Fecha de la inmersión seleccionada mediante el DatePickerDialog nativo de Material 3.
     * Formato: "dd/MM/yyyy" (ej. "20/10/2026"). Compatible con Android API 24+.
     */
    private val _selectedDate = MutableStateFlow(
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
    )
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    /**
     * Hora de inicio seleccionada mediante el TimePicker nativo de Material 3.
     * Formato: "HH:mm" en notación de 24 horas (ej. "08:30"). Compatible con Android API 24+.
     */
    private val _selectedTime = MutableStateFlow(
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
    )
    val selectedTime: StateFlow<String> = _selectedTime.asStateFlow()

    /**
     * Actualiza la fecha seleccionada por el usuario desde el DatePickerDialog.
     *
     * @param date Cadena formateada con la fecha elegida (dd/MM/yyyy).
     */
    fun setSelectedDate(date: String) {
        _selectedDate.value = date
    }

    /**
     * Actualiza la hora seleccionada por el usuario desde el TimePicker.
     *
     * @param time Cadena formateada con la hora elegida (HH:mm).
     */
    fun setSelectedTime(time: String) {
        _selectedTime.value = time
    }

    /**
     * Señal de un solo disparo que notifica a la UI si la creación del plan fue exitosa.
     * `true` indica éxito; la UI debe navegar de vuelta al listado y reiniciar este valor.
     */
    private val _planSaved = MutableStateFlow(false)
    val planSaved: StateFlow<Boolean> = _planSaved.asStateFlow()

    // ─── Acciones ─────────────────────────────────────────────────────────────

    /**
     * Valida y persiste un nuevo [ImmersionPlan] en la base de datos Room.
     *
     * El plan siempre se crea con estado [ImmersionStatus.PLANIFICADA]. Será el
     * Supervisor quien lo transite a [ImmersionStatus.EN_CURSO] al iniciar el chequeo Pre.
     *
     * Recurso Nativo: Persiste la fecha y hora seleccionadas interactivamente en la UI
     * en lugar de valores estáticos hardcodeados.
     *
     * @param location Ubicación exacta dentro del centro (ej. "Jaula 12 — Sector B").
     * @param workType Tipo de faena a realizar (ej. "Cosecha", "Mantención").
     * @param immersionLevel Categoría técnica de la inmersión. Ver [ImmersionLevel].
     * @param durationMinutes Duración máxima planificada en minutos.
     * @param tableRecommendations Tablas de descompresión o notas técnicas (texto libre).
     * @param templateId FK de la [Template] seleccionada. Puede ser `null` si no se elige.
     * @param scheduledDateTime Fecha y hora seleccionada (por defecto combina [selectedDate] y [selectedTime]).
     */
    fun saveNewPlan(
        location             : String,
        workType             : String,
        immersionLevel       : ImmersionLevel,
        durationMinutes      : Int,
        tableRecommendations : String,
        templateId           : Int?,
        scheduledDateTime    : String = "${_selectedDate.value} ${_selectedTime.value}"
    ) {
        // Validación básica: los campos obligatorios no deben estar vacíos.
        if (location.isBlank() || workType.isBlank()) return

        viewModelScope.launch {
            repository.immersionPlanDao.insert(
                ImmersionPlan(
                    date                 = scheduledDateTime,
                    location             = location,
                    assignedEquipment    = "Por asignar",
                    workType             = workType,
                    immersionLevel       = immersionLevel,
                    navyApproved         = false,
                    durationMinutes      = durationMinutes,
                    tableRecommendations = tableRecommendations,
                    templateId           = templateId,
                    status               = ImmersionStatus.PLANIFICADA
                )
            )
            _planSaved.value = true
        }
    }

    /** Reinicia la señal [planSaved] para que la UI pueda detectar el próximo guardado. */
    fun onPlanSaveHandled() {
        _planSaved.value = false
    }

    // ─── Factory ─────────────────────────────────────────────────────────────

    /** Fábrica necesaria para inyectar [AquaCheckRepository] en el constructor del ViewModel. */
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
