package com.example.aquacheck.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.aquacheck.model.local.entities.User
import com.example.aquacheck.model.local.entities.UserRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

// Extensión de delegado para inicializar DataStore como Singleton a nivel de Context
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "aquacheck_session")

/**
 * Modelo inmutable que representa la sesión activa persistida en el dispositivo.
 */
data class UserSession(
    val userId: Int,
    val name: String,
    val role: UserRole,
    val email: String
)

/**
 * Gestor de Persistencia de Sesión y Configuración Offline mediante Jetpack DataStore (Preferences).
 *
 * Reemplaza el almacenamiento volátil en memoria RAM, garantizando que cuando un buzo o supervisor
 * opere en zonas marítimas sin cobertura celular ("Modo Alta Mar") la sesión permanezca activa
 * ante reinicios de la aplicación o apagados accidentales del terminal.
 *
 * @param context Contexto de la aplicación.
 */
class SessionPreferences(private val context: Context) {

    companion object {
        private val KEY_USER_ID = intPreferencesKey("session_user_id")
        private val KEY_USER_NAME = stringPreferencesKey("session_user_name")
        private val KEY_USER_ROLE = stringPreferencesKey("session_user_role")
        private val KEY_USER_EMAIL = stringPreferencesKey("session_user_email")
        private val KEY_OFFLINE_SIMULATION = booleanPreferencesKey("is_offline_simulation_active")
        private val KEY_BACKEND_URL = stringPreferencesKey("backend_base_url")
        private val KEY_PORT_CLOSED_SIMULATION = booleanPreferencesKey("is_port_closed_simulation")
    }

    /**
     * Flujo reactivo que emite los datos de la sesión guardada o `null` si no hay sesión abierta.
     */
    val userSession: Flow<UserSession?> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            val userId = preferences[KEY_USER_ID] ?: return@map null
            val name = preferences[KEY_USER_NAME] ?: return@map null
            val roleStr = preferences[KEY_USER_ROLE] ?: return@map null
            val email = preferences[KEY_USER_EMAIL] ?: ""

            try {
                val role = UserRole.valueOf(roleStr)
                UserSession(
                    userId = userId,
                    name = name,
                    role = role,
                    email = email
                )
            } catch (e: IllegalArgumentException) {
                null
            }
        }

    /**
     * Flujo reactivo del conmutador de simulación de "Modo Alta Mar" (Desconexión de Red).
     */
    val isOfflineSimulation: Flow<Boolean> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[KEY_OFFLINE_SIMULATION] ?: false
        }

    /**
     * Persiste de forma asíncrona la sesión del usuario autenticado en disco.
     *
     * @param user Entidad del usuario que inicia sesión.
     */
    suspend fun saveUserSession(user: User) {
        context.dataStore.edit { preferences ->
            preferences[KEY_USER_ID] = user.id
            preferences[KEY_USER_NAME] = user.name
            preferences[KEY_USER_ROLE] = user.role.name
            preferences[KEY_USER_EMAIL] = user.email
        }
    }

    /**
     * Cierra la sesión activa eliminando las credenciales almacenadas en DataStore.
     */
    suspend fun clearSession() {
        context.dataStore.edit { preferences ->
            preferences.remove(KEY_USER_ID)
            preferences.remove(KEY_USER_NAME)
            preferences.remove(KEY_USER_ROLE)
            preferences.remove(KEY_USER_EMAIL)
        }
    }

    /**
     * Activa o desactiva la simulación de pérdida de red para la defensa del proyecto.
     *
     * @param enabled `true` para simular "Modo Alta Mar" desconectado.
     */
    suspend fun setOfflineSimulation(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_OFFLINE_SIMULATION] = enabled
        }
    }

    /**
     * Flujo reactivo con la URL base del servidor Spring Boot configurada por el usuario.
     */
    val backendUrl: Flow<String?> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[KEY_BACKEND_URL]
        }

    /**
     * Persiste la URL o IP del servidor Spring Boot en DataStore para sobrevivir reinicios.
     */
    suspend fun saveBackendUrl(url: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_BACKEND_URL] = url
        }
    }

    /**
     * Flujo reactivo del estado simulado de Capitanía de Puerto (Abierto / Cerrado por mal clima).
     */
    val isPortClosedSimulation: Flow<Boolean> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[KEY_PORT_CLOSED_SIMULATION] ?: false
        }

    /**
     * Activa o desactiva la simulación de puerto cerrado por mal clima para pruebas y defensa.
     */
    suspend fun setPortClosedSimulation(closed: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_PORT_CLOSED_SIMULATION] = closed
        }
    }
}
