package com.example.aquacheck.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.aquacheck.model.local.entities.User
import com.example.aquacheck.model.repository.AquaCheckRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel del módulo Perfil de Usuario.
 *
 * Su responsabilidad es doble:
 * 1. **Exponer los datos del usuario activo** para que [ProfileScreen] los muestre
 *    en campos de solo lectura.
 * 2. **Gestionar la acción de cerrar sesión**, notificando a la UI para que
 *    limpie el back stack y regrese al Login.
 *
 * Los datos del perfil son de solo lectura en el MVP: el alta de usuarios
 * la gestiona RRHH externamente. El botón "Guardar cambios" simula la acción
 * visualmente pero no persiste cambios reales en la BD.
 *
 * @param loggedInUser El usuario cuya sesión está activa. Se recibe desde [AppNavigation]
 *        a través de la fábrica, evitando una segunda consulta a Room.
 * @param onLogout Callback que invoca [AuthViewModel.logout] en el nivel del NavGraph,
 *        garantizando que el estado de sesión se limpie antes de navegar al Login.
 */
class ProfileViewModel(
    val loggedInUser: User,
    private val onLogout: () -> Unit
) : ViewModel() {

    // ─── Datos del perfil en edición ─────────────────────────────────────────

    /**
     * Nombre visible del usuario. En el MVP no se persiste, solo se muestra.
     * Al hacer clic en "Guardar cambios", se emitiría [saveSuccess] como señal visual.
     */
    private val _displayName = MutableStateFlow(loggedInUser.name)
    val displayName: StateFlow<String> = _displayName.asStateFlow()

    /**
     * Email de contacto simulado. Generado automáticamente a partir del nombre del usuario
     * para que el campo no aparezca vacío. En producción, vendría de la tabla [User].
     */
    val simulatedEmail: String =
        "${loggedInUser.name.lowercase().replace(" ", ".")}@aquachile.cl"

    /**
     * Centro de operaciones simulado. Representaría el centro físico asignado al usuario
     * en el sistema de RRHH. En el MVP todos los usuarios comparten el mismo centro.
     */
    val simulatedCenter: String = "Centro Puerto Montt — Región de Los Lagos"

    // ─── Señales de UI ────────────────────────────────────────────────────────

    /**
     * Señal de un solo disparo que notifica a la UI que el "guardado" fue exitoso.
     * En el MVP solo muestra retroalimentación visual (ej. Toast o cambio de FAB).
     * Se reinicia con [onSaveHandled].
     */
    private val _saveSuccess = MutableStateFlow(false)
    val saveSuccess: StateFlow<Boolean> = _saveSuccess.asStateFlow()

    // ─── Acciones ─────────────────────────────────────────────────────────────

    /**
     * Simula el guardado de cambios del perfil.
     * En una versión con backend, aquí se haría un PUT al API de RRHH.
     */
    fun saveProfile() {
        viewModelScope.launch {
            // Simulación: simplemente notificamos éxito sin escribir en BD.
            _saveSuccess.value = true
        }
    }

    /** Reinicia la señal [saveSuccess] tras que la UI la procesa. */
    fun onSaveHandled() {
        _saveSuccess.value = false
    }

    /**
     * Delega el cierre de sesión al callback inyectado.
     * Separar la lógica de navegación del ViewModel es una práctica MVVM estricta:
     * el ViewModel no debe conocer el [androidx.navigation.NavController] directamente.
     */
    fun logout() {
        onLogout()
    }

    // ─── Factory ─────────────────────────────────────────────────────────────

    /**
     * Fábrica que inyecta el usuario logueado y el callback de logout.
     * El callback viene de [AppNavigation], que sí tiene acceso al NavController.
     */
    class Factory(
        private val loggedInUser: User,
        private val onLogout    : () -> Unit
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return ProfileViewModel(loggedInUser, onLogout) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
