package com.example.aquacheck.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.aquacheck.model.local.entities.ProfileCategory
import com.example.aquacheck.model.local.entities.User
import com.example.aquacheck.model.local.entities.UserRole
import com.example.aquacheck.model.local.entities.toProfileCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel del módulo Perfil de Usuario con soporte adaptativo por roles (Sprint 6).
 *
 * Responsabilidades:
 * 1. **Exponer la identidad y rol del usuario activo**, clasificándolo automáticamente
 *    en [ProfileCategory.OPERATIVE] (Buzos y Supervisores) o [ProfileCategory.ADMINISTRATIVE]
 *    (Jefes de Centro y Prevencionistas).
 * 2. **Proveer métricas y credenciales simuladas** requeridas por la normativa marítima chilena
 *    (DIRECTEMAR) para el personal operativo, y estadísticas de auditoría para roles administrativos.
 * 3. **Gestionar la selección interactiva** del nivel de buzo acreditado y la auto-declaración
 *    de aptitud física pre-faena.
 * 4. **Gestionar el cierre de sesión** y la confirmación de guardado de datos simulados.
 *
 * @param loggedInUser El usuario cuya sesión está activa. Inyectado vía [Factory].
 * @param onLogout Callback que limpia la sesión en el NavGraph y redirige al Login.
 */
class ProfileViewModel(
    val loggedInUser: User,
    private val onLogout: () -> Unit
) : ViewModel() {

    // ─── Clasificación RBAC y Categoría ───────────────────────────────────────

    /** Rol del usuario logueado en el sistema. */
    val userRole: UserRole = loggedInUser.role

    /**
     * Categoría del perfil ([ProfileCategory.OPERATIVE] o [ProfileCategory.ADMINISTRATIVE])
     * calculada a partir del rol para determinar la UI especializada.
     */
    val profileCategory: ProfileCategory = userRole.toProfileCategory()

    // ─── Datos Generales y de Contacto ────────────────────────────────────────

    /** Nombre visible del usuario. */
    private val _displayName = MutableStateFlow(loggedInUser.name)
    val displayName: StateFlow<String> = _displayName.asStateFlow()

    /**
     * Email institucional simulado, generado a partir del nombre corporativo.
     */
    val simulatedEmail: String =
        "${loggedInUser.name.lowercase().replace(" ", ".")}@aquachile.cl"

    /**
     * Centro de cultivo o base acuícola asignada al usuario.
     */
    val simulatedCenter: String = "Centro Melinka — Región de Aysén"

    // ─── Datos Operativos (Buzos y Supervisores) ──────────────────────────────

    /** Matrícula oficial de la Dirección General del Territorio Marítimo (DIRECTEMAR). */
    val maritimeRegistration: String = "DIR-MAR-39120-B"

    /** Fecha de vencimiento del examen médico ocupacional hiperbárico. */
    val hyperbaricExamValidity: String = "Vigente hasta 2027-01-20"

    /** Cantidad total de inmersiones certificadas en la bitácora del buzo. */
    val totalLoggedDives: Int = 142

    /** Opciones de nivel de acreditación técnica según el D.S. N° 752. */
    val diverLevels: List<String> = listOf("Básico", "Intermedio", "Comercial", "Especialista")

    /** Nivel de buzo seleccionado/acreditado actualmente. */
    private val _selectedDiverLevel = MutableStateFlow("Comercial")
    val selectedDiverLevel: StateFlow<String> = _selectedDiverLevel.asStateFlow()

    /** Estado legal del contrato y cobertura de seguro hiperbárico. */
    val contractStatus: String = "Vigente / Activo (AquaChile S.A.)"

    /** Opciones para la auto-declaración médica y física pre-inmersión. */
    val physicalStatusOptions: List<String> = listOf("Óptimo", "Regular", "Enfermo")

    /** Estado físico auto-declarado por el operario antes de la faena. */
    private val _selectedPhysicalStatus = MutableStateFlow("Óptimo")
    val selectedPhysicalStatus: StateFlow<String> = _selectedPhysicalStatus.asStateFlow()

    // ─── Datos Administrativos (Jefe de Centro y Prevencionista) ──────────────

    /** Total de listas de chequeo de seguridad revisadas y auditadas. */
    val completedChecklistsCount: Int = 12

    /** Total de planes de inmersión en supervisión activa. */
    val activePlansCount: Int = 3

    /** Tasa global de conformidad y aprobación de seguridad en el centro. */
    val approvalRate: String = "98%"

    // ─── Señales de UI ────────────────────────────────────────────────────────

    /** Notificación de confirmación tras simular guardado de cambios. */
    private val _saveSuccess = MutableStateFlow(false)
    val saveSuccess: StateFlow<Boolean> = _saveSuccess.asStateFlow()

    // ─── Acciones e Interacciones ─────────────────────────────────────────────

    /** Actualiza el nivel de buzo acreditado seleccionado por el usuario. */
    fun selectDiverLevel(level: String) {
        _selectedDiverLevel.value = level
    }

    /** Actualiza la auto-declaración de estado físico diario del operario. */
    fun selectPhysicalStatus(status: String) {
        _selectedPhysicalStatus.value = status
    }

    /**
     * Simula el guardado de modificaciones del perfil o de la declaración médica.
     */
    fun saveProfile() {
        viewModelScope.launch {
            _saveSuccess.value = true
        }
    }

    /** Restablece la bandera [saveSuccess] una vez que la UI ha emitido el feedback. */
    fun onSaveHandled() {
        _saveSuccess.value = false
    }

    /** Dispara el cierre de sesión mediante el callback del NavGraph. */
    fun logout() {
        onLogout()
    }

    // ─── Factory ─────────────────────────────────────────────────────────────

    /**
     * Fábrica de creación de instancias de [ProfileViewModel].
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

