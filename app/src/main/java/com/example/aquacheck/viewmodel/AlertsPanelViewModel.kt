package com.example.aquacheck.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.aquacheck.model.local.entities.SafetyAlert
import com.example.aquacheck.model.local.entities.User
import com.example.aquacheck.model.local.entities.displayName
import com.example.aquacheck.model.repository.AquaCheckRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel para la gestión y auditoría del Panel de Alertas Críticas de Seguridad.
 *
 * Expone de forma reactiva la totalidad de los eventos hiperbáricos y de incumplimiento
 * registrados en la base de datos local, permitiendo al Jefe de Centro o Prevencionista
 * auditar y certificar su revisión sin posibilidad alguna de eliminación.
 *
 * @param repository Repositorio central de datos.
 * @param loggedInUser Usuario autenticado actualmente (Jefe de Centro, Prevencionista o Supervisor).
 */
class AlertsPanelViewModel(
    private val repository: AquaCheckRepository,
    val loggedInUser: User
) : ViewModel() {

    /**
     * Lista reactiva con la totalidad de las alertas registradas históricamente.
     */
    val allAlerts: StateFlow<List<SafetyAlert>> = repository.safetyAlertDao.getAll()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    /**
     * Conteo en tiempo real de las alertas que requieren revisión por jefatura.
     */
    val pendingCount: StateFlow<Int> = repository.safetyAlertDao.observePendingCount()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 0
        )

    private val _actionFeedback = MutableStateFlow<String?>(null)
    val actionFeedback: StateFlow<String?> = _actionFeedback.asStateFlow()

    /**
     * Marca formalmente una alerta crítica como revisada por la jefatura,
     * estampando nombre del auditor y marca temporal sin borrar el registro.
     */
    fun markAlertAsReviewed(alertId: Int) {
        viewModelScope.launch {
            try {
                val reviewerLabel = "${loggedInUser.name} (${loggedInUser.role.displayName()})"
                repository.safetyAlertDao.markAsReviewed(
                    alertId = alertId,
                    reviewedBy = reviewerLabel,
                    timestamp = System.currentTimeMillis()
                )
                _actionFeedback.value = "Alerta #$alertId marcada como revisada. Trazabilidad histórica conservada."
            } catch (e: Exception) {
                _actionFeedback.value = "Error al registrar revisión: ${e.localizedMessage}"
            }
        }
    }

    fun clearFeedback() {
        _actionFeedback.value = null
    }

    // ─── Factory ─────────────────────────────────────────────────────────────

    class Factory(
        private val repository: AquaCheckRepository,
        private val loggedInUser: User
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AlertsPanelViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return AlertsPanelViewModel(repository, loggedInUser) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
