# 🤿 AquaCheck Buceo — Sistema Digital de Seguridad y Trazabilidad Submarina

[![Android](https://img.shields.io/badge/Platform-Android-3DDC84.svg?style=flat&logo=android)](https://www.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF.svg?style=flat&logo=kotlin)](https://kotlinlang.org/)
[![Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4.svg?style=flat&logo=jetpackcompose)](https://developer.android.com/jetpack/compose)
[![Room](https://img.shields.io/badge/Room%20SQLite-2.8.5-FFCA28.svg?style=flat&logo=sqlite)](https://developer.android.com/training/data-storage/room)
[![Coroutines](https://img.shields.io/badge/Coroutines-StateFlow%20%7C%20Flow-orange.svg?style=flat)](https://kotlinlang.org/docs/coroutines-overview.html)
[![Normativa](https://img.shields.io/badge/DIRECTEMAR-D.S.%20N°%20752-003366.svg?style=flat)](https://www.directemar.cl/)

> **AquaCheck Buceo** es una solución móvil nativa para Android concebida para la digitalización, control estricto de seguridad en terreno y auditoría forense de faenas de buceo comercial en la industria salmonera chilena (**AquaChile**), bajo la estricta reglamentación marítima de **DIRECTEMAR (Armada de Chile)**.

---

## 📑 Tabla de Contenidos

1. [Información General y Presentación del Proyecto](#1-información-general-y-presentación-del-proyecto)
2. [Problemática Territorial VcM y Solución Propuesta](#2-problemática-territorial-vcm-y-solución-propuesta)
3. [Equipo de Desarrollo y Contexto Académico](#3-equipo-de-desarrollo-y-contexto-académico)
4. [Funcionalidades Principales](#4-funcionalidades-principales)
5. [Arquitectura del Software y Patrones de Diseño](#5-arquitectura-del-software-y-patrones-de-diseño)
6. [Estructuración del Proyecto y Paquetes](#6-estructuración-del-proyecto-y-paquetes)
7. [Catálogo Detallado de Clases y Módulos Creados](#7-catálogo-detallado-de-clases-y-módulos-creados)
8. [Recursos Nativos del Dispositivo (Hardware y Sistema Operativo)](#8-recursos-nativos-del-dispositivo-hardware-y-sistema-operativo)
9. [Plataforma de Entrenamiento y Academia de Defensa](#9-plataforma-de-entrenamiento-y-academia-de-defensa)
10. [Instrucciones de Instalación, Compilación y Pruebas](#10-instrucciones-de-instalación-compilación-y-pruebas)
11. [Matriz de Cumplimiento de Rúbrica (Evaluación Parcial 2 y 3)](#11-matriz-de-cumplimiento-de-rúbrica-evaluación-parcial-2-y-3)

---

## 1. Información General y Presentación del Proyecto

El buceo acuícola en centros de engorde de salmónidos en el sur de Chile (regiones de Los Lagos, Aysén y Magallanes) constituye una faena de **alto riesgo operacional**. Los operarios realizan descensos periódicos para inspección y reparación de mallas loberas, extracción de mortalidad y recambio de redes, sometidos a temperaturas extremas, fuertes corrientes y descompresión hiperbárica.

**AquaCheck** reemplaza las planillas manuales de papel por un ecosistema digital robusto que asiste al buzo y al supervisor en superficie mediante:
- **Planificación previa auditada:** asignación explícita de dotación mínima legal (Supervisor acreditado, Buzo principal y Buzo de emergencia en *standby*).
- **Checklist digital Pre e Inmersión:** verificación punto a punto de equipos de respiración, suministro de aire, comunicaciones, botiquín hiperbárico y condiciones oceanográficas.
- **Firma digital automática con Declaración Jurada:** certificación electrónica no repudiable vinculada al usuario autenticado, acompañada por juramento de fe bajo normativa D.S. N° 752.
- **Evidencia fotográfica en terreno:** respaldo visual inmediato de anomalías submarinas mediante integración directa de cámara y galería nativa.

---

## 2. Problemática Territorial VcM y Solución Propuesta

| Situación Tradicional (Papel) | Solución Digital con AquaCheck |
| :--- | :--- |
| **Deterioro Físico:** Planillas expuestas a lluvia, agua salada y salpicaduras en pontones y embarcaciones. | **Almacenamiento Local Seguro:** Base de datos relacional SQLite (Room) resistente a reinicios y pérdida de conectividad. |
| **Omisiones de Seguridad:** Ítems marcados con firmas vacías, datos ilegibles o checklists incompletos. | **Validación Reactiva 100%:** Bloqueo algorítmico si faltan respuestas, firmas o la Declaración Jurada. |
| **Suplantación de Firmas:** Cualquier persona podía escribir el nombre de un supervisor ausente. | **Firma Digital Automática:** Extraída de la sesión autenticada (`User.name` + `UserRole.displayName()`). |
| **Falta de Trazabilidad Rápida:** Horas perdidas buscando archivadores físicos ante inspecciones navales. | **Búsqueda Reactiva Multicriterio:** Filtrado combinado en memoria RAM a 60 FPS con el operador `combine` de Coroutines. |

---

## 3. Equipo de Desarrollo y Contexto Académico

* **Institución:** Duoc UC — Escuela de Informática y Telecomunicaciones
* **Asignatura:** DSY1105 — Desarrollo de Aplicaciones Móviles
* **Sección:** 002D
* **Equipo:** CriticalCode 4
* **Líder de Proyecto & Desarrollador Principal:** Juan Fernández (Product Owner & Lead Developer)
* **Caso de Estudio VcM:** Faenas Acuícolas AquaChile — DIRECTEMAR (Armada de Chile)

---

## 4. Funcionalidades Principales

### 🔐 1. Control de Acceso Basado en Roles (RBAC)
Autenticación y comportamiento adaptativo según 5 perfiles definidos por la normativa marítima:
* **Buzo Profesional (`BUZO`):** Vista focalizada en *Mi Turno*, historial propio de descensos y credenciales hiperbáricas.
* **Buzo de Emergencia (`BUZO_DE_EMERGENCIA`):** Rol de asistencia rápida en superficie en *standby*.
* **Supervisor de Buceo (`SUPERVISOR`):** Planificación, ejecución/firma de checklists y autorización de inmersión.
* **Jefe de Centro (`JEFE_DE_CENTRO`):** Supervisión global de jaulas, dotaciones y bitácora del centro.
* **Prevencionista de Riesgos (`PREVENCIONISTA`):** Creación y fiscalización de plantillas de seguridad y reportes analíticos.

> **Blindaje en Dos Capas:** Además de adaptar dinámicamente el `NavigationBar` y el `ModalNavigationDrawer`, el motor de rutas `AppNavigation.kt` intercepta accesos indebidos en `NavHost` expulsando al usuario con `LaunchedEffect` a su panel autorizado.

### 📝 2. Planificador de Inmersiones con Dotación Dinámica
* Modelo de formulario inmutable encapsulado en `PlanFormState`.
* Selector de dotación marítima con chips dinámicos (`InputChip`) y botón para agregar múltiples buzos.
* Selectores de Fecha y Hora con componentes nativos Material 3.
* Validación reactiva de 8 reglas de negocio con `isError` y `supportingText` que se limpian al tipear.

### ✅ 3. Checklist Digital con Declaración Jurada DIRECTEMAR
* Gestión de respuestas en borrador mediante `answers: StateFlow<Map<Int, DraftAnswer>>`.
* Función de orden superior inline `updateDraft()` que optimiza mutaciones atómicas en memoria.
* Exigencia del 100% de cobertura y justificación obligatoria (mínimo 10 caracteres o fotografía adjunta) ante rechazos.
* Checkbox de fe de juramento legal de supervisión con persistencia en `ChecklistRecord.responsibilityAccepted`.

### 🔍 4. Historial Reactivo, Filtros Combinados y Detalle Forense
* Pipeline reactivo de 4 flujos en paralelo mediante el operador `combine`:
  1. `immersionPlanDao.getAll()` (Planes Room)
  2. `checklistRecordDao.getAll()` (Récords Room)
  3. `_searchQuery` (Texto de búsqueda libre)
  4. `_selectedStatusFilter` (Filtro por chips de estado)
* Filtrado en memoria RAM instantáneo a 60 FPS sin saturar SQLite con consultas adicionales.
* Diálogo modal de auditoría completa (`HistoryDetailDialog`) con desglose de ítems, veredictos y miniaturas fotográficas.

### 📊 5. Informes Analíticos de Rendimiento y Prevención
* Cálculo automático de tasas de cumplimiento porcentual.
* Gráfico de distribución de veredictos (`APROBADO`, `RECHAZADO`, `OBSERVACION`).
* Ranking Top 3 de ítems con mayor recurrencia de hallazgos críticos para mantenimiento preventivo.

---

## 5. Arquitectura del Software y Patrones de Diseño

El sistema está construido siguiendo la **Guía Oficial de Arquitectura de Android (Google)**, implementando **MVVM Estricto** y **Unidirectional Data Flow (UDF)**:

```mermaid
flowchart TD
    subgraph UI_Layer ["Capa de Presentación (UI Layer - Jetpack Compose)"]
        direction TB
        Screens["Screens & Scaffold<br/>(DashboardScreen, PlannerScreen, etc.)"]
        Components["Componentes Reutilizables SRP<br/>(AquaMetricCard, ProfileHeaderCard, HistoryComponents)"]
        Screens --> Components
    end

    subgraph ViewModel_Layer ["Capa de Negocio y Estado (ViewModel Layer)"]
        direction TB
        VMs["ViewModels (StateFlow / UDF)<br/>PlannerViewModel, HistoryViewModel, ChecklistViewModel"]
        StateClasses["UI State Inmutable<br/>(PlanFormState, DraftAnswer, HistoryAuditDetail)"]
        VMs --> StateClasses
    end

    subgraph Data_Layer ["Capa de Datos (Data Layer - Single Source of Truth)"]
        direction TB
        Repo["AquaCheckRepository<br/>(Punto único de acceso y transacciones)"]
        DB["AquaCheckDatabase (Room SQLite)<br/>Singleton @Volatile + TypeConverters"]
        DAOs["6 Data Access Objects (DAOs)<br/>Flow&lt;List&lt;T&gt;&gt; y suspend fun"]
        Entities["6 Entidades Relacionales<br/>(User, Plan, Checklist, etc.)"]
        Repo --> DB
        DB --> DAOs
        DAOs --> Entities
    end

    UI_Layer -- "1. Dispara Eventos / Acciones (User Action)" --> ViewModel_Layer
    ViewModel_Layer -- "2. Consulta / Muta Datos (suspend / Flow)" --> Data_Layer
    Data_Layer -- "3. Emite Datos Reactivos (Flow / SQLite)" --> ViewModel_Layer
    ViewModel_Layer -- "4. Expone StateFlow inmutable" --> UI_Layer
    UI_Layer -. "5. collectAsState() / Recomposición Visual" .-> Screens
```

### Principios y Patrones Clave Aplicados
1. **Unidirectional Data Flow (UDF):** El estado desciende inmutablemente hacia los Composables; los eventos ascienden mediante lambdas hacia el ViewModel (`formState.copy(...)`).
2. **Single Responsibility Principle (SRP):** Pantallas monolíticas de más de 800 líneas fueron modularizadas en submódulos de componentes dedicados (`PlannerComponents.kt`, `ChecklistComponents.kt`, `HistoryComponents.kt`).
3. **Don't Repeat Yourself (DRY):** Componentes visuales transversales unificados en `view/components/` (`AquaMetricCard.kt`, `ProfileHeaderCard.kt`, `DashboardMetricGrid.kt`) y colores centralizados con `aquaTextFieldColors()`.
4. **Patrón Singleton Thread-Safe:** Implementación canónica de `AquaCheckDatabase` con `@Volatile` y `synchronized(this)`.
5. **Decisión Arquitectónica `diverIds`:** Serialización CSV en `ImmersionPlan.diverIds` (`"1,6"`) que simplifica consultas y elimina la sobrecarga de tablas cruzadas intermedias M:N en SQLite.

---

## 6. Estructuración del Proyecto y Paquetes

La estructura de carpetas sigue una separación nítida por capas de responsabilidad:

```text
app/src/main/java/com/example/aquacheck/
│
├── MainActivity.kt                  # Punto de entrada Single-Activity; inicializa DB, Repo y AppNavigation
│
├── model/                           # CAPA DE DATOS Y DOMINIO
│   ├── local/
│   │   ├── AquaCheckDatabase.kt    # Base de datos Room, @TypeConverters y Singleton Thread-Safe
│   │   ├── dao/                    # Interfaces de acceso a datos (Queries reactivas)
│   │   │   ├── ChecklistAnswerDao.kt
│   │   │   ├── ChecklistRecordDao.kt
│   │   │   ├── ImmersionPlanDao.kt
│   │   │   ├── TemplateDao.kt
│   │   │   ├── TemplateItemDao.kt
│   │   │   └── UserDao.kt
│   │   └── entities/               # Entidades Room y Enums de Dominio con extensiones
│   │       ├── ChecklistAnswer.kt
│   │       ├── ChecklistRecord.kt
│   │       ├── ImmersionPlan.kt
│   │       ├── Template.kt
│   │       ├── TemplateItem.kt
│   │       └── User.kt
│   └── repository/
│       └── AquaCheckRepository.kt  # Single Source of Truth; inyección de DAOs y semillas Mock
│
├── viewmodel/                       # CAPA DE NEGOCIO Y GESTIÓN DE ESTADO
│   ├── AuthViewModel.kt            # Manejo de sesión y usuario autenticado
│   ├── ChecklistViewModel.kt       # Lógica del checklist, updateDraft inline, firmas y juramento
│   ├── DashboardViewModel.kt       # Métricas de turno, planes activos y filtros por rol
│   ├── HistoryViewModel.kt         # Filtrado reactivo combinado (combine) y carga forense
│   ├── PlannerViewModel.kt         # PlanFormState, 8 reglas de validación y guardado
│   ├── ProfileViewModel.kt         # Datos de credenciales marítimas y categorías de usuario
│   └── ReportsViewModel.kt         # Indicadores analíticos, porcentajes y ranking de fallas
│
├── view/                            # CAPA DE PRESENTACIÓN (JETPACK COMPOSE)
│   ├── navigation/
│   │   └── AppNavigation.kt        # Rutas centralizadas, Scaffold raíz, Drawer, BottomNav y RBAC
│   ├── components/                 # Componentes reutilizables transversales (Design System)
│   │   ├── AquaMetricCard.kt       # Micro-tarjeta estándar para KPIs climáticos y credenciales
│   │   ├── DashboardMetricGrid.kt  # Cuadrícula 2x2 declarativa para métricas pareadas
│   │   └── ProfileHeaderCard.kt    # Cabecera compartida de perfil y botón de logout
│   └── screens/                    # Pantallas y sus submódulos SRP
│       ├── LoginScreen.kt          # Selector interactivo de perfiles con credenciales rápidas
│       ├── DashboardScreen.kt      # Bifurcación declarativa: BuzoDashboard vs AdminDashboard
│       ├── PlannerScreen.kt        # Orquestador del planificador y lista de planes
│       ├── PlannerComponents.kt    # Formulario, selectores de fecha/hora M3 y chips de buzos
│       ├── ChecklistScreen.kt      # Contratos nativos de cámara/galería y confirmación
│       ├── ChecklistComponents.kt  # Tarjetas de ítems, justificaciones y certificación legal
│       ├── HistoryScreen.kt        # Buscador, FilterChips y LazyColumn de inmersiones
│       ├── HistoryComponents.kt    # Tarjeta de inmersión y diálogo modal HistoryDetailDialog
│       ├── ReportsScreen.kt        # Panel de gráficos estadísticos y métricas de seguridad
│       └── ProfileScreen.kt        # Perfil operativo/administrativo según categoría náutica
│
└── ui/theme/                        # DESIGN SYSTEM Y ESTILOS
    ├── Color.kt                    # Paleta marítima industrial (AquaNavy, AquaOrange, AquaSurface)
    ├── Theme.kt                    # Tema oscuro corporativo y helper aquaTextFieldColors()
    └── Type.kt                     # Jerarquía tipográfica Material Design 3
```

---

## 7. Catálogo Detallado de Clases y Módulos Creados

### 🗄️ Entidades de Dominio (`model/local/entities/`)
* **`User.kt`:** Modela al trabajador acuícola. Incluye el enum `UserRole` (`BUZO`, `BUZO_DE_EMERGENCIA`, `SUPERVISOR`, `JEFE_DE_CENTRO`, `PREVENCIONISTA`), `ProfileCategory` y las funciones de extensión de dominio:
  * `isDiver()`: Verifica si el perfil es operativo submarino.
  * `isAdminOrSupervisor()`: Verifica si cuenta con privilegios de superficie.
  * `displayName()`: Texto oficial del cargo en español.
  * `toProfileCategory()`: Mapea a categoría operativa o administrativa.
* **`ImmersionPlan.kt`:** Define la faena de buceo. Contiene campos como `location`, `workType`, `duration`, `scheduledDate`, `supervisorId`, `diverIds` (String CSV), `standbyDiverId`, y los enums `ImmersionLevel` y `ImmersionStatus` con su respectivo `displayName()`.
* **`Template.kt` & `TemplateItem.kt`:** Plantillas de seguridad y sus preguntas individuales. `TemplateItem` define si la pregunta exige obligatoriamente fotografía de respaldo (`requiresPhoto`).
* **`ChecklistRecord.kt`:** Registro inmutable de certificación de faena. Guarda marcas de tiempo, tipo de chequeo (`PRE`/`POST`), firmas digitales del supervisor y dotación, y el booleano legal `responsibilityAccepted`.
* **`ChecklistAnswer.kt`:** Respuesta individual a un ítem. Almacena el veredicto `AnswerStatus` (`APROBADO`, `RECHAZADO`, `OBSERVACION`), justificación escrita y la URI o ruta del archivo de imagen.

### 🔌 Persistencia y Repositorio (`model/local/` & `model/repository/`)
* **`AquaCheckDatabase.kt`:** Clase abstracta de Room con versión de esquema controlada (`version = 2`, `fallbackToDestructiveMigration()`). Contiene la clase `AquaCheckConverters` con 10 métodos `@TypeConverter` bidireccionales y el companion object thread-safe `getInstance()`.
* **DAOs (`*Dao.kt`):** Interfaces con métodos corrutinados. Consultas de lectura retornan `Flow<List<T>>` para emisión reactiva; inserciones y actualizaciones utilizan `suspend fun`.
* **`AquaCheckRepository.kt`:** Única fuente de verdad. Centraliza el acceso a los 6 DAOs e inserta datos semilla de prueba coherentes con relaciones válidas (`populateInitialData()`) si la base de datos está vacía.

### 🧠 Capa de Negocio (`viewmodel/`)
* **`PlannerViewModel.kt`:** Administra el estado inmutable `PlanFormState`. Su método `validateForm(): Boolean` procesa las 8 reglas normativas de DIRECTEMAR sin tocar la UI.
* **`ChecklistViewModel.kt`:** Mantiene `answers: StateFlow<Map<Int, DraftAnswer>>`. Utiliza la función inline `updateDraft()` para mutaciones atómicas, valida justificaciones obligatorias ante rechazos y conecta la firma digital automática con la sesión activa.
* **`HistoryViewModel.kt`:** Implementa el operador reactivo `combine` uniendo 4 flujos en memoria con RBAC para buzos. Controla la carga asíncrona del modal de auditoría forense (`selectEntryForDetail()`).
* **`DashboardViewModel.kt`:** Expone flujos filtrados de inmersiones (`activePlans`, `plannedPlans`, `finishedPlans`) y adapta los contadores de faena según el perfil autenticado.
* **`AuthViewModel.kt`, `ReportsViewModel.kt`, `ProfileViewModel.kt`:** Gestionan autenticación rápida, estadísticas de rendimiento y credenciales marítimas respectivamente.

### 🎨 Capa de Vista y Componentes (`view/` & `ui/theme/`)
* **`AppNavigation.kt`:** Orquesta el grafo de navegación. Construye la barra de navegación inferior de 3 o 5 ítems según rol, administra el menú lateral `ModalNavigationDrawer` y establece guardias activas contra accesos no autorizados.
* **`AquaMetricCard.kt`:** Componente atómico reutilizable que estandariza la visualización de métricas y tarjetas en toda la aplicación.
* **`DashboardMetricGrid.kt`:** Cuadrícula declarativa 2x2 que unifica la distribución de indicadores entre buzos y supervisores.
* **`ProfileHeaderCard.kt`:** Encabezado reutilizable de perfil que consolida identidad, rol y flujo de cierre de sesión (DRY).
* **`Theme.kt`:** Define la identidad visual industrial nocturna de AquaCheck y provee `aquaTextFieldColors()` para estandarizar bordes, etiquetas y estados de error en todos los campos de texto.

---

## 8. Recursos Nativos del Dispositivo (Hardware y Sistema Operativo)

Para cumplir con los estándares de faena marítima sin sobrecargar el peso del APK ni solicitar permisos invasivos, AquaCheck utiliza los contratos oficiales de **AndroidX Activity Result**:

```
┌────────────────────────────────────────────────────────────────────────────────────────┐
│                        RECURSOS NATIVOS INTEGRADOS EN AQUACHECK                        │
├──────────────────────────┬─────────────────────────────┬───────────────────────────────┤
│ Recurso del Sistema      │ Contrato Oficial AndroidX   │ Gestión de Permisos / Ventaja │
├──────────────────────────┼─────────────────────────────┼───────────────────────────────┤
│ 📸 Cámara de Terreno     │ TakePicturePreview()        │ 0 Permisos (Sin FileProvider) │
│ 🖼️ Photo Picker Galería  │ PickVisualMedia()           │ Privacy by Design (0 Permisos)│
│ 📅 Calendario y Reloj    │ DatePicker / TimePicker M3  │ 100% Compose Puro en UTC      │
└──────────────────────────┴─────────────────────────────┴───────────────────────────────┘
```

1. **Cámara Nativa (`TakePicturePreview`):**
   * Ubicada en [`ChecklistScreen.kt`](app/src/main/java/com/example/aquacheck/view/screens/ChecklistScreen.kt).
   * Delega la captura a la app del sistema mediante un Intent implícito.
   * Retorna directamente un `Bitmap` en memoria, evitando la configuración de archivos XML `file_paths.xml` o dependencias externas pesadas como CameraX.
2. **Selector Multimedia Seguro (`PickVisualMedia`):**
   * Ubicado en [`ChecklistScreen.kt`](app/src/main/java/com/example/aquacheck/view/screens/ChecklistScreen.kt).
   * Implementa el estándar moderno de privacidad de Google (compatible con Android 4.4+ mediante Google Play Services).
   * No requiere permisos peligrosos como `READ_EXTERNAL_STORAGE` o `READ_MEDIA_IMAGES`. La app solo accede al archivo específico que el operario selecciona.
3. **Calendario y Reloj Nativos Material 3 (`DatePickerDialog` & `TimePicker`):**
   * Ubicados en [`PlannerComponents.kt`](app/src/main/java/com/example/aquacheck/view/screens/PlannerComponents.kt).
   * Formateo de fechas mediante `SimpleDateFormat` con zona horaria UTC explícita.
   * Evita dependencias de `java.time.LocalDate` que requerirían `coreLibraryDesugaring` en Gradle para APIs menores a 26, garantizando compilación ágil y máxima compatibilidad.

---

## 9. Plataforma de Entrenamiento y Academia de Defensa

El repositorio incluye una plataforma web educativa e interactiva en Vanilla HTML5, CSS3 y JavaScript ubicada en [`docs/academia-defensa/`](docs/academia-defensa/) diseñada para preparar la defensa oral individual en vivo en Android Studio (Evaluación Parcial 3):

* **Cronómetro Maestro Oficial (15 Minutos):** Línea de tiempo dividida en las 6 fases de la pauta DSY1105 con guiones, acciones en el emulador y archivos de código a proyectar en cada minuto.
* **Radiografía del Código por Módulos (A - E):** Explicación pedagógica profunda línea por línea de los flujos de Login/RBAC, Dashboard, Planificador, Checklist e Historial reactivo.
* **Simulador de Modificaciones en Vivo (10 Ejercicios):** Entrenador para los últimos 3 minutos de examen con comparador visual Diff (Antes vs. Después) y guion técnico de 20 segundos para relatar mientras compila Gradle.
* **Laboratorio de Flashcards 3D y Quiz:** 12 tarjetas giratorias por indicador de rúbrica y simulacro de examen con cálculo de puntaje en vivo.

> Para utilizarla, basta con abrir [`docs/academia-defensa/index.html`](docs/academia-defensa/index.html) en cualquier navegador web moderno (no interfiere con el build de Gradle de Android).

---

## 10. Instrucciones de Instalación, Compilación y Pruebas

### Requisitos del Sistema
* **Android Studio:** Ladybug (2024.2.1) o superior.
* **JDK:** Java Development Kit 17 (configurado en `JAVA_HOME`).
* **Android SDK:** Compile SDK 35 / Min SDK 24 / Target SDK 35.
* **Dispositivo de Pruebas:** Emulador con Android 8.0 (API 26) o superior, o dispositivo físico con depuración USB habilitada.

### Pasos para Clonar y Compilar

```bash
# 1. Clonar el repositorio
git clone https://github.com/usuario/AquaCheck.git
cd AquaCheck

# 2. Compilar el código fuente Kotlin
./gradlew compileDebugKotlin

# 3. Ejecutar la suite completa de pruebas unitarias
./gradlew testDebugUnitTest

# 4. Generar el paquete APK de desarrollo
./gradlew assembleDebug
```

> Los APK generados se ubicarán en `app/build/outputs/apk/debug/app-debug.apk`.

---

## 11. Matriz de Cumplimiento de Rúbrica (Evaluación Parcial 2 y 3)

| Indicador de Evaluación | Ponderación | Aspecto Clave Evaluado | Implementación en AquaCheck |
| :--- | :---: | :--- | :--- |
| **IE 2.1.1** | **20%** | Formularios, validación visual y manejo de errores. | `PlannerViewModel.validateForm()` con 8 reglas de negocio, `isError`, `supportingText` reactivo y `PlanFormState`. |
| **IE 2.1.2** | **7%** | Material Design 3, navegación y Scaffold adaptativo. | Single-Activity con `AppNavigation.kt`, `NavigationBar`, `ModalNavigationDrawer` adaptativo y componentes reutilizables DRY. |
| **IE 2.2.1** | **10%** | Desacoplamiento de lógica en ViewModel y UDF. | ViewModel expone `StateFlow` inmutable; cero lógica en Composables; mutaciones con `updateDraft` inline. |
| **IE 2.2.2** | **22%** | Listas reactivas, búsqueda libre, filtros y detalle. | `HistoryViewModel.kt` con operador `combine` (4 flujos simultáneos en RAM), `FilterChip` combinados y modal `HistoryDetailDialog`. |
| **IE 2.3.1** | **7%** | Arquitectura en capas y control de acceso RBAC. | `AquaCheckRepository` como SSOT; funciones de dominio en `User.kt`; intercepción de rutas por rol en `NavHost`. |
| **IE 2.3.2** | **18%** | Persistencia relacional con Room SQLite y DAOs. | 6 entidades relacionales, claves foráneas, `@TypeConverters`, Singleton `@Volatile` y serialización CSV de dotación. |
| **IE 2.4.1** | **7%** | Integración de recursos nativos del dispositivo. | Cámara rápida (`TakePicturePreview`), Galería (`PickVisualMedia`) y `DatePickerDialog`/`TimePicker` en UTC. |
| **IE 2.4.2** | **12%** | Gestión de permisos y privacidad por diseño. | Cero permisos peligrosos en `AndroidManifest.xml`; delegación segura a intents del sistema operativo. |

---

## 📄 Licencia y Derechos

Proyecto desarrollado con fines académicos y de vinculación con el medio (VcM) para la asignatura **DSY1105** en **Duoc UC**. Propiedad intelectual del equipo de desarrollo **CriticalCode 4** bajo colaboración técnica con problemáticas operativas de **AquaChile**.
