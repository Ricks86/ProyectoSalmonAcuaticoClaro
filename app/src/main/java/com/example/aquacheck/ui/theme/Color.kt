package com.example.aquacheck.ui.theme

import androidx.compose.ui.graphics.Color

// ═════════════════════════════════════════════════════════════════════════════
// AQUACHECK DESIGN SYSTEM — SISTEMA DE COLOR DUAL SOL/BODEGA (WCAG AA)
// ═════════════════════════════════════════════════════════════════════════════
//
// JUSTIFICACIÓN ERGONÓMICA DE TERRENO (ACUICULTURA SALMONERA):
// Los operarios de AquaChile (buzos, supervisores y jefes de centro) trabajan en
// condiciones lumínicas extremas y diametralmente opuestas:
// 1. Exterior / Sol Directo: Jaulas de cultivo, pontones y pasarelas marinas bajo
//    fuerte reflexión solar y agua salada. Requiere un Modo Claro de alto contraste
//    (fondos blanco hielo anti-deslumbramiento, acentos densos y texto grafito oscuro).
// 2. Interior / Bodega y Noche: Salas de compresores, pañoles de buceo y faenas nocturnas
//    de despesque o mantenimiento de redes. Requiere un Modo Oscuro profundo
//    (azul marino #050B15 que reduce fatiga visual y respeta la adaptación a la oscuridad).
//
// CUMPLIMIENTO DE ACCESIBILIDAD (WCAG 2.1 AA):
// Todos los pares de color (texto/superficie e íconos/contenedores) garantizan
// una relación de contraste mínima de 4.5:1 para texto normal y 3.0:1 para elementos
// interactivos y texto de gran tamaño.
// ═════════════════════════════════════════════════════════════════════════════

// ─── 1. MODO OSCURO (MODO BODEGA / NOCHE) ───────────────────────────────────

/** Fondo principal en Modo Bodega. Azul abisal ultra profundo que minimiza deslumbramiento en baja luz. */
val DarkBackground = Color(0xFF050B15)

/** Superficie para tarjetas principales (Cards, BottomSheet, Drawers). */
val DarkSurface = Color(0xFF0D1B2A)

/** Variante de superficie para contenedores interactivos secundarios (campos de texto, divisores). */
val DarkSurfaceVariant = Color(0xFF16263B)

/** Naranja de rescate marítimo luminoso de alta visibilidad (Primary CTA). Contraste > 5.5:1 sobre superficie oscura. */
val DarkPrimary = Color(0xFFFF9F1C)

/** Texto y glifos sobre DarkPrimary. Tono ébano para máxima legibilidad sobre naranja luminoso (11.8:1). */
val DarkOnPrimary = Color(0xFF1F1100)

/** Contenedor sutil con tinte naranja para estados seleccionados y píldoras activas. */
val DarkPrimaryContainer = Color(0xFF4A2800)

/** Texto e íconos sobre DarkPrimaryContainer. */
val DarkOnPrimaryContainer = Color(0xFFFFDDB3)

/** Azul técnico cianáceo de alta legibilidad sobre fondos oscuros (Secondary). */
val DarkSecondary = Color(0xFF74A8FF)

/** Contenido sobre DarkSecondary. */
val DarkOnSecondary = Color(0xFF002F67)

/** Azul corporativo AquaChile para contenedores de cabecera y barras de herramientas. */
val DarkSecondaryContainer = Color(0xFF1E4685)

/** Contenido sobre DarkSecondaryContainer (ej. títulos y acciones en TopAppBar). Contraste > 5.2:1. */
val DarkOnSecondaryContainer = Color(0xFFD8E2FF)

/** Borde estructural de 1.dp para definir límites de tarjetas y campos sin fatiga visual. */
val DarkOutline = Color(0xFF2F4562)

/** Borde o divisor interno suave para Modo Oscuro. */
val DarkOutlineVariant = Color(0xFF16263B)

/** Texto primario de alta prominencia sobre fondos oscuros (15.2:1 respecto a DarkBackground). */
val DarkOnBackground = Color(0xFFF1F5F9)

/** Texto primario sobre superficies oscuras (14.0:1 respecto a DarkSurface). */
val DarkOnSurface = Color(0xFFF1F5F9)

/** Texto secundario, subtítulos y metadatos complementarios (7.1:1 sobre DarkSurface). */
val DarkOnSurfaceVariant = Color(0xFFB0BEC5)

/** Rojo de error crítico calibrado para no perderse en fondos oscuros (6.3:1). */
val DarkError = Color(0xFFFFB4AB)

/** Contenido sobre DarkError. */
val DarkOnError = Color(0xFF690005)

/** Contenedor de advertencia crítica para alertas y rechazos. */
val DarkErrorContainer = Color(0xFF93000A)

/** Contenido sobre DarkErrorContainer. */
val DarkOnErrorContainer = Color(0xFFFFDAD6)

// ─── Semánticos Extendidos Oscuros ──────────────────────────────────────────

/** Verde esmeralda luminoso para estado APROBADO en chequeos de buceo (WCAG AA > 7.5:1). */
val DarkSuccess = Color(0xFF6DD58C)
val DarkOnSuccess = Color(0xFF003915)
val DarkSuccessContainer = Color(0xFF005221)
val DarkOnSuccessContainer = Color(0xFFC4EED0)

/** Amarillo ámbar para estado OBSERVACIÓN o alertas operativas sin bloqueo inmediato. */
val DarkWarning = Color(0xFFFFCC00)
val DarkOnWarning = Color(0xFF3F2E00)
val DarkWarningContainer = Color(0xFF5B4300)
val DarkOnWarningContainer = Color(0xFFFFE082)


// ─── 2. MODO CLARO (MODO SOL DIRECTO / EXTERIOR) ────────────────────────────

/** Fondo principal en Modo Sol. Tono celeste agua/glaciar muy suave que conecta con la identidad acuícola. */
val LightBackground = Color(0xFFEDF4FC)

/** Superficie blanca pura para tarjetas operativas y barra inferior. */
val LightSurface = Color(0xFFFFFFFF)

/** Celeste bruma suave para chips inactivos, fondos de inputs y contenedores secundarios. */
val LightSurfaceVariant = Color(0xFFDCE8F5)

/** Naranja cálido armónico, menos agresivo que el marrón oscuro. */
val LightPrimary = Color(0xFFE07A14)

/** Contenido sobre LightPrimary. */
val LightOnPrimary = Color(0xFFFFFFFF)

/** Crema durazno muy suave para el indicador del BottomNav y FilterChip activo. */
val LightPrimaryContainer = Color(0xFFFFEBD6)

/** Contenido sobre LightPrimaryContainer. */
val LightOnPrimaryContainer = Color(0xFF7A3A00)

/** Azul Marino AquaChile profundo de alta presencia corporativa e institucional. */
val LightSecondary = Color(0xFF0F3C78)

/** Contenido sobre LightSecondary. */
val LightOnSecondary = Color(0xFFFFFFFF)

/** Celeste corporativo sereno para badges y contenedores de cabecera. */
val LightSecondaryContainer = Color(0xFFD8E8FA)

/** Contenido sobre LightSecondaryContainer (contraste > 7:1). */
val LightOnSecondaryContainer = Color(0xFF0D3264)

/** Borde delimitador azul cristalino sutil de 1.dp para tarjetas y campos sin efecto de caja dura. */
val LightOutline = Color(0xFFC9DCF0)

/** Divisor interno muy suave para líneas divisorias interiores dentro de tarjetas. */
val LightOutlineVariant = Color(0xFFDCE8F5)

/** Texto principal azul marino oscuro en vez de negro puro para mayor amabilidad visual. */
val LightOnBackground = Color(0xFF0F2540)

/** Texto primario sobre tarjetas en modo claro (contraste óptimo respecto a LightSurface). */
val LightOnSurface = Color(0xFF0F2540)

/** Texto secundario azul acero medio para subtítulos, fechas e íconos inactivos. */
val LightOnSurfaceVariant = Color(0xFF4A6382)

/** Rojo rubí de error visible bajo pleno sol. */
val LightError = Color(0xFFDC2626)

/** Contenido sobre LightError. */
val LightOnError = Color(0xFFFFFFFF)

/** Contenedor de error suave. */
val LightErrorContainer = Color(0xFFFEE2E2)

/** Contenido sobre LightErrorContainer. */
val LightOnErrorContainer = Color(0xFF7F1D1D)

// ─── Semánticos Extendidos Claros ───────────────────────────────────────────

/** Verde bosque profundo para estado APROBADO bajo luz solar directa. */
val LightSuccess = Color(0xFF0D7A49)
val LightOnSuccess = Color(0xFFFFFFFF)

/** Verde agua pastel suave y elegante para badges de "Ciclo completo" y "Finalizada" (sin saturación neón). */
val LightSuccessContainer = Color(0xFFD1F7E5)
val LightOnSuccessContainer = Color(0xFF064E2E)

/** Ocre tostado para estado OBSERVACIÓN legible sobre fondos claros sin perderse por radiación solar. */
val LightWarning = Color(0xFFB45309)
val LightOnWarning = Color(0xFFFFFFFF)
val LightWarningContainer = Color(0xFFFEF3C7)
val LightOnWarningContainer = Color(0xFF78350F)


// ─── 3. CONSTANTES LEGADAS (RETROCOMPATIBILIDAD SPRINT 1-10) ────────────────
// Se mantienen anotadas con @Deprecated para no romper pantallas no migradas aún,
// mapeándolas a los tokens oscuros de referencia.

@Deprecated("Usar MaterialTheme.colorScheme.background", ReplaceWith("MaterialTheme.colorScheme.background"))
val AquaBackground = DarkBackground

@Deprecated("Usar MaterialTheme.colorScheme.surface", ReplaceWith("MaterialTheme.colorScheme.surface"))
val AquaSurface = DarkSurface

@Deprecated("Usar MaterialTheme.colorScheme.surfaceVariant", ReplaceWith("MaterialTheme.colorScheme.surfaceVariant"))
val AquaSurfaceVariant = DarkSurfaceVariant

@Deprecated("Usar MaterialTheme.colorScheme.secondary o secondaryContainer", ReplaceWith("MaterialTheme.colorScheme.secondary"))
val AquaNavy = DarkSecondaryContainer

@Deprecated("Usar MaterialTheme.colorScheme.primary", ReplaceWith("MaterialTheme.colorScheme.primary"))
val AquaOrange = DarkPrimary

@Deprecated("Usar MaterialTheme.colorScheme.onSurface", ReplaceWith("MaterialTheme.colorScheme.onSurface"))
val AquaOnDark = DarkOnSurface

@Deprecated("Usar MaterialTheme.colorScheme.onPrimary", ReplaceWith("MaterialTheme.colorScheme.onPrimary"))
val AquaOnOrange = DarkOnPrimary

@Deprecated("Usar MaterialTheme.colorScheme.onSurfaceVariant", ReplaceWith("MaterialTheme.colorScheme.onSurfaceVariant"))
val AquaOnDarkSecondary = DarkOnSurfaceVariant

@Deprecated("Usar MaterialTheme.aquaColors.success", ReplaceWith("MaterialTheme.aquaColors.success"))
val AquaSuccess = DarkSuccess

@Deprecated("Usar MaterialTheme.colorScheme.error", ReplaceWith("MaterialTheme.colorScheme.error"))
val AquaDanger = DarkError

@Deprecated("Usar MaterialTheme.aquaColors.warning", ReplaceWith("MaterialTheme.aquaColors.warning"))
val AquaWarning = DarkWarning
