package com.example.aquacheck

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.aquacheck.model.local.AquaCheckDatabase
import com.example.aquacheck.model.repository.AquaCheckRepository
import com.example.aquacheck.ui.theme.AquaCheckTheme
import com.example.aquacheck.view.navigation.AppNavigation

/**
 * Única Activity de la aplicación (Single-Activity Architecture).
 *
 * Administra el estado reactivo global del tema visual (Modo Sol ☀️ / Modo Bodega 🌙),
 * persistido mediante [rememberSaveable] para sobrevivir a rotaciones de pantalla y cambios de configuración.
 * Inyecta el repositorio a [AppNavigation] y permite alternar dinámicamente el tema en vivo.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Inyección de dependencias manual:
        // Room garantiza que getInstance retorne siempre la misma instancia (Singleton).
        val database   = AquaCheckDatabase.getInstance(applicationContext)
        val repository = AquaCheckRepository(database)

        setContent {
            // Modo Bodega (oscuro) por defecto para entornos de interior/noche en faenas acuícolas
            var isDarkTheme by rememberSaveable { mutableStateOf(true) }

            AquaCheckTheme(darkTheme = isDarkTheme) {
                AppNavigation(
                    repository    = repository,
                    isDarkTheme   = isDarkTheme,
                    onToggleTheme = { isDarkTheme = !isDarkTheme }
                )
            }
        }
    }
}
