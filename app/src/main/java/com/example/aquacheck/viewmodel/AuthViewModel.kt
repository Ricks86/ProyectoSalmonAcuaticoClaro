package com.example.aquacheck.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.aquacheck.data.preferences.SessionPreferences
import com.example.aquacheck.model.local.entities.User
import com.example.aquacheck.model.repository.AquaCheckRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel responsable del estado de autenticación, control de acceso y persistencia de sesión segura.
 *
 * Utiliza Jetpack DataStore ([SessionPreferences]) para retener las credenciales del usuario
 * en almacenamiento interno seguro, evitando que los buzos o supervisores en faenas marítimas
 * tengan que autenticarse nuevamente si el terminal se apaga o reinicia en alta mar.
 *
 * @param repository Repositorio central de datos de AquaCheck.
 * @param sessionPreferences Gestor de sesión persistente con DataStore Preferences.
 */
class AuthViewModel(
    private val repository: AquaCheckRepository,
    private val sessionPreferences: SessionPreferences
) : ViewModel() {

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
     * Indica si ya se verificó la sesión previa persistida en DataStore al arrancar la app.
     */
    private val _isSessionRestored = MutableStateFlow(false)
    val isSessionRestored: StateFlow<Boolean> = _isSessionRestored.asStateFlow()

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
        viewModelScope.launch {
            // 1. Asegurar la siembra de datos iniciales en Room
            repository.populateInitialData()

            // 2. Restaurar sesión persistida desde DataStore si existe
            val savedSession = sessionPreferences.userSession.firstOrNull()
            if (savedSession != null) {
                val user = repository.userDao.getById(savedSession.userId)
                if (user != null) {
                    _loggedInUser.value = user
                }
            }
            _isSessionRestored.value = true
        }
    }

    /**
     * Intenta autenticar un usuario mediante su correo institucional y contraseña.
     * Al tener éxito, persiste la sesión en DataStore.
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
                    sessionPreferences.saveUserSession(user)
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
        viewModelScope.launch {
            sessionPreferences.saveUserSession(user)
        }
    }

    /**
     * Limpia el mensaje de error de autenticación actual.
     */
    fun clearError() {
        _loginError.value = null
    }

    /**
     * Cierra la sesión activa en el dispositivo y limpia DataStore.
     */
    fun logout() {
        _loggedInUser.value = null
        _loginError.value = null
        viewModelScope.launch {
            sessionPreferences.clearSession()
        }
    }

    // ─── Factory ─────────────────────────────────────────────────────────────

    /**
     * Fábrica para inyectar [AquaCheckRepository] y [SessionPreferences] en [AuthViewModel].
     */
    class Factory(
        private val repository: AquaCheckRepository,
        private val sessionPreferences: SessionPreferences
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return AuthViewModel(repository, sessionPreferences) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
