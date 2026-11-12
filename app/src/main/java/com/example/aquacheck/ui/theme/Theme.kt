package com.example.aquacheck.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// ═════════════════════════════════════════════════════════════════════════════
// EXTENSIÓN SEMÁNTICA PARA EL DOMINIO DE CHEQUEO DE BUCEO (DIRECTEMAR)
// ═════════════════════════════════════════════════════════════════════════════

/**
 * Tokens de color semánticos extendidos requeridos para los estados de auditoría
 * de seguridad marítima (Éxito/Aprobado y Advertencia/Observación con sus respectivos
 * fondos y textos de contraste).
 *
 * Se modela como [@Immutable] para optimizar recomposiciones en Jetpack Compose.
 */
@Immutable
data class AquaExtendedColors(
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val onWarning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color
)

/** Tokens extendidos para Modo Bodega / Noche. */
val DarkAquaExtendedColors = AquaExtendedColors(
    success            = DarkSuccess,
    onSuccess          = DarkOnSuccess,
    successContainer   = DarkSuccessContainer,
    onSuccessContainer = DarkOnSuccessContainer,
    warning            = DarkWarning,
    onWarning          = DarkOnWarning,
    warningContainer   = DarkWarningContainer,
    onWarningContainer = DarkOnWarningContainer
)

/** Tokens extendidos para Modo Sol Directo / Exterior. */
val LightAquaExtendedColors = AquaExtendedColors(
    success            = LightSuccess,
    onSuccess          = LightOnSuccess,
    successContainer   = LightSuccessContainer,
    onSuccessContainer = LightOnSuccessContainer,
    warning            = LightWarning,
    onWarning          = LightOnWarning,
    warningContainer   = LightWarningContainer,
    onWarningContainer = LightOnWarningContainer
)

/**
 * [CompositionLocalProvider] para acceder a los colores extendidos de AquaCheck
 * en cualquier punto del árbol Composable.
 */
val LocalAquaColors = staticCompositionLocalOf { DarkAquaExtendedColors }

/**
 * Acceso directo y idiomático a los colores semánticos de AquaCheck:
 * `MaterialTheme.aquaColors.success`
 */
val MaterialTheme.aquaColors: AquaExtendedColors
    @Composable
    @ReadOnlyComposable
    get() = LocalAquaColors.current

// ═════════════════════════════════════════════════════════════════════════════
// ESQUEMAS DE COLOR MATERIAL 3 DUALES (WCAG AA COMPLIANT)
// ═════════════════════════════════════════════════════════════════════════════

/**
 * Esquema de Color Modo Bodega (Oscuro):
 * Diseñado para salas de máquinas, turnos nocturnos y revisión en bodega.
 */
val DarkColorScheme: ColorScheme = darkColorScheme(
    primary                = DarkPrimary,
    onPrimary              = DarkOnPrimary,
    primaryContainer       = DarkPrimaryContainer,
    onPrimaryContainer     = DarkOnPrimaryContainer,
    secondary              = DarkSecondary,
    onSecondary            = DarkOnSecondary,
    secondaryContainer     = DarkSecondaryContainer,
    onSecondaryContainer   = DarkOnSecondaryContainer,
    background             = DarkBackground,
    onBackground           = DarkOnBackground,
    surface                = DarkSurface,
    onSurface              = DarkOnSurface,
    surfaceVariant         = DarkSurfaceVariant,
    onSurfaceVariant       = DarkOnSurfaceVariant,
    outline                = DarkOutline,
    outlineVariant         = DarkOutlineVariant,
    error                  = DarkError,
    onError                = DarkOnError,
    errorContainer         = DarkErrorContainer,
    onErrorContainer       = DarkOnErrorContainer
)

/**
 * Esquema de Color Modo Sol Directo (Claro):
 * Diseñado para uso sobre pontones, pasarelas y jaulas a pleno sol con alta radiación.
 */
val LightColorScheme: ColorScheme = lightColorScheme(
    primary                = LightPrimary,
    onPrimary              = LightOnPrimary,
    primaryContainer       = LightPrimaryContainer,
    onPrimaryContainer     = LightOnPrimaryContainer,
    secondary              = LightSecondary,
    onSecondary            = LightOnSecondary,
    secondaryContainer     = LightSecondaryContainer,
    onSecondaryContainer   = LightOnSecondaryContainer,
    background             = LightBackground,
    onBackground           = LightOnBackground,
    surface                = LightSurface,
    onSurface              = LightOnSurface,
    surfaceVariant         = LightSurfaceVariant,
    onSurfaceVariant       = LightOnSurfaceVariant,
    outline                = LightOutline,
    outlineVariant         = LightOutlineVariant,
    error                  = LightError,
    onError                = LightOnError,
    errorContainer         = LightErrorContainer,
    onErrorContainer       = LightOnErrorContainer
)

// ═════════════════════════════════════════════════════════════════════════════
// TEMA RAÍZ Y PROVEEDOR GLOBAL
// ═════════════════════════════════════════════════════════════════════════════

/**
 * Tema principal de AquaCheck. Soporta conmutación reactiva en vivo entre Modo Sol
 * y Modo Bodega, inyectando tanto el [ColorScheme] de Material 3 como los [AquaExtendedColors].
 *
 * @param darkTheme `true` para Modo Bodega (oscuro), `false` para Modo Sol (claro).
 *                  Por defecto utiliza la preferencia del sistema operativo si no se sobreescribe.
 */
@Composable
fun AquaCheckTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkAquaExtendedColors else LightAquaExtendedColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            // Por defecto en pantallas con barras superiores azul marino (#0F3C78 / #1E4685),
            // los íconos de la barra de estado deben contrastar en blanco (isAppearanceLightStatusBars = false).
            insetsController.isAppearanceLightStatusBars = false
        }
    }

    CompositionLocalProvider(LocalAquaColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography  = Typography,
            content     = content
        )
    }
}

// ═════════════════════════════════════════════════════════════════════════════
// HELPERS DEL DESIGN SYSTEM PARA FORMULARIOS Y ENTRADA DE DATOS
// ═════════════════════════════════════════════════════════════════════════════

/**
 * Colores estándar y dinámicos para [androidx.compose.material3.OutlinedTextField].
 *
 * Consume dinámicamente [MaterialTheme.colorScheme], adaptándose automáticamente
 * si el usuario activa el Modo Sol ☀️ o Modo Bodega 🌙 sin romper la estética náutica.
 */
@Composable
fun aquaTextFieldColors(
    focusedBorderColor      : Color = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor    : Color = MaterialTheme.colorScheme.outline,
    focusedLabelColor       : Color = MaterialTheme.colorScheme.primary,
    unfocusedLabelColor     : Color = MaterialTheme.colorScheme.onSurfaceVariant,
    focusedTextColor        : Color = MaterialTheme.colorScheme.onSurface,
    unfocusedTextColor      : Color = MaterialTheme.colorScheme.onSurface,
    cursorColor             : Color = MaterialTheme.colorScheme.primary,
    focusedContainerColor   : Color = Color.Transparent,
    unfocusedContainerColor : Color = Color.Transparent,
    errorBorderColor        : Color = MaterialTheme.colorScheme.error,
    errorTextColor          : Color = MaterialTheme.colorScheme.onSurface,
    errorLabelColor         : Color = MaterialTheme.colorScheme.error
): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedBorderColor      = focusedBorderColor,
    unfocusedBorderColor    = unfocusedBorderColor,
    focusedLabelColor       = focusedLabelColor,
    unfocusedLabelColor     = unfocusedLabelColor,
    focusedTextColor        = focusedTextColor,
    unfocusedTextColor      = unfocusedTextColor,
    cursorColor             = cursorColor,
    focusedContainerColor   = focusedContainerColor,
    unfocusedContainerColor = unfocusedContainerColor,
    errorBorderColor        = errorBorderColor,
    errorTextColor          = errorTextColor,
    errorLabelColor         = errorLabelColor
)
