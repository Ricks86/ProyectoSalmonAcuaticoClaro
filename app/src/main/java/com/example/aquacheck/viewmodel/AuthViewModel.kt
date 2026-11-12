package com.example.aquacheck.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.aquacheck.model.local.entities.User
import com.example.aquacheck.model.repository.AquaCheckRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel responsable del estado de autenticación y control de acceso en AquaCheck.
 *
 * Implementa validación real de credenciales (correo corporativo y contraseña)
 * contra la base de datos Room, manteniendo a su vez un selector de usuarios
 * de prueba para agilizar demostraciones pedagógicas y defensas de proyecto.
 *
 * @param repository Repositorio central de datos de AquaCheck.
 */
class AuthViewModel(private val repository: AquaCheckRepository) : ViewModel() {

    /**
     * Lista reactiva de todos los usuarios registrados en el sistema.
     */
    val users: StateFlow<List<User>> = repository.userDao.getAll()
        .stateIn(
            scope          = viewModelScope,
            started        = SharingStarted.WhileSubscribed(5_000),
            initialValue   = emptyList()
        )

    /**
     * Usuario que mantiene la sesión activa en el dispositivo. `null` si no hay sesión iniciada.
     */
    private val _loggedInUser = MutableStateFlow<User?>(null)
    val loggedInUser: StateFlow<User?> = _loggedInUser.asStateFlow()

    /**
     * Mensaje de error resultante del intento de autenticación (credenciales inválidas, etc.).
     */
    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    /**
     * Indicador de carga durante la verificación de credenciales.
     */
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        // Asegura la siembra de datos iniciales en la base de datos local
        viewModelScope.launch {
            repository.populateInitialData()
        }
    }

    /**
     * Intenta autenticar un usuario mediante su correo institucional y contraseña.
     *
     * @param email Correo electrónico corporativo (@aquachile.cl).
     * @param password Contraseña de acceso.
     * @param onSuccess Callback invocado cuando la autenticación es exitosa.
     */
    fun loginWithCredentials(email: String, password: String, onSuccess: () -> Unit = {}) {
        val trimmedEmail = email.trim()
        val trimmedPassword = password.trim()

        if (trimmedEmail.isBlank() || trimmedPassword.isBlank()) {
            _loginError.value = "Por favor ingrese correo electrónico y contraseña."
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _loginError.value = null
            try {
                val user = repository.userDao.authenticate(trimmedEmail, trimmedPassword)
                if (user != null) {
                    _loggedInUser.value = user
                    _loginError.value = null
                    onSuccess()
                } else {
                    _loginError.value = "Credenciales incorrectas. Verifique correo corporativo y contraseña."
                }
            } catch (e: Exception) {
                _loginError.value = "Error al autenticar: ${e.localizedMessage ?: "Error desconocido"}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Inicia sesión directamente con una entidad de usuario (usado por el selector de pruebas o biometría).
     *
     * @param user Usuario a declarar como activo en la sesión.
     */
    fun login(user: User) {
        _loginError.value = null
        _loggedInUser.value = user
    }

    /**
     * Limpia el mensaje de error de autenticación actual.
     */
    fun clearError() {
        _loginError.value = null
    }

    /**
     * Cierra la sesión activa en el dispositivo.
     */
    fun logout() {
        _loggedInUser.value = null
        _loginError.value = null
    }

    // ─── Factory ─────────────────────────────────────────────────────────────

    /**
     * Fábrica para inyectar [AquaCheckRepository] en [AuthViewModel].
     */
    class Factory(private val repository: AquaCheckRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return AuthViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
