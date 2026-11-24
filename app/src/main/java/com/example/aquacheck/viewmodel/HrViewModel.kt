package com.example.aquacheck.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.aquacheck.model.local.entities.CriticalEquipmentType
import com.example.aquacheck.model.local.entities.ImportanceLevel
import com.example.aquacheck.model.local.entities.Template
import com.example.aquacheck.model.local.entities.TemplateItem
import com.example.aquacheck.model.local.entities.User
import com.example.aquacheck.model.repository.AquaCheckRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel responsable de la gestión de Recursos Humanos y Prevención de Riesgos.
 *
 * Permite a usuarios autorizados (RRHH, Prevención, Jefatura):
 * 1. Diseñar y configurar parámetros dinámicos de inspección con niveles de criticidad ([ImportanceLevel]).
 * 2. Asignar requerimientos obligatorios de evidencia fotográfica u observación justificada.
 * 3. Consultar y actualizar en tiempo real los antecedentes de salud y certificaciones de los buzos
 *    (edad, IMC, vigencia de test de esfuerzo, examen preocupacional, puntaje Calbuco),
 *    impactando inmediatamente en el cálculo del Semáforo de Seguridad.
 *
 * @param repository Repositorio central de datos.
 */
class HrViewModel(private val repository: AquaCheckRepository) : ViewModel() {

    /**
     * Plantillas de checklist activas en el sistema.
     */
    val templates: StateFlow<List<Template>> = repository.templateDao.getAll()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    /**
     * Ítems y parámetros configurados en las plantillas de checklist.
     */
    val templateItems: StateFlow<List<TemplateItem>> = repository.templateItemDao.getAll()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    /**
     * Dotación de buzos registrados en la base de datos local.
     */
    val divers: StateFlow<List<User>> = repository.userDao.getDivers()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val _actionFeedback = MutableStateFlow<String?>(null)
    val actionFeedback: StateFlow<String?> = _actionFeedback.asStateFlow()

    /**
     * Crea un nuevo parámetro dinámico en la plantilla seleccionada.
     */
    fun createTemplateItem(
        templateId: Int,
        description: String,
        importanceLevel: ImportanceLevel,
        requiresObservation: Boolean,
        requiresPhoto: Boolean,
        equipmentType: CriticalEquipmentType
    ) {
        if (description.isBlank()) {
            _actionFeedback.value = "La descripción del parámetro no puede estar vacía."
            return
        }

        viewModelScope.launch {
            try {
                val newItem = TemplateItem(
                    templateId = templateId,
                    questionText = description.trim(),
                    requiresPhoto = requiresPhoto,
                    requiresObservation = requiresObservation,
                    importanceLevel = importanceLevel,
                    equipmentType = equipmentType
                )
                repository.templateItemDao.insert(newItem)
                _actionFeedback.value = "Parámetro dinámico '${description.trim()}' agregado exitosamente."
            } catch (e: Exception) {
                _actionFeedback.value = "Error al guardar parámetro: ${e.localizedMessage}"
            }
        }
    }

    /**
     * Crea una nueva plantilla de seguridad (pre o post inmersión) asociando
     * copias de los parámetros seleccionados por RRHH / Prevención / Jefatura.
     */
    fun createTemplate(
        title: String,
        difficultyLevel: String,
        workType: String,
        selectedItemIds: List<Int>
    ) {
        if (title.isBlank()) {
            _actionFeedback.value = "El título de la plantilla no puede estar vacío."
            return
        }
        if (selectedItemIds.isEmpty()) {
            _actionFeedback.value = "Debe seleccionar al menos un parámetro para la plantilla."
            return
        }

        viewModelScope.launch {
            try {
                val newTemplateId = repository.templateDao.insert(
                    Template(
                        title = title.trim(),
                        difficultyLevel = difficultyLevel.ifBlank { "Comercial" },
                        workType = workType.ifBlank { "Pre y Post Inmersión" }
                    )
                ).toInt()

                val itemsToClone = templateItems.value.filter { it.id in selectedItemIds }
                itemsToClone.forEach { source ->
                    repository.templateItemDao.insert(
                        source.copy(id = 0, templateId = newTemplateId)
                    )
                }

                _actionFeedback.value =
                    "Plantilla '${title.trim()}' creada con ${itemsToClone.size} parámetro(s)."
            } catch (e: Exception) {
                _actionFeedback.value = "Error al crear plantilla: ${e.localizedMessage}"
            }
        }
    }

    /**
     * Elimina un parámetro dinámico existente.
     */
    fun deleteTemplateItem(item: TemplateItem) {
        viewModelScope.launch {
            try {
                repository.templateItemDao.delete(item)
                _actionFeedback.value = "Parámetro eliminado correctamente."
            } catch (e: Exception) {
                _actionFeedback.value = "Error al eliminar parámetro: ${e.localizedMessage}"
            }
        }
    }

    /**
     * Actualiza el perfil médico y operativo de un buzo.
     */
    fun updateDiverProfile(diver: User) {
        viewModelScope.launch {
            try {
                repository.userDao.update(diver)
                _actionFeedback.value = "Ficha médica y operativa de ${diver.name} actualizada."
            } catch (e: Exception) {
                _actionFeedback.value = "Error al actualizar perfil de buzo: ${e.localizedMessage}"
            }
        }
    }

    /**
     * Limpia el mensaje de feedback.
     */
    fun clearFeedback() {
        _actionFeedback.value = null
    }

    // ─── Factory ─────────────────────────────────────────────────────────────

    /**
     * Fábrica para crear instancias de [HrViewModel] con inyección de repositorio.
     */
    class Factory(private val repository: AquaCheckRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(HrViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return HrViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
