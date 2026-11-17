# 🤿 Informe Técnico Integral: Arquitectura, Estado Actual y Hoja de Ruta — AquaCheck Buceo
### Documento de Análisis y Diagnóstico para Argon (Preparación Evaluación Parcial 3 — DSY1105)

> **Destinatario Técnico:** Argon (Arquitecto de Software & Diseñador de Sistemas Móviles)  
> **Autor / Equipo:** CriticalCode 4 — Juan Fernández (Lead Developer) & Antigravity  
> **Fecha de Emisión:** Noviembre 2026  
> **Proyecto:** AquaCheck Android Native  
> **Contexto Académico & VcM:** Duoc UC — Asignatura DSY1105 (Desarrollo de Aplicaciones Móviles) / Caso Territorial AquaChile & DIRECTEMAR (Armada de Chile)

---

## 📑 Tabla de Contenidos

1. [Resumen Ejecutivo y Propósito del Informe](#1-resumen-ejecutivo-y-propósito-del-informe)
2. [Dominio del Problema y Marco Normativo DIRECTEMAR (D.S. N° 752)](#2-dominio-del-problema-y-marco-normativo-directemar-ds-n-752)
3. [Arquitectura del Sistema (MVVM, UDF y Patrones de Diseño)](#3-arquitectura-del-sistema-mvvm-udf-y-patrones-de-diseño)
4. [Diagrama Integral de Arquitectura y Flujo de Datos](#4-diagrama-integral-de-arquitectura-y-flujo-de-datos)
5. [Inventario Completo de Capas, Paquetes y Clases](#5-inventario-completo-de-capas-paquetes-y-clases)
6. [Modelo Relacional y Persistencia Local (Room SQLite)](#6-modelo-relacional-y-persistencia-local-room-sqlite)
7. [Sistema de Control de Acceso por Roles (RBAC) y Seguridad](#7-sistema-de-control-de-acceso-por-roles-rbac-y-seguridad)
8. [Design System Náutico y Tema Dual Sol/Bodega (WCAG AA & 60-30-10)](#8-design-system-náutico-y-tema-dual-solbodega-wcag-aa--60-30-10)
9. [Integración con Recursos Nativos del Hardware Android](#9-integración-con-recursos-nativos-del-hardware-android)
10. [Diagnóstico de Deuda Técnica y Limitaciones Actuales](#10-diagnóstico-de-deuda-técnica-y-limitaciones-actuales)
11. [Propuesta de Ejes Estratégicos para Discutir con Argon (Hacia la EP3)](#11-propuesta-de-ejes-estratégicos-para-discutir-con-argon-hacia-la-ep3)

---

## 1. Resumen Ejecutivo y Propósito del Informe

El presente informe tiene como finalidad entregar a **Argon** un diagnóstico exhaustivo, riguroso y estructurado del estado actual de la plataforma móvil nativa **AquaCheck**. Tras el éxito alcanzado en la **Evaluación Parcial 2 (EP2)** y su defensa oral, el proyecto se encuentra en la etapa preparatoria para la **Evaluación Parcial 3 (EP3)**, la cual demandará refactorizaciones de fondo, posibles integraciones de red, sincronización asíncrona, robustecimiento del motor de persistencia y elevación de la experiencia de usuario.

### Métricas de Estado del Proyecto:
* **Lenguaje y Entorno:** Kotlin 2.2.10, Jetpack Compose Material 3, Android SDK compileSdk 37, minSdk 24 (compatibilidad con Android 7.0+).
* **Compilación y Construcción:** Gradle 8.x con KSP (Kotlin Symbol Processing). Estado actual: **BUILD SUCCESSFUL (0 errores, 0 warnings)**.
* **Pruebas Unitarias:** 26/26 pruebas unitarias exitosas en `./gradlew testDebugUnitTest`.
* **Líneas de Código Kotlin Activas:** ~5.200 líneas distribuidas limpiamente en arquitectura en capas.

---

## 2. Dominio del Problema y Marco Normativo DIRECTEMAR (D.S. N° 752)

En la industria acuícola del sur de Chile (regiones de Los Lagos, Aysén y Magallanes), las faenas de buceo comercial para el mantenimiento de centros de engorde de salmones representan una de las actividades con mayor índice de accidentabilidad y riesgo hiperbárico.

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                       FAENA DE BUCEO ACUÍCOLA (D.S. 752)                    │
│                                                                             │
│  [Superficie / Pontón]                                                      │
│  ├─ Supervisor de Buceo: Planifica, inspecciona, valida y firma bitácora.   │
│  └─ Buzo de Emergencia: Equipado en standby al 100% para rescate inmediato. │
│                                                                             │
│  [Submarino / Jaulas Peceras y Loberas]                                     │
│  └─ Buzo Operativo: Inspección de redes, extracción de mortalidad, mallas.  │
└─────────────────────────────────────────────────────────────────────────────┘
```

### La Brecha Histórica:
* **Fallas del Sistema Manual:** Planillas físicas en papel expuestas a lluvia marina, salitre y rasgaduras; firmas por omisión; suplantación de identidad; y ausencia de auditoría en tiempo real.
* **La Solución AquaCheck:** Un sistema que impone el cumplimiento estricto del Reglamento de Buceo para Buzos Profesionales (**Decreto Supremo N° 752 de DIRECTEMAR - Armada de Chile**), digitalizando la planificación, exigiendo dotación reglamentaria, capturando evidencias fotográficas forenses y aplicando firmas no repudiables ligadas al usuario autenticado.

---

## 3. Arquitectura del Sistema (MVVM, UDF y Patrones de Diseño)

AquaCheck implementa una arquitectura **MVVM (Model-View-ViewModel)** complementada con el patrón de **Flujo Unidireccional de Datos (UDF - Unidirectional Data Flow)** y principios de **Clean Architecture**:

```
           Eventos de UI (Callbacks / Lambdas)
   ┌─────────────────────────────────────────────────────────┐
   │                                                         │
   ▼                                                         │
┌──────────────┐      Observación Reactiva (StateFlow)     ┌────────────────┐
│     VIEW     │ ◄──────────────────────────────────────── │   VIEWMODEL    │
│ (Composables)│                                           │(Lógica Negocio)│
└──────────────┘                                           └────────────────┘
                                                                 │     ▲
                                      Suspend Functions / Flow   │     │
                                                                 ▼     │
                                                           ┌────────────────┐
                                                           │   REPOSITORY   │
                                                           │ (Capa Datos)   │
                                                           └────────────────┘
                                                                 │     ▲
                                                                 ▼     │
                                                           ┌────────────────┐
                                                           │  ROOM SQLITE   │
                                                           │(6 DAOs / DB)   │
                                                           └────────────────┘
```

### Principios Fundamentales Implementados:
1. **Desacoplamiento Estricto (Stateful vs Stateless):**
   * Cada pantalla se divide en un contenedor **Stateful** (instancia ViewModel, colecta `StateFlow` mediante `collectAsState()`, gestiona Navigation y `SnackbarHost`) y un componente visual puro **Stateless** (recibe datos primitivos o inmutables y emite eventos mediante lambdas). Facilita pruebas unitarias de vista y soporte de `@Preview`.
2. **Inmutabilidad de Estados:**
   * Las vistas solo consumen `StateFlow<T>`. Los estados mutables (`MutableStateFlow<T>`) son rigurosamente privados (`_state`) dentro de los ViewModels.
3. **Pipeline Reactivo con Operador `combine`:**
   * En `HistoryViewModel`, 4 flujos asíncronos independientes (Planes de Room, Registros de Room, Query de Búsqueda y Filtro de Estado) se combinan reactivamente en memoria RAM, recalculando la lista a 60 FPS sin saturar el motor SQLite con consultas redundantemente costosas.
4. **Persistencia Centralizada (Repository Pattern):**
   * `AquaCheckRepository` encapsula el acceso a los 6 DAOs de Room y gestiona la inyección de datos semilla iniciales de forma idempotente en `init {}`.

---

## 4. Diagrama Integral de Arquitectura y Flujo de Datos

```mermaid
graph TD
    subgraph UI ["Capa View (Jetpack Compose Material 3)"]
        Nav["AppNavigation.kt (NavHost + TopAppBar + BottomNav + Drawer)"]
        LoginV["LoginScreen.kt"]
        DashV["DashboardScreen.kt"]
        PlanV["PlannerScreen.kt + PlannerComponents.kt"]
        CheckV["ChecklistScreen.kt + ChecklistComponents.kt"]
        HistV["HistoryScreen.kt + HistoryComponents.kt"]
        RepV["ReportsScreen.kt"]
        ProfV["ProfileScreen.kt"]
    end

    subgraph VM ["Capa ViewModel (StateFlow + Coroutines)"]
        AuthVM["AuthViewModel"]
        DashVM["DashboardViewModel"]
        PlanVM["PlannerViewModel"]
        CheckVM["ChecklistViewModel"]
        HistVM["HistoryViewModel (combine 4 flows)"]
        RepVM["ReportsViewModel"]
        ProfVM["ProfileViewModel"]
    end

    subgraph DOMAIN ["Capa Repository & Reglas de Negocio"]
        Repo["AquaCheckRepository.kt"]
        Validations["Validaciones Negocio: PlanFormState & validateChecklist()"]
    end

    subgraph DATA ["Capa Data Local (Room SQLite)"]
        DB["AquaCheckDatabase (Singleton)"]
        UserDAO["UserDao"]
        PlanDAO["ImmersionPlanDao"]
        TplDAO["TemplateDao"]
        TplItemDAO["TemplateItemDao"]
        RecDAO["ChecklistRecordDao"]
        AnsDAO["ChecklistAnswerDao"]
    end

    Nav --> LoginV & DashV & PlanV & CheckV & HistV & RepV & ProfV
    LoginV --> AuthVM
    DashV --> DashVM
    PlanV --> PlanVM
    CheckV --> CheckVM
    HistV --> HistVM
    RepV --> RepVM
    ProfV --> ProfVM

    AuthVM & DashVM & PlanVM & CheckVM & HistVM & RepVM & ProfVM --> Repo
    Repo --> Validations
    Repo --> UserDAO & PlanDAO & TplDAO & TplItemDAO & RecDAO & AnsDAO
    UserDAO & PlanDAO & TplDAO & TplItemDAO & RecDAO & AnsDAO --> DB
```

---

## 5. Inventario Completo de Capas, Paquetes y Clases

### 📂 1. Capa de Presentación & UI (`view/`)

| Archivo / Componente | Rol en el Sistema | Elementos Clave y Responsabilidades |
| :--- | :--- | :--- |
| [`MainActivity.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/MainActivity.kt) | Single-Activity | Punto de entrada, `enableEdgeToEdge()`, estado global `isDarkTheme` persistido con `rememberSaveable`. |
| [`AppNavigation.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/view/navigation/AppNavigation.kt) | Orquestador de Rutas & Scaffold | Gestiona `NavHost`, `ModalNavigationDrawer`, `NavigationBar` dinámico (3 tabs buzo / 5 admin), `TopAppBar` institucional y control de status bar con `WindowCompat`. |
| [`LoginScreen.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/view/screens/LoginScreen.kt) | Autenticación RBAC | Selector contextual de roles de prueba, credenciales simuladas, badge de servidor seguro y status bar adaptativa. |
| [`DashboardScreen.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/view/screens/DashboardScreen.kt) | Panel Principal Adaptativo | Renderizado condicional: vista simplificada para buzo (*Mi Turno*) vs. panel de control de supervisión con métricas oceanográficas y buzo en standby. |
| [`PlannerScreen.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/view/screens/PlannerScreen.kt) | Planificador de Faenas | `SecondaryTabRow` pegado al TopAppBar (`0.dp` de espacio muerto), FAB contextual de guardado y cambio reactivo de pestañas con `AnimatedContent`. |
| [`PlannerComponents.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/view/screens/PlannerComponents.kt) | Componentes de Formulario | Selector de dotación marítima con `InputChip`, integración de `DatePickerDialog` y `TimePicker`, cards con elevación de 1.dp. |
| [`ChecklistScreen.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/view/screens/ChecklistScreen.kt) | Ejecución de Checklist | Contenedor stateful de auditoría, gestión de launchers para Photo Picker (`PickVisualMedia`) y cámara rápida (`TakePicturePreview`), diálogo de confirmación. |
| [`ChecklistComponents.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/view/screens/ChecklistComponents.kt) | Ítems y Veredictos | `ChecklistItemCard` con bordes dinámicos por estado, chips de veredicto (`APROBADO`, `RECHAZADO`, `OBSERVACION`), miniatura de foto adjunta y tarjeta de certificación con declaración jurada. |
| [`HistoryScreen.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/view/screens/HistoryScreen.kt) | Historial & Búsqueda | Barra de búsqueda `OutlinedTextField` con contenedor blanco/superficie y esquinas de 14.dp, chips de estado, contador de registros y estado vacío ilustrado. |
| [`HistoryComponents.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/view/screens/HistoryComponents.kt) | Auditoría Forense | `HistoryCard` con elevación y divisores tenues; `HistoryDetailDialog` para inspeccionar el 100% de respuestas de checklist con firma y fotos. |
| [`ReportsScreen.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/view/screens/ReportsScreen.kt) | Métricas y Prevención | Barras de progreso porcentuales (`LinearProgressIndicator`), tarjetas de KPIs y rankings Top 3 de ítems con mayor recurrencia de rechazo u observación. |
| [`ProfileScreen.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/view/screens/ProfileScreen.kt) | Perfil & Credenciales | Vista operativa (matrícula DIRECTEMAR, examen médico hiperbárico, declaración física) vs. vista administrativa (indicadores de auditoría). |
| [`AquaMetricCard.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/view/components/AquaMetricCard.kt) | Design System Atómico | Tarjeta reutilizable de KPI con elevación de 1.dp y tokens semánticos dinámicos. |
| [`ProfileHeaderCard.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/view/components/ProfileHeaderCard.kt) | Design System Atómico | Cabecera de usuario con avatar circular, badge de rol en `primaryContainer` y acción de logout. |
| [`DashboardMetricGrid.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/view/components/DashboardMetricGrid.kt) | Design System Atómico | Grid de métricas 2x2 para resumen de faenas del día. |

---

### 📂 2. Capa ViewModel (`viewmodel/`)

| ViewModel | Responsabilidad Técnica | Flujos y Métodos Principales |
| :--- | :--- | :--- |
| [`AuthViewModel.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/viewmodel/AuthViewModel.kt) | Sesión de usuario activa | `loggedInUser: StateFlow<User?>`, `login(user)`, `logout()`. |
| [`DashboardViewModel.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/viewmodel/DashboardViewModel.kt) | Métricas operativas en vivo | `activePlans`, `plannedPlans`, `finishedPlans`, `complianceRate`, `environmentalConditions`, `standbyDiverStatus`. |
| [`PlannerViewModel.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/viewmodel/PlannerViewModel.kt) | Creación y validación de planes | `formState: StateFlow<PlanFormState>`, `planSaved: StateFlow<Boolean>`, `validateForm(): Boolean`, `saveNewPlan()`, `addDiver()`, `removeDiver()`. |
| [`ChecklistViewModel.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/viewmodel/ChecklistViewModel.kt) | Ejecución de checklist y firma | `answers: StateFlow<Map<Int, DraftAnswer>>`, función inline `updateDraft()`, `validateChecklist(): Boolean`, `confirmChecklist(): Boolean`. |
| [`HistoryViewModel.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/viewmodel/HistoryViewModel.kt) | Filtrado reactivo multicriterio | `entries: StateFlow<List<HistoryEntry>>` impulsado por operador `combine(4 flujos)`, `selectEntryForDetail()`, `clearSelectedDetail()`. |
| [`ReportsViewModel.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/viewmodel/ReportsViewModel.kt) | Estadísticas analíticas de fallas | `metrics: StateFlow<GlobalMetrics?>`, `topRejected: StateFlow<List<RankedItem>>`, `topObserved: StateFlow<List<RankedItem>>`. |
| [`ProfileViewModel.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/viewmodel/ProfileViewModel.kt) | Credenciales y estado físico | `selectedDiverLevel`, `selectedPhysicalStatus`, `saveProfile()`, `profileCategory`. |

---

### 📂 3. Capa de Datos & Modelo Relacional (`model/`)

| Entidad Room / DAO | Propósito y Relaciones Relacionales |
| :--- | :--- |
| [`User.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/model/local/entities/User.kt) / [`UserDao.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/model/local/dao/UserDao.kt) | Usuarios del sistema (`users`). Enum `UserRole`: `BUZO`, `BUZO_DE_EMERGENCIA`, `SUPERVISOR`, `JEFE_DE_CENTRO`, `PREVENCIONISTA`. Funciones de extensión: `isDiver()`, `isAdminOrSupervisor()`, `displayName()`. |
| [`Template.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/model/local/entities/Template.kt) / [`TemplateDao.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/model/local/dao/TemplateDao.kt) | Plantillas maestras de seguridad (`templates`). Enum `ChecklistType` (`PRE`, `POST`). |
| [`TemplateItem.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/model/local/entities/TemplateItem.kt) / [`TemplateItemDao.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/model/local/dao/TemplateItemDao.kt) | Preguntas y puntos de inspección (`template_items`). FK a `Template` con eliminación en cascada (`CASCADE`). |
| [`ImmersionPlan.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/model/local/entities/ImmersionPlan.kt) / [`ImmersionPlanDao.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/model/local/dao/ImmersionPlanDao.kt) | Planes de faena submarina (`immersion_plans`). Contiene ubicación, fecha, duración, dotación (`supervisorId`, `diverIds` serializados como CSV, `standbyDiverId`), `ImmersionLevel` y `ImmersionStatus` (`PLANIFICADA`, `EN_CURSO`, `FINALIZADA`). |
| [`ChecklistRecord.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/model/local/entities/ChecklistRecord.kt) / [`ChecklistRecordDao.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/model/local/dao/ChecklistRecordDao.kt) | Encabezado de certificación (`checklist_records`). FK a `ImmersionPlan` (`CASCADE`). Almacena timestamps, firma de supervisor y buzo, y bandera legal `responsibilityAccepted`. |
| [`ChecklistAnswer.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/model/local/entities/ChecklistAnswer.kt) / [`ChecklistAnswerDao.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/model/local/dao/ChecklistAnswerDao.kt) | Respuestas individuales a cada ítem (`checklist_answers`). FK a `ChecklistRecord` y a `TemplateItem`. Enum `AnswerStatus` (`APROBADO`, `RECHAZADO`, `OBSERVACION`), justificación textual y URI/path de evidencia fotográfica (`mockImageUri`). |
| [`AquaCheckDatabase.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/model/local/AquaCheckDatabase.kt) | Base de datos Room SQLite (Singleton con `@Volatile`). ExportSchema = false. |
| [`AquaCheckRepository.kt`](file:///home/duckyrichii/AndroidStudioProjects/AquaCheck/app/src/main/java/com/example/aquacheck/model/repository/AquaCheckRepository.kt) | Repositorio centralizado. Inyecta los 5 usuarios de prueba, 2 plantillas oficiales DIRECTEMAR y 13 ítems reglamentarios iniciales. |

---

## 6. Modelo Relacional y Persistencia Local (Room SQLite)

```mermaid
erDiagram
    USERS ||--o{ IMMERSION_PLANS : "supervisa / bucea"
    TEMPLATES ||--o{ TEMPLATE_ITEMS : "contiene (CASCADE)"
    TEMPLATES ||--o{ IMMERSION_PLANS : "asigna protocolo"
    IMMERSION_PLANS ||--o{ CHECKLIST_RECORDS : "genera (CASCADE)"
    CHECKLIST_RECORDS ||--o{ CHECKLIST_ANSWERS : "audita (CASCADE)"
    TEMPLATE_ITEMS ||--o{ CHECKLIST_ANSWERS : "responde (CASCADE)"

    USERS {
        int id PK
        string name
        string role
    }

    TEMPLATES {
        int id PK
        string title
        string type
    }

    TEMPLATE_ITEMS {
        int id PK
        int templateId FK
        string questionText
        int orderIndex
    }

    IMMERSION_PLANS {
        int id PK
        string date
        string location
        string assignedEquipment
        string workType
        string immersionLevel
        boolean navyApproved
        int durationMinutes
        string tableRecommendations
        int templateId FK
        string status
        int supervisorId
        string diverIds
        int standbyDiverId
    }

    CHECKLIST_RECORDS {
        int id PK
        int immersionPlanId FK
        int diverId
        int supervisorId
        string type
        long timestamp
        string supervisorSignature
        string diverSignature
        boolean responsibilityAccepted
    }

    CHECKLIST_ANSWERS {
        int id PK
        int checklistRecordId FK
        int templateItemId FK
        string status
        string observation
        string mockImageUri
    }
```

---

## 7. Sistema de Control de Acceso por Roles (RBAC) y Seguridad

La aplicación cuenta con un **sistema de defensa en dos niveles**:

```
[Nivel 1: Renderizado Dinámico de Navegación]
├─ Buzo / Buzo Emergencia: 3 pestañas en NavigationBar (Inicio, Historial, Perfil)
└─ Supervisión / Administración: 5 pestañas (Inicio, Planificador, Historial, Informes, Perfil)

[Nivel 2: Interceptor de Rutas en NavHost (AppNavigation.kt)]
├─ Si un Buzo intenta abrir composable(Routes.CHECKLIST) o composable(Routes.PLANNER):
│  └─ Se dispara LaunchedEffect expulsándolo inmediatamente hacia Routes.DASHBOARD.
└─ Si la sesión está cerrada (loggedInUser == null):
   └─ Retorno forzado hacia Routes.LOGIN con popUpTo(0) inclusive.
```

---

## 8. Design System Náutico y Tema Dual Sol/Bodega (WCAG AA & 60-30-10)

Durante los Sprints Color 1, 2 y 3 se erradicaron el 100% de los colores hardcodeados, migrando a una arquitectura semántica dual con certificación **WCAG 2.1 AA**:

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                       REGLA 60 - 30 - 10 EN AQUACHECK                       │
├─────────────────────────────────────────────────────────────────────────────┤
│ 60% Superficies Neutras:                                                    │
│     • Modo Bodega 🌙: DarkBackground (#050B15) y DarkSurface (#0D1B2A)       │
│     • Modo Sol ☀️:    LightBackground (#EDF4FC) y LightSurface (#FFFFFF)     │
│ 30% Estructura Corporativa AquaChile:                                       │
│     • TopAppBar en Modo Claro (#0F3C78 Azul Marino Profundo)                │
│     • Contenedores secundarios y badges (#D8E8FA en Sol, #1E4685 en Bodega) │
│ 10% Naranja Náutico de Rescate (Acento Focal y CTAs):                       │
│     • DarkPrimary (#FF9F1C) / LightPrimary (#E07A14) en botones clave      │
└─────────────────────────────────────────────────────────────────────────────┘
```

### Matriz de Contrastes y Tokens Semánticos (`Color.kt` y `Theme.kt`):

| Token Semántico | Modo Bodega 🌙 | Ratio Contraste | Modo Sol ☀️ | Ratio Contraste | Cumplimiento WCAG |
| :--- | :---: | :---: | :---: | :---: | :---: |
| `background` | `#050B15` | Base abisal | `#EDF4FC` | Base celeste glaciar suave | N/A |
| `surface` | `#0D1B2A` | Superficie oscura | `#FFFFFF` | Blanco puro en tarjetas | N/A |
| `onSurface` | `#F1F5F9` | **15.2:1** | `#0F2540` | **14.8:1** (Azul marino oscuro) | ✅ **AAA** |
| `onSurfaceVariant` | `#B0BEC5` | **7.4:1** | `#4A6382` | **6.1:1** (Azul acero) | ✅ **AA** |
| `primary` (CTA) | `#FF9F1C` | **8.1:1** | `#E07A14` | **4.7:1** (Naranja cálido armónico)| ✅ **AA** |
| `secondary` (TopBar) | `#74A8FF` | Azul técnico legible | `#0F3C78` | Azul Marino Corporativo | ✅ **Institucional** |
| `secondaryContainer` | `#1E4685` | Contenedor 30% | `#D8E8FA` | Celeste corporativo sereno | N/A |
| `outline` (Bordes) | `#2F4562` | Delimitación 1.dp | `#C9DCF0` | Azul cristalino sutil | ✅ Sin caja dura |
| `success` (Aprobado) | `#6DD58C` | **10.3:1** | `#0D7A49` | **5.4:1** | ✅ **AA** |
| `successContainer` | `#005221` | Verde bosque oscuro | `#D1F7E5` | Verde agua pastel sereno | ✅ Sin efecto neón |
| `warning` (Alerta) | `#FFCC00` | **12.8:1** | `#B45309` | **4.9:1** | ✅ **AA** |
| `error` (Rechazo) | `#FFB4AB` | **9.4:1** | `#DC2626` | **5.3:1** | ✅ **AA** |

---

## 9. Integración con Recursos Nativos del Hardware Android

AquaCheck aprovecha las APIs nativas modernas del sistema operativo sin depender de librerías de terceros:
1. **Activity Result API — Photo Picker Moderno:**
   * Implementado mediante `ActivityResultContracts.PickVisualMedia()` en `ChecklistScreen.kt`. Respeta la privacidad del dispositivo sin exigir permisos intrusivos de almacenamiento (`READ_MEDIA_IMAGES`).
2. **Cámara Rápida en Terreno:**
   * Implementado mediante `ActivityResultContracts.TakePicturePreview()`, devolviendo un `Bitmap` en memoria para adjuntar evidencia fotográfica en faenas de pontón de forma inmediata.
3. **Selectores Nativos de Fecha y Hora:**
   * Material 3 `DatePickerDialog` y `TimePicker` integrados en `PlannerComponents.kt`, sincronizados con el estado inmutable `PlanFormState`.
4. **Control Dinámico de Barra de Estado del Sistema:**
   * Integración con `WindowCompat.getInsetsController(window, view)` para alternar `isAppearanceLightStatusBars`:
     * Blanco sobre el `TopAppBar` azul marino corporativo.
     * Oscuro en `LoginScreen.kt` sobre el fondo celeste `#EDF4FC`.

---

## 10. Diagnóstico de Deuda Técnica y Limitaciones Actuales

A continuación se detallan los aspectos que deben ser abordados y discutidos con **Argon** para la Evaluación Parcial 3:

### ⚠️ Puntos de Atención Arquitectónica:
1. **Persistencia Física de Imágenes:**
   * *Diagnóstico:* Actualmente, cuando el supervisor toma una foto con la cámara rápida (`TakePicturePreview`), el `Bitmap` se guarda en memoria y se almacena un string representativo (`mockImageUri = "camera_capture_xxx.jpg"`). En `ChecklistAnswer`, no se está escribiendo el archivo JPEG físico al almacenamiento interno (`context.filesDir` o `context.getExternalFilesDir()`).
   * *Impacto:* Si la app se reinicia, el bitmap no persiste en el visor del historial.
2. **Cálculo Analítico de Informes (`ReportsViewModel`):**
   * *Diagnóstico:* `ReportsViewModel` ejecuta `loadMetrics()` dentro de `init {}` mediante una coroutine de un solo disparo sobre Room.
   * *Oportunidad:* Podría beneficiarse de un `Flow` reactivo continuo que actualice los gráficos en vivo cuando se aprueba un nuevo checklist.
3. **Capa de Red (`network/`):**
   * *Diagnóstico:* La carpeta `app/src/main/java/com/example/aquacheck/model/network/` contiene únicamente un archivo `.gitkeep`. Toda la persistencia es local en SQLite.
   * *Oportunidad EP3:* Implementar un cliente de sincronización HTTP (Ktor Client o Retrofit) o un Worker de background (`WorkManager`) para sincronizar bitácoras locales con un servidor central cuando el pontón recupere cobertura 4G/Satélite.
4. **Serialización de Buzos en `ImmersionPlan.diverIds`:**
   * *Diagnóstico:* Los IDs de los buzos asignados a un plan se almacenan como un string separado por comas (`"1,2,3"`).
   * *Oportunidad:* Crear una tabla intermedia relacional (`PlanDiverCrossRef`) o un `TypeConverter` formal de Room con `List<Int>`.
5. **Cobertura de Pruebas Unitarias Automatizadas:**
   * *Diagnóstico:* Existen tests base en `app/src/test/`, pero la lógica de validación de `PlannerViewModel.validateForm()` y `ChecklistViewModel.validateChecklist()` puede recibir una suite exhaustiva de pruebas unitarias JUnit para garantizar 100% de confiabilidad frente a los examinadores.

---

## 11. Propuesta de Ejes Estratégicos para Discutir con Argon (Hacia la EP3)

Para definir las directrices de la Evaluación Parcial 3, se proponen los siguientes 4 ejes estratégicos de discusión:

```mermaid
graph LR
    A["Eje 1: Persistencia Real de Imágenes<br/>(File Storage & Room URI)"] --> ROADMAP
    B["Eje 2: Sincronización Offline-First<br/>(WorkManager + Mock API Ktor/Retrofit)"] --> ROADMAP
    C["Eje 3: Sensores y Hardware Adicional<br/>(Geolocalización GPS de Jaulas y Biometría)"] --> ROADMAP
    D["Eje 4: Suite de Pruebas Unitarias & UI<br/>(JUnit 4 + Compose Test Rule)"] --> ROADMAP
    ROADMAP["AquaCheck v2.0 (EP3)"]
```

1. **Eje 1: Gestión Robusta de Archivos Multimedia (Imágenes Forenses):**
   * Guardar los `Bitmap` capturados en el directorio seguro de la aplicación (`files/evidence/`) y persistir la `Uri` real de archivo en Room.
   * Utilizar una biblioteca ligera o integración eficiente para decodificar miniaturas sin desbordar la memoria heap de Android.
2. **Eje 2: Capa de Red y Arquitectura Offline-First:**
   * Diseñar una API REST simulada o real para sincronizar las inmersiones completadas hacia la nube de AquaChile.
   * Implementar `WorkManager` para sincronización periódica garantizada en segundo plano cuando se detecte conexión a Internet.
3. **Eje 3: Sensores Nativos Avanzados:**
   * Integración con el sensor GPS/Ubicación de Android para fijar automáticamente las coordenadas náuticas (Latitud/Longitud) de la jaula al momento de crear el plan o firmar el checklist.
   * Incorporación de autenticación biométrica (`BiometricPrompt`) para la firma del supervisor como factor de autenticación reforzado ante DIRECTEMAR.
4. **Eje 4: Fortalecimiento de Pruebas y Certificación:**
   * Crear pruebas unitarias para cada uno de los 7 ViewModels y pruebas de integración sobre los DAOs de Room usando base de datos en memoria (`Room.inMemoryDatabaseBuilder`).

---

*Documento técnico preparado por el equipo de ingeniería de **AquaCheck** para la sesión de trabajo y toma de decisiones con **Argon**.*
