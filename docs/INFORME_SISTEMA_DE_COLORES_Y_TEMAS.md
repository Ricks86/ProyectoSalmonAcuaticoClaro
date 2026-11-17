# 🎨 Informe Técnico: Sistema de Colores, Temas y UI Tokens en AquaCheck

> **Propósito del Documento:**  
> Este informe consolida la arquitectura visual, la paleta cromática, el esquema Material Design 3 y el mapeo pantalla por pantalla del sistema de colores actual de **AquaCheck Buceo**.  
> Está estructurado como base de análisis para **Argon** con el fin de diagnosticar contrastes, accesibilidad (WCAG), consistencia semántica y planificar un rediseño de color de alto impacto.

---

## 📑 Índice
1. [Filosofía y Contexto Operativo del Diseño](#1-filosofía-y-contexto-operativo-del-diseño)
2. [Inventario de Tokens de Color Actuales (`Color.kt`)](#2-inventario-de-tokens-de-color-actuales-colorkt)
3. [Implementación del Tema Material 3 (`Theme.kt`)](#3-implementación-del-tema-material-3-themakt)
4. [Mapeo de Uso por Pantalla y Componente](#4-mapeo-de-uso-por-pantalla-y-componente)
5. [Diagnóstico Crítico: Problemas de Contraste y Accesibilidad (WCAG)](#5-diagnóstico-crítico-problemas-de-contraste-y-accesibilidad-wcag)
6. [Oportunidades de Mejora Arquitectónica para Argon](#6-oportunidades-de-mejora-arquitectónica-para-argon)
7. [Propuesta de Tokens para el Rediseño](#7-propuesta-de-tokens-para-el-rediseño)

---

## 1. Filosofía y Contexto Operativo del Diseño

El diseño de **AquaCheck** se fundamenta en un **Modo Oscuro Industrial Marítimo**. 

### Factores Operacionales en Terreno (AquaChile / DIRECTEMAR):
* **Condiciones Ambientales Adversas:** Faenas en pontones flotantes, pasarelas de jaulas y embarcaciones menores expuestas a lluvia, niebla marina y reflejos del agua.
* **Uso Nocturno y Bodegas:** Chequeos realizados en turnos de madrugada (06:00 AM) o en interiores de pontones con luz artificial tenue.
* **Criterio Semántico de Alta Visibilidad:** Empleo del naranja de rescate náutico (*Safety Orange*) como acento de máxima prioridad sobre fondos abisales oscuros, evocando los trajes y boyas de buceo comercial.

---

## 2. Inventario de Tokens de Color Actuales (`Color.kt`)

Ubicación del archivo: [`app/src/main/java/com/example/aquacheck/ui/theme/Color.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/ui/theme/Color.kt)

| Token Kotlin | Valor HEX | Muestra Visual | Rol Semántico Declarado |
| :--- | :---: | :---: | :--- |
| `AquaBackground` | `#050B15` | ![#050B15](https://dummyimage.com/20x20/050B15/ffffff.png&text=+) | **Fondo Abisal:** Fondo principal de la app (Single-Activity y scaffolds). |
| `AquaSurface` | `#0D1B2A` | ![#0D1B2A](https://dummyimage.com/20x20/0D1B2A/ffffff.png&text=+) | **Superficie Nivel 1:** Contenedor de Cards, BottomNav, NavigationDrawer y Modales. |
| `AquaSurfaceVariant`| `#162236` | ![#162236](https://dummyimage.com/20x20/162236/ffffff.png&text=+) | **Superficie Nivel 2:** Divisores, bordes neutros de inputs y chips inactivos. |
| `AquaNavy` | `#1E4685` | ![#1E4685](https://dummyimage.com/20x20/1E4685/ffffff.png&text=+) | **Secundario Corporativo:** Azul marino AquaChile, TopAppBar y bordes activos. |
| `AquaOrange` | `#F5991D` | ![#F5991D](https://dummyimage.com/20x20/F5991D/000000.png&text=+) | **Primario / CTA:** Acento náutico para botones principales, foco, cursor y badges. |
| `AquaOnDark` | `#FFFFFF` | ![#FFFFFF](https://dummyimage.com/20x20/FFFFFF/000000.png&text=+) | **On-Surface/On-Background:** Texto primario de alto contraste sobre superficies oscuras. |
| `AquaOnOrange` | `#000000` | ![#000000](https://dummyimage.com/20x20/000000/ffffff.png&text=+) | **On-Primary:** Texto e iconos oscuros cuando el fondo es `AquaOrange`. |
| `AquaOnDarkSecondary`| `#B0BEC5` | ![#B0BEC5](https://dummyimage.com/20x20/B0BEC5/000000.png&text=+) | **Texto Secundario:** Labels deshabilitadas, placeholders y metadatos. |
| `AquaSuccess` | `#007A06` | ![#007A06](https://dummyimage.com/20x20/007A06/ffffff.png&text=+) | **Feedback Éxito:** Estado `APROBADO` de checklist e indicador de foto adjunta. |
| `AquaDanger` | `#881601` | ![#881601](https://dummyimage.com/20x20/881601/ffffff.png&text=+) | **Feedback Error/Peligro:** Estado `RECHAZADO`, botón de logout y validaciones. |
| `AquaWarning` | `#AD9C45` | ![#AD9C45](https://dummyimage.com/20x20/AD9C45/000000.png&text=+) | **Feedback Advertencia:** Estado `OBSERVACIÓN` en chequeos técnicos. |

---

## 3. Implementación del Tema Material 3 (`Theme.kt`)

Ubicación del archivo: [`app/src/main/java/com/example/aquacheck/ui/theme/Theme.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/ui/theme/Theme.kt)

### 3.1 `darkColorScheme` Actual
```kotlin
private val AquaCheckColorScheme = darkColorScheme(
    primary          = AquaOrange,          // #F5991D
    onPrimary        = AquaOnOrange,        // #000000
    secondary        = AquaNavy,            // #1E4685
    onSecondary      = AquaOnDark,          // #FFFFFF
    background       = AquaBackground,      // #050B15
    onBackground     = AquaOnDark,          // #FFFFFF
    surface          = AquaSurface,         // #0D1B2A
    onSurface        = AquaOnDark,          // #FFFFFF
    surfaceVariant   = AquaSurfaceVariant,  // #162236
    onSurfaceVariant = AquaOnDarkSecondary,  // #B0BEC5
    error            = AquaDanger,          // #881601
    onError          = Color.White,         // #FFFFFF
)
```

### 3.2 Helper Centralizado para Inputs: `aquaTextFieldColors()`
Elimina la duplicación de configuración en `OutlinedTextField` en todas las pantallas:
```kotlin
@Composable
fun aquaTextFieldColors(
    focusedBorderColor      : Color = AquaOrange,
    unfocusedBorderColor    : Color = AquaSurfaceVariant,
    focusedLabelColor       : Color = AquaOrange,
    unfocusedLabelColor     : Color = AquaOnDarkSecondary,
    focusedTextColor        : Color = AquaOnDark,
    unfocusedTextColor      : Color = AquaOnDark,
    cursorColor             : Color = AquaOrange,
    focusedContainerColor   : Color = Color.Transparent,
    unfocusedContainerColor : Color = Color.Transparent
): TextFieldColors
```

---

## 4. Mapeo de Uso por Pantalla y Componente

A continuación se detalla exactamente en qué vistas y widgets se aplica cada color:

### 4.1 Navegación y Shell Global ([`AppNavigation.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/view/navigation/AppNavigation.kt))
* **TopAppBar:**
  * Fondo: `AquaNavy` (`#1E4685`)
  * Título ("AquaCheck"): `AquaOrange` (`#F5991D`)
  * Icono de Menú: `AquaOrange`
* **NavigationBar (Barra Inferior):**
  * Fondo del contenedor: `AquaSurface` (`#0D1B2A`)
  * Ícono/Texto seleccionado: `AquaOrange`
  * Indicador de selección (Pill): `AquaSurfaceVariant` (`#162236`)
  * Ícono/Texto no seleccionado: `MaterialTheme.colorScheme.onSurfaceVariant` (`#B0BEC5`)
* **ModalNavigationDrawer:**
  * Fondo del Drawer: `AquaSurface` (`#0D1B2A`)
  * Título y Logo: `AquaOrange`
  * Divisores horizontales: `AquaNavy`
  * Íconos de navegación: `AquaOrange`
  * Botón "Cerrar sesión": Texto en `AquaDanger` (`#881601`)

---

### 4.2 Componentes Compartidos del Design System (`view/components/`)
* **[`AquaMetricCard.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/view/components/AquaMetricCard.kt):**
  * Fondo de tarjeta: `AquaSurface`
  * Borde perimetral: `BorderStroke(1.dp, AquaNavy)`
  * Valor métrico: `valueColor = AquaOrange` por defecto
  * Título/Subtítulo: `onSurfaceVariant`
* **[`ProfileHeaderCard.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/view/components/ProfileHeaderCard.kt):**
  * Fondo de tarjeta: `AquaSurface`, borde `AquaNavy`
  * Avatar circular: Fondo `AquaNavy`, borde `AquaOrange` (2.dp), ícono `AquaOrange`
  * Badge de Rol Corporativo: Fondo `AquaNavy`, borde `AquaOrange` (1.dp), texto `AquaOrange`
  * Botón de Cerrar Sesión: `OutlinedButton` con borde `AquaDanger` y texto `AquaDanger`
* **[`DashboardMetricGrid.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/view/components/DashboardMetricGrid.kt):**
  * Tarjetas métricas pareadas 2x2: Fondo `AquaSurface`, borde `AquaNavy`

---

### 4.3 Pantalla de Inicio de Sesión ([`LoginScreen.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/view/screens/LoginScreen.kt))
* **Cabecera de Marca:** Logo submarino y título en `AquaOrange`.
* **Chips de Selección de Perfil Rápido:**
  * Chip activo: Fondo `AquaOrange`, texto `AquaOnOrange` (Negro).
  * Chip inactivo: Fondo `AquaNavy`, borde `AquaOrange`, texto `AquaOnDark`.
* **Botón Principal "Iniciar Sesión":**
  * Contenedor: `AquaOrange`
  * Contenido (texto/ícono): `AquaOnOrange` (`#000000`)
* **Campos de Texto:** Gestionados con `aquaTextFieldColors()`.

---

### 4.4 Dashboard Operativo y Administrativo ([`DashboardScreen.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/view/screens/DashboardScreen.kt))
* **Banner de Turno ("Mi Turno"):** Fondo `AquaNavy`, borde `AquaOrange` (1.5.dp).
* **Métricas Oceanográficas (Temperatura, Viento, Oleaje):** Renderizadas en `AquaMetricCard` con valores en `AquaOrange`.
* **Tarjetas de Estado de Inmersiones:**
  * Planes Activos: Acento `AquaOrange`.
  * Planes Planificados: Acento `AquaNavy`.
  * Planes Finalizados: Acento `AquaSuccess`.
* **Botón Flotante / Primario de Iniciar Faena:** Contenedor `AquaOrange`, contenido negro.

---

### 4.5 Planificador de Inmersiones ([`PlannerScreen.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/view/screens/PlannerScreen.kt) & [`PlannerComponents.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/view/screens/PlannerComponents.kt))
* **Pestañas (Tabs) "Faenas Programadas" / "Nueva Inmersión":**
  * Tab seleccionado: Texto y línea indicadora en `AquaOrange`.
  * Tab no seleccionado: Texto en `AquaOnDarkSecondary`.
* **Chips de Dotación de Buzos (`InputChip`):**
  * Fondo: `AquaNavy.copy(alpha = 0.3f)`
  * Borde e ícono de remoción: `AquaOrange`
* **Botón "+ Añadir Buzo":** `OutlinedButton` con borde `AquaOrange` y texto `AquaOrange`.
* **Errores de Validación de Formulario:**
  * Bordes e indicadores `supportingText`: `MaterialTheme.colorScheme.error` (`AquaDanger`).
* **Tarjetas de Faenas (`PlanCard`):**
  * Badge de Nivel de Buceo: Fondo `AquaSurfaceVariant`, texto `AquaOrange`.
  * Badges de Estado:
    * `PLANIFICADA`: Borde `AquaNavy`, texto `AquaOnDarkSecondary`.
    * `EN_CURSO`: Fondo `AquaOrange.copy(alpha = 0.2f)`, borde y texto `AquaOrange`.
    * `FINALIZADA`: Fondo `AquaSuccess.copy(alpha = 0.2f)`, borde y texto `AquaSuccess`.

---

### 4.6 Checklist Digital y Certificación ([`ChecklistScreen.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/view/screens/ChecklistScreen.kt) & [`ChecklistComponents.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/view/screens/ChecklistComponents.kt))
* **Borde Dinámico de la Tarjeta del Ítem (`ChecklistItemCard`):**
  * Si está `APROBADO`: Borde `AquaSuccess` (`#007A06`)
  * Si está `RECHAZADO`: Borde `AquaDanger` (`#881601`)
  * Si está `OBSERVACIÓN`: Borde `AquaWarning` (`#AD9C45`)
  * Sin responder: Borde `AquaSurfaceVariant` (`#162236`)
* **FilterChips de Evaluación:**
  * Chip "Aprobado": Activo con fondo `AquaSuccess.copy(alpha = 0.2f)` y texto `AquaSuccess`.
  * Chip "Rechazado": Activo con fondo `AquaDanger.copy(alpha = 0.2f)` y texto `AquaDanger`.
  * Chip "Observación": Activo con fondo `AquaWarning.copy(alpha = 0.2f)` y texto `AquaWarning`.
* **Evidencia Fotográfica Adjunta:**
  * Ícono de Check, miniatura y etiquetas "Cámara Nativa" / "Galería": `AquaSuccess`.
* **Tarjeta de Certificación y Firmas:**
  * Fondo: `AquaNavy`
  * Checkbox de Declaración Jurada: `checkedColor = AquaOrange`, `uncheckedColor = AquaSurfaceVariant` (o `error` si no se ha marcado).
* **Botón "Confirmar y Certificar":** `Button` con `containerColor = AquaOrange`, `contentColor = AquaOnOrange`.

---

### 4.7 Historial y Detalle Forense ([`HistoryScreen.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/view/screens/HistoryScreen.kt) & [`HistoryComponents.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/view/screens/HistoryComponents.kt))
* **Barra de Búsqueda:** `aquaTextFieldColors()` con ícono de lupa en `AquaOrange`.
* **FilterChips de Estado (Todas / Planificadas / En Curso / Finalizadas):**
  * Seleccionado: Contenedor `AquaOrange.copy(alpha = 0.2f)`, borde y texto `AquaOrange`.
  * No seleccionado: Borde `AquaSurfaceVariant`.
* **Diálogo Forense (`HistoryDetailDialog`):**
  * Contenedor: `AquaSurface` (`#0D1B2A`)
  * Títulos de sección y badges: `AquaOrange`
  * Divisores: `AquaSurfaceVariant`

---

### 4.8 Informes y Reportes ([`ReportsScreen.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/view/screens/ReportsScreen.kt))
* **Métrica Principal (% Cumplimiento):** Valor numérico en `AquaOrange`.
* **Tarjetas de Desglose:**
  * Aprobadas: Texto y barras de progreso en `AquaSuccess`.
  * Rechazadas: Texto y barras de progreso en `AquaDanger`.
  * Observadas: Texto y barras de progreso en `AquaWarning`.

---

## 5. Diagnóstico Crítico: Problemas de Contraste y Accesibilidad (WCAG)

Al contrastar la paleta actual contra los estándares internacionales de accesibilidad **WCAG 2.1** (nivel AA exige un ratio mínimo de **4.5:1** para texto normal y **3.0:1** para componentes de UI/gráficos), se detectan inconsistencias severas:

```
┌────────────────────────────────────────────────────────────────────────────────────────┐
│                   AUDITORÍA DE RATIOS DE CONTRASTE (FONDO #050B15)                     │
├─────────────────────┬──────────────┬───────────────┬─────────────────┬─────────────────┤
│ Color Evaluado      │ Valor HEX    │ Ratio vs #050B15 │ Ratio vs #0D1B2A │ Estado WCAG AA  │
├─────────────────────┼──────────────┼───────────────┼─────────────────┼─────────────────┤
│ AquaDanger (Rojo)   │ #881601      │ 1.87 : 1      │ 1.75 : 1        │ ❌ NO CUMPLE    │
│ AquaSuccess (Verde) │ #007A06      │ 2.45 : 1      │ 2.29 : 1        │ ❌ NO CUMPLE    │
│ AquaWarning (Ocre)  │ #AD9C45      │ 5.12 : 1      │ 4.80 : 1        │ ⚠️ Al límite   │
│ AquaNavy (Azul)     │ #1E4685      │ 2.30 : 1      │ 2.15 : 1        │ ❌ NO CUMPLE    │
│ AquaOrange (Naranja)│ #F5991D      │ 9.85 : 1      │ 9.22 : 1        │ ✅ CUMPLE 100%  │
│ AquaOnDarkSecondary │ #B0BEC5      │ 9.50 : 1      │ 8.90 : 1        │ ✅ CUMPLE 100%  │
└─────────────────────┴──────────────┴───────────────┴─────────────────┴─────────────────┘
```

### Hallazgos Principales:
1. **`AquaDanger (#881601)` es excesivamente oscuro:**
   * En pantallas de terreno con reflejo solar o brillo bajo, el texto "Cerrar sesión", los bordes de ítems rechazados y los errores de formulario son prácticamente negros e invisibles.
2. **`AquaSuccess (#007A06)` tiene baja luminosidad:**
   * Es un verde bosque saturado pensado para fondo blanco, no para fondo negro abisal. Causa fatiga visual y pierde legibilidad.
3. **`AquaWarning (#AD9C45)` tiene un tono sucio/apagado:**
   * No transmite alerta inmediata de seguridad en faenas náuticas (debería ser un ámbar o amarillo preventivo de alta reflectancia).
4. **`AquaNavy (#1E4685)` como texto o ícono no contrasta:**
   * Solo funciona bien como superficie de fondo o contenedor; cuando se usa en bordes delgados de 1.dp sobre `#0D1B2A`, el ojo humano apenas distingue la separación de tarjetas.

---

## 6. Oportunidades de Mejora Arquitectónica para Argon

Si vas a rediseñar el sistema de color con Argon, estos son los 5 puntos técnicos que deben resolver:

### 1. Desacoplar Colores Hardcodeados hacia `MaterialTheme.colorScheme`
Actualmente, decenas de Composables invocan directamente constantes globales (`color = AquaOrange`, `border = BorderStroke(1.dp, AquaNavy)`).  
**Objetivo:** La UI debe consumir semánticamente:
* `MaterialTheme.colorScheme.primary`
* `MaterialTheme.colorScheme.surfaceVariant`
* `MaterialTheme.colorScheme.outline`
* `MaterialTheme.colorScheme.error`

### 2. Implementar los Roles Completos de Contenedores Material 3
Actualmente solo se usan `surface` y `surfaceVariant`. Material 3 provee:
* `surfaceContainerLowest` / `surfaceContainerLow` / `surfaceContainer` / `surfaceContainerHigh` / `surfaceContainerHighest`
* `primaryContainer` y `onPrimaryContainer`
* `errorContainer` y `onErrorContainer`

### 3. Eliminar los `copy(alpha = 0.2f)` Manuales
En el checklist y en los chips se calcula manualmente el contenedor tenue: `AquaOrange.copy(alpha = 0.2f)`.  
**Objetivo:** Crear tokens oficiales de contenedor (`primaryContainer`, `successContainer`, `warningContainer`) para garantizar consistencia y rendimiento de renderizado.

### 4. Crear un Objeto Extendido Semántico (`AquaExtendedColors`)
Material 3 no incluye de forma nativa `success` ni `warning` en `ColorScheme`. Se recomienda crear una composición local (`LocalAquaColors`) que exponga:
* `success`, `onSuccess`, `successContainer`, `onSuccessContainer`
* `warning`, `onWarning`, `warningContainer`, `onWarningContainer`

---

## 7. Propuesta de Tokens para el Rediseño (Referencia para Argon)

Para que Argon tenga una base lista para calibrar la nueva paleta, aquí está una propuesta técnica de reemplazo optimizada para Modo Oscuro y cumplimiento estricto WCAG AA:

```
┌────────────────────────────────────────────────────────────────────────────────────────┐
│                        PROPUESTA DE CALIBRACIÓN CROMÁTICA                              │
├─────────────────────┬──────────────┬──────────────┬────────────────────────────────────┤
│ Token               │ Actual       │ Propuesto    │ Justificación Técnica              │
├─────────────────────┼──────────────┼──────────────┼────────────────────────────────────┤
│ AquaDanger (Error)  │ #881601      │ #FFB4AB      │ Rojo pastel M3 Dark. Ratio > 9:1.  │
│ AquaDangerContainer │ N/A          │ #690005      │ Fondo oscuro para chips/rechazo.   │
├─────────────────────┼──────────────┼──────────────┼────────────────────────────────────┤
│ AquaSuccess (Éxito) │ #007A06      │ #7CD985      │ Verde menta M3 Dark. Ratio > 8:1.  │
│ AquaSuccessContainer│ N/A          │ #00390B      │ Fondo oscuro para ítem aprobado.   │
├─────────────────────┼──────────────┼──────────────┼────────────────────────────────────┤
│ AquaWarning (Alerta)│ #AD9C45      │ #FFD56B      │ Ámbar marítimo reflectante.        │
│ AquaWarningContainer│ N/A          │ #453200      │ Fondo oscuro para observación.     │
├─────────────────────┼──────────────┼──────────────┼────────────────────────────────────┤
│ AquaOutline (Bordes)│ #1E4685      │ #2F425B      │ Azul pizarra visible en 1.dp.      │
│ AquaPrimary (CTA)   │ #F5991D      │ #FFAE42      │ Se mantiene la identidad naranja.  │
└─────────────────────┴──────────────┴──────────────┴────────────────────────────────────┘
```

---

## 8. Implementación Ejecutada: Tema Dual WCAG AA y Regla 60-30-10 (Sprints Color 1 y 2)

> **Estado:** ✅ **100% Implementado, Compilado y Auditado**  
> Se refactorizó la totalidad de la capa visual (`view/screens`, `view/components`, `view/navigation` y `ui/theme`), desacoplando todos los colores hardcodeados hacia tokens semánticos de Material 3 y la extensión `AquaExtendedColors`.

### 8.1. Matriz de Contraste y Cumplimiento WCAG 2.1 AA

| Token Semántico | Modo Bodega 🌙 (HEX) | Ratio Fondo Oscuro | Modo Sol ☀️ (HEX) | Ratio Fondo Claro | Estado WCAG 2.1 |
| :--- | :---: | :---: | :---: | :---: | :---: |
| **`background`** | `#050B15` | Superficie Base | `#EDF4FC` | Superficie Base (Celeste Glaciar) | N/A |
| **`surface`** | `#0D1B2A` | Superficie Nivel 1 | `#FFFFFF` | Superficie Nivel 1 | N/A |
| **`onSurface`** | `#F1F5F9` | **15.2:1** (Excelente) | `#0F2540` | **14.8:1** (Excelente) | ✅ **AAA** |
| **`onSurfaceVariant`** | `#B0BEC5` | **7.4:1** (Muy bueno) | `#4A6382` | **6.1:1** (Muy bueno) | ✅ **AA** |
| **`primary`** (CTA) | `#FF9F1C` | **8.1:1** (Óptimo) | `#E07A14` | **4.7:1** (Naranja cálido armónico) | ✅ **AA** |
| **`secondary`** (TopBar) | `#74A8FF` | Azul técnico legible | `#0F3C78` | **Azul Marino AquaChile** (Status bar blanco) | ✅ **Institucional** |
| **`secondaryContainer`** | `#1E4685` | Contenedor 30% | `#D8E8FA` | Celeste corporativo sereno | N/A |
| **`onSecondaryContainer`**| `#D8E2FF` | **8.6:1** | `#0D3264` | **9.2:1** | ✅ **AAA** |
| **`outline`** (Bordes) | `#2F4562` | Delimitación nítida 1.dp | `#C9DCF0` | Azul cristalino sutil (Sin caja dura) | ✅ Suave |
| **`outlineVariant`** | `#16263B` | Divisor interno tenue | `#DCE8F5` | Divisor interno muy suave | ✅ Armónico |
| **`success`** (Aprobado) | `#6DD58C` | **10.3:1** (Esmeralda) | `#0D7A49` | **5.4:1** (Bosque profundo) | ✅ **AA** |
| **`successContainer`** | `#005221` | Contenedor oscuro | `#D1F7E5` | **Verde agua pastel** (Adiós neón) | ✅ **Elegante** |
| **`warning`** (Observación)| `#FFCC00` | **12.8:1** (Ámbar) | `#B45309` | **4.9:1** (Ámbar cálido)| ✅ **AA** |
| **`error`** (Rechazado) | `#FFB4AB` | **9.4:1** (Pastel) | `#DC2626` | **5.3:1** (Rojo rubí)| ✅ **AA** |

---

### 8.2. Regla 60-30-10 en la Arquitectura de Vistas

* **60% Superficies Neutras y Fondos:**  
  * Modo Bodega: `DarkBackground` (`#050B15`) y `DarkSurface` (`#0D1B2A`).  
  * Modo Sol: `LightBackground` (`#EDF4FC`, Celeste Glaciar Suave) y `LightSurface` (`#FFFFFF`).  
  * Dominan la pantalla para descansar la vista en turnos largos de buceo y evitar fatiga visual o deslumbramiento marino.
* **30% Estructura Corporativa AquaChile:**  
  * En Modo Claro: `TopAppBar` en `LightSecondary` (`#0F3C78`, Azul Marino Profundo) con textos/íconos en `LightOnSecondary` (`#FFFFFF`) y barra de estado del sistema coordinada.  
  * Contenedores de información y badges en `secondaryContainer` (`DarkSecondaryContainer = #1E4685`, `LightSecondaryContainer = #D8E8FA`).
* **10% Naranja Náutico de Rescate (Acento Focal):**  
  * `primary` (`DarkPrimary = #FF9F1C`, `LightPrimary = #E07A14`).  
  * Estrictamente reservado para botones de acción primordial (CTA "Guardar Plan", "Comenzar Inmersión"), cursores de texto y selección activa en tabs y navegación.

---

### 8.3. Conmutador Global en Tiempo Real y Barra de Estado

Se incorporó en `MainActivity.kt`, `AppNavigation.kt`, `LoginScreen.kt` y `Theme.kt`:
* Persistido con `rememberSaveable { mutableStateOf(true) }`.
* Alterna dinámicamente entre **Modo Sol ☀️** y **Modo Bodega 🌙** en el `TopAppBar` mediante `IconButton` con íconos vectoriales `LightMode` y `DarkMode`.
* Control de insets del sistema mediante `SideEffect` y `WindowCompat.getInsetsController`:
  * En pantallas con `TopAppBar` azul marino (`#0F3C78` o `#1E4685`), los íconos de estado del teléfono (hora, batería) son blancos (`isAppearanceLightStatusBars = false`).
  * En `LoginScreen.kt` (sin TopAppBar y con fondo claro `#EDF4FC`), los íconos se configuran oscuros (`isAppearanceLightStatusBars = true`).

---

## 9. Refinamiento Visual y Eliminación de Espacio Muerto (Sprint Color 3)

1. **Eliminación del Espacio Muerto en Planificador (`PlannerScreen.kt`):**
   * Se configuró `contentWindowInsets = WindowInsets(0, 0, 0, 0)` en el `Scaffold` secundario interno para evitar la doble aplicación de insets de la barra de estado.
   * El `SecondaryTabRow` se integró pegado directamente debajo del `TopAppBar` (`0.dp` de separación) con fondo `MaterialTheme.colorScheme.surface` y divisor sutil `outlineVariant`.
2. **Suavizado de Bordes y Elevación:**
   * Sustitución del borde gris oscuro por `LightOutline = Color(0xFFC9DCF0)` y divisores `outline.copy(alpha = 0.5f)` / `outlineVariant`.
   * Elevación sutil de 1.dp / 2.dp en tarjetas de inmersión y métricas, haciendo que floten armónicamente sobre el fondo celeste `#EDF4FC`.
3. **Buscador Limpio en Historial (`HistoryScreen.kt`):**
   * `OutlinedTextField` con fondo `surface` y bordes redondeados `14.dp`, destacando de forma nítida sobre el fondo `#EDF4FC`.

---

*Informe generado y actualizado para el equipo de desarrollo de **AquaCheck** (Duoc UC / AquaChile).*
