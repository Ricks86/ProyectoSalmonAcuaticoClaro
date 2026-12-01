# 🤿 AquaCheck Buceo — Ecosistema Digital Full-Stack de Seguridad y Trazabilidad Marítima

[![Android](https://img.shields.io/badge/Platform-Android%20%7C%20Jetpack%20Compose-3DDC84.svg?style=flat&logo=android)](https://www.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF.svg?style=flat&logo=kotlin)](https://kotlinlang.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.4%20%7C%20Java%2017-6DB33F.svg?style=flat&logo=springboot)](https://spring.io/projects/spring-boot)
[![Swagger](https://img.shields.io/badge/OpenAPI%203.0-Swagger%20UI-85EA2D.svg?style=flat&logo=swagger)](https://swagger.io/)
[![Coverage](https://img.shields.io/badge/Tests%20Coverage-%3E90%25%20Domain%20%7C%20Repo-brightgreen.svg?style=flat&logo=junit5)](https://junit.org/)
[![Normativa](https://img.shields.io/badge/DIRECTEMAR-D.S.%20N°%20752%20%7C%20EA4-003366.svg?style=flat)](https://www.directemar.cl/)

> **AquaCheck Buceo** es una solución empresarial **Full-Stack** compuesta por una **aplicación móvil Android nativa Offline-First** conectada de forma asíncrona mediante **Retrofit** y **Jetpack WorkManager** a un **microservicio REST en Spring Boot 3 con base de datos relacional y OpenAPI / Swagger UI**.  
> Diseñada para digitalizar, controlar y auditar con rigor forense las faenas de buceo comercial en la industria salmonera del sur de Chile (**AquaChile**), bajo la estricta reglamentación marítima de **DIRECTEMAR (Armada de Chile)**.

---

## 📑 Tabla de Contenidos

1. [Información General y Presentación del Ecosistema Full-Stack](#1-información-general-y-presentación-del-ecosistema-full-stack)
2. [Problemática Territorial VcM y Solución Propuesta](#2-problemática-territorial-vcm-y-solución-propuesta)
3. [Equipo de Desarrollo, Planificación y Contexto Académico](#3-equipo-de-desarrollo-planificación-y-contexto-académico)
   * [Cambios y Mejoras para la Eva 3](#cambios-y-mejoras-para-la-eva-3)
4. [Funcionalidades Principales del Ecosistema](#4-funcionalidades-principales-del-ecosistema)
5. [Arquitectura del Software, Patrones de Diseño y Modo Offline-First](#5-arquitectura-del-software-patrones-de-diseño-y-modo-offline-first)
6. [Microservicio Backend Spring Boot 3 y Swagger UI](#6-microservicio-backend-spring-boot-3-y-swagger-ui)
7. [Estructuración del Proyecto y Paquetes](#7-estructuración-del-proyecto-y-paquetes)
8. [Catálogo Detallado de Clases y Módulos Creados](#8-catálogo-detallado-de-clases-y-módulos-creados)
9. [Recursos Nativos del Dispositivo (Hardware y Sistema Operativo)](#9-recursos-nativos-del-dispositivo-hardware-y-sistema-operativo)
10. [Suite Exhaustiva de Pruebas (>90% Cobertura) y Compose UI Test](#10-suite-exhaustiva-de-pruebas-90-cobertura-y-compose-ui-test)
11. [Firma Digital Segura de APK y Seguridad en Git](#11-firma-digital-segura-de-apk-y-seguridad-en-git)
12. [Instrucciones de Instalación, Despliegue y Pruebas](#12-instrucciones-de-instalación-despliegue-y-pruebas)
13. [Licencia y Derechos](#13-licencia-y-derechos)

---

## 1. Información General y Presentación del Ecosistema Full-Stack

El buceo acuícola en centros de engorde de salmónidos en el sur de Chile (regiones de Los Lagos, Aysén y Magallanes) constituye una faena de **alto riesgo operacional**. Los operarios realizan descensos periódicos para inspección y reparación de mallas loberas, extracción de mortalidad y recambio de redes, sometidos a temperaturas extremas, fuertes corrientes y descompresión hiperbárica. La falta habitual de cobertura de telecomunicaciones en fiordos australes suele provocar desconexión y pérdida de trazabilidad.

**AquaCheck** resuelve integralmente este desafío mediante un ecosistema distribuido en dos capas:

1. **Cliente Móvil Android Nativo (`AquaCheck`):**
   * UI declarativa construida en **Jetpack Compose Material 3** con paleta semántica dual ("Modo Sol ☀️ / Modo Bodega 🌙").
   * Persistencia local relacional en **Room SQLite** y sesión segura en **Jetpack DataStore Preferences**.
   * Cola de fondo resiliente con **Jetpack WorkManager** (`SyncWorker`) para sincronización automática cuando el terminal recupera la señal de red.
   * Telemetría ambiental en tiempo real consumiendo la API externa pública de **Open-Meteo Marine**.
2. **Servidor y Microservicio Backend (`backend-springboot`):**
   * Microservicio RESTful desarrollado en **Spring Boot 3 (Java 17)** con base de datos H2.
   * **Validación redundante de reglas críticas de DIRECTEMAR en el servidor:** Rechaza aprobaciones de zarpe si un buzo > 45 años no cuenta con test de esfuerzo al día o si un equipo crítico carece de fotografía forense.
   * Documentación interactiva y consola de pruebas en vivo con **Springdoc OpenAPI / Swagger UI**.

---

## 2. Problemática Territorial VcM y Solución Propuesta

| Situación Tradicional (Papel) | Solución Digital con AquaCheck |
| :--- | :--- |
| **Deterioro Físico:** Planillas expuestas a lluvia, agua salada y salpicaduras en pontones y embarcaciones. | **Almacenamiento Local Seguro:** Base de datos relacional SQLite (Room) resistente a reinicios y pérdida de conectividad. |
| **Omisiones de Seguridad:** Ítems marcados con firmas vacías, datos ilegibles o checklists incompletos. | **Validación Reactiva 100%:** Bloqueo algorítmico si faltan respuestas, firmas o la Declaración Jurada. |
| **Suplantación de Firmas:** Cualquier persona podía escribir el nombre de un supervisor ausente. | **Firma Digital Automática:** Extraída de la sesión autenticada (`User.name` + `UserRole.displayName()`). |
| **Falta de Trazabilidad Rápida:** Horas perdidas buscando archivadores físicos ante inspecciones navales. | **Búsqueda Reactiva Multicriterio:** Filtrado combinado en memoria RAM a 60 FPS con el operador `combine` de Coroutines. |

---

## 3. Equipo de Desarrollo, Planificación y Contexto Académico

* **Institución:** Duoc UC — Escuela de Informática y Telecomunicaciones
* **Asignatura:** DSY1105 — Desarrollo de Aplicaciones Móviles
* **Sección:** 002D
* **Equipo de Desarrollo:** Juan Fernández (`DuckyRichii`) y colaborador (`Ricks86`)
* **Caso de Estudio VcM:** Faenas Acuícolas AquaChile — DIRECTEMAR (Armada de Chile)
* **Tablero de Planificación (Trello):** [AquaCheck - DSY1105 (Eva 3)](https://trello.com/b/JROZs8xv)

---

### Mejoras Consolidadas para Evaluación Final Transversal (EFT)

* **Reglas de Negocio Críticas (`SafetyTrafficLightEngine` / `PlannerViewModel`):**
  * **Rangos de Profundidad:** `1-10 m`, `11-20 m`, `21-30 m` y `31-40 m`. Sobre **20 metros**, la fotografía de maleta/equipo es obligatoria para cerrar la faena.
  * **Descanso Obligatorio de 24 Horas:** Bloqueo automático del buzo tras participar en una inmersión, calculando y mostrando la fecha/hora de próxima disponibilidad.
  * **Capitanía de Puerto (Abierto / Cerrado por mal clima):** Consulta Open-Meteo Marine + estado académico simulado persistido en DataStore que bloquea el inicio o cierre de faenas cuando el puerto está cerrado.
  * **Habilitación, Buzo de Emergencia y Resultados Visibles:** Validación de habilitación y puntaje de escuela, exigencia de buzo de emergencia distinto al principal, y dictamen explícito (`Aprobada para revisión`, `Observada` o `Bloqueada`).
* **Ficha del Buzo, Carpeta Documental e Historial por Centro:**
  * Asociación de buzos a múltiples centros con historial único filtrable por centro (`HistoryViewModel` + `combine`).
  * Consulta de **Carpeta Documental** en `ProfileScreen` con fichas AST y documentos médicos simulados (datos 100% ficticios).
* **Informe Formal de Faena en PDF (`PdfReportGenerator`):**
  * Generación nativa con `PdfDocument` y descarga/compartición mediante `FileProvider` desde el detalle de cada faena en Historial.
* **APK Firmada:** Incluida en [`app/release/AquaCheck.apk`](app/release/AquaCheck.apk) (generada con `./gradlew assembleRelease` usando `keystore.properties` local excluido de Git).

---

### Cambios y Mejoras para la Eva 3

A partir de la defensa anterior (donde las observaciones se centraron exclusivamente en detalles estéticos), el proyecto evolucionó hacia un ecosistema Full-Stack completo cumpliendo todos los requerimientos técnicos de la **Evaluación 3 (EA4 / EA5)**:

* **Correcciones Estéticas y UI/UX (Feedback Defensa Anterior):**
  * Refinamiento visual en **Material 3** con contraste optimizado para **Modo Bodega 🌙** (baja luminosidad) y **Modo Sol ☀️** (cubierta).
  * Diálogo modal de auditoría forense en Historial (`HistoryScreen`) con visualización de respuestas y evidencias fotográficas.
  * Reorganización de componentes y tarjetas de métricas (`DashboardMetricGrid`, `ChecklistComponents`, `PlannerComponents`).
* **Nuevos Módulos Operativos y Reglas Normativas:**
  * **Módulo de Prevencionista / RR.HH. (`HrManagementScreen` / `HrViewModel`):** Gestión de parámetros de checklist y fichas médicas simuladas de buzos (edad, IMC, examen preocupacional, puntaje Escuela de Buceo de Calbuco, encuesta preventiva y vigencia de test de esfuerzo).
  * **Motor Automático de Semáforo (`SafetyTrafficLightEngine`):** Evaluación Verde / Amarillo / Rojo con bloqueo estricto ante buzos > 45 años sin test de esfuerzo vigente, parámetros alterados, equipos críticos «No cumple» o fotografías faltantes.
  * **Evidencia Fotográfica y Línea Base:** Captura/selección obligatoria para 4 equipos críticos (maleta de suministro de aire, filtros del compresor, aletas y dispositivo Census) con comparación lado a lado frente a fotografía de referencia y notas de inspección.
  * **Bitácora Post-Inmersión y Panel de Alertas:** Importación telemétrica simulada desde computador **Census** (`PostDiveScreen`), detección automática de excesos (> 24 m/min en descenso o > 9 m/min en ascenso) y generación de alertas inborrables auditables por Jefatura (`AlertsPanelScreen`).
* **Microservicios Spring Boot 3, Offline-First y Red:**
  * **Backend Spring Boot 3 + H2 Persistente + Swagger/OpenAPI (`backend-springboot/`):** Endpoints REST CRUD con validación espejo en servidor (`SafetyValidationService.java`).
  * **Sincronización Offline-First:** Persistencia local en **Room**, preferencias y sesión en **DataStore**, y cola de reintentos idempotente (`operationUuid`) con **WorkManager (`SyncWorker`)**.
  * **API Externa Oceanográfica:** Consumo de **Open-Meteo Marine API** vía Retrofit en el Dashboard como contexto marítimo.
  * **Configuración Dinámica de IP en Login (`⚙️`):** Botón discreto en `LoginScreen` persistido en DataStore para apuntar al backend por Wi-Fi/Hotspot desde teléfono físico sin recompilar la APK.
* **Calidad, Pruebas y Entrega:**
  * Cobertura JaCoCo **≥ 90%** en `viewmodel`, `repository` y `domain` (87 tests unitarios Android + 5 tests Spring Boot + Compose UI Test `ChecklistCriticalBlockUiTest`).
  * Configuración segura de firma Release (`signingConfigs` + `keystore.properties.template` excluyendo `.jks` y credenciales de Git).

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

### 🚦 3. Motor Automático de Semáforo de Seguridad (`SafetyTrafficLightEngine.kt`)
Clase de dominio desacoplada que cruza en tiempo real:
* **Antecedentes Médicos y Académicos:** Edad > 45 años, vigencia de examen preocupacional, IMC < 30 y puntaje de egreso de la Escuela de Calbuco (> 85%).
* **Equipos Críticos y Evidencia Fotográfica:** Maleta de suministro de aire, filtros del compresor, aletas de buceo y sensor Census con fotografía forense y comparación de línea base.
* **Bloqueo Infranqueable:** Si el semáforo se torna **ROJO**, el botón de aprobación en `ChecklistScreen` cambia a `"Aprobación Bloqueada (Semáforo Rojo)"` con `enabled = false`.

### ✅ 4. Checklist Digital con Declaración Jurada DIRECTEMAR y Evidencia Fotográfica
* Gestión de respuestas en borrador mediante `answers: StateFlow<Map<Int, DraftAnswer>>`.
* Función de orden superior inline `updateDraft()` que optimiza mutaciones atómicas en memoria.
* Exigencia del 100% de cobertura y justificación obligatoria (mínimo 10 caracteres o fotografía adjunta) ante rechazos.
* Checkbox de fe de juramento legal de supervisión con persistencia en `ChecklistRecord.responsibilityAccepted`.

### ⏱️ 5. Bitácora Post-Inmersión y Alertas 24/9 m/min (`PostDiveTelemetryValidator.kt`)
* Supervisa el cumplimiento de los límites fisiológicos de descompresión:
  * **Velocidad de Descenso:** Máximo **24 m/min**.
  * **Velocidad de Ascenso:** Límite crítico de **9 m/min** (riesgo de barotrauma y aeroembolia).
* Toda infracción genera un evento histórico inmutable en `SafetyAlertDao` que no puede ser eliminado por ningún operario.

### 🔍 6. Historial Reactivo, Filtros Combinados y Detalle Forense
* Pipeline reactivo de 4 flujos en paralelo mediante el operador `combine`:
  1. `immersionPlanDao.getAll()` (Planes Room)
  2. `checklistRecordDao.getAll()` (Récords Room)
  3. `_searchQuery` (Texto de búsqueda libre)
  4. `_selectedStatusFilter` (Filtro por chips de estado)
* Filtrado en memoria RAM instantáneo a 60 FPS sin saturar SQLite con consultas adicionales.
* Diálogo modal de auditoría completa (`HistoryDetailDialog`) con desglose de ítems, veredictos y miniaturas fotográficas.

### 📊 7. Informes Analíticos de Rendimiento y Prevención
* Cálculo automático de tasas de cumplimiento porcentual.
* Gráfico de distribución de veredictos (`APROBADO`, `RECHAZADO`, `OBSERVACION`).
* Ranking Top 3 de ítems con mayor recurrencia de hallazgos críticos para mantenimiento preventivo.

### 🌊 8. Integración con API Externa Oceanográfica (Open-Meteo)
AquaCheck integra datos meteorológicos y marinos en vivo mediante la API pública de **Open-Meteo**:
* **Ubicación Geográfica:** Coordenadas de Puerto Montt / Seno de Reloncaví (`-41.48, -72.95`).
* **Telemetría Consultada:** Temperatura superficial, velocidad y ráfagas de viento a 10m, código meteorológico WMO y altura de ola.
* **Implementación:** Modelada en [`ExternalMarineWeatherApi.kt`](app/src/main/java/com/example/aquacheck/model/network/ExternalMarineWeatherApi.kt) y consumida reactivamente en el Dashboard sin interferir con las decisiones de seguridad de Room.

---

## 5. Arquitectura del Software, Patrones de Diseño y Modo Offline-First

### Arquitectura en Capas Android (MVVM Estricto y UDF)
El sistema cliente está construido siguiendo la **Guía Oficial de Arquitectura de Android (Google)**:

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
        Entities["Entidades Relacionales<br/>(User, Plan, Checklist, PostDiveLog, SafetyAlert)"]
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
2. **Single Responsibility Principle (SRP):** Pantallas monolíticas fueron modularizadas en submódulos de componentes dedicados (`PlannerComponents.kt`, `ChecklistComponents.kt`, `HistoryComponents.kt`).
3. **Don't Repeat Yourself (DRY):** Componentes visuales transversales unificados en `view/components/` (`AquaMetricCard.kt`, `ProfileHeaderCard.kt`, `DashboardMetricGrid.kt`) y colores centralizados con `MaterialTheme.colorScheme` y `MaterialTheme.aquaColors`.
4. **Patrón Singleton Thread-Safe:** Implementación canónica de `AquaCheckDatabase` con `@Volatile` y `synchronized(this)`.
5. **Decisión Arquitectónica `diverIds`:** Serialización CSV en `ImmersionPlan.diverIds` (`"1,6"`) que simplifica consultas y elimina la sobrecarga de tablas intermedias M:N en SQLite.

### Pipeline de Datos Offline-First en Alta Mar
El flujo de datos garantiza que el usuario nunca quede bloqueado por falta de conectividad en pontones o embarcaciones:

```
┌────────────────────────────────────────────────────────────────────────────────────────┐
│                   PIPELINE DE DATOS OFFLINE-FIRST (AQUACHECK)                          │
├────────────────────────────────────────────────────────────────────────────────────────┤
│                                                                                        │
│   [ Usuario / Terreno ]                                                                │
│             │                                                                          │
│             ▼                                                                          │
│   [ Jetpack Compose UI ]  ◄── StateFlow reactivo (UDF) ──  [ ViewModels ]              │
│                                                                  │                     │
│                                                                  ▼                     │
│   [ Jetpack DataStore ] ◄──── (Sesión Activa + Flag Modo Alta Mar) ────┤                │
│                                                                        │               │
│                                                                        ▼               │
│   [ Room SQLite (SSOT) ]  ◄── Inserción Inmediata (syncStatus = PENDING) ──┤            │
│                                                                        │               │
│                                                                        ▼               │
│   [ Jetpack WorkManager ] ──► SyncWorker (Constraint: NetworkType.CONNECTED)           │
│                                            │                                           │
│                                            ▼                                           │
│                                 [ Retrofit + OkHttp ]                                  │
│                                            │                                           │
│                         (Llamada REST asíncrona con UUID)                              │
│                                            ▼                                           │
│                         [ Backend Spring Boot 3 (H2 DB) ]                              │
│                                                                                        │
└────────────────────────────────────────────────────────────────────────────────────────┘
```

1. **Room SQLite como Única Fuente de Verdad (SSOT):** Cada inmersión, checklist y alerta se guarda localmente de inmediato con un identificador de idempotencia `operationUuid`.
2. **Sesión Robusta con Jetpack DataStore:** Evita que el operario deba re-autenticarse si el terminal se apaga o reinicia en alta mar.
3. **Sincronización Automática con WorkManager:** `SyncWorker` se encola ante cada confirmación y se activa de forma no intrusiva con reintentos exponenciales automáticos ante caídas de conexión.

---

## 6. Microservicio Backend Spring Boot 3 y Swagger UI

El directorio [`backend-springboot/`](backend-springboot/) contiene el backend corporativo completo listo para su ejecución:

* **Endpoints REST Expuestos:**

| Controlador | Método | Ruta | Descripción |
| :--- | :--- | :--- | :--- |
| `AuthController` | `POST` | `/api/auth/login` | Autenticación de usuario y validación de rol. |
| `UserController` | `GET` | `/api/users` | Lista el personal y buzos registrados. |
| `UserController` | `GET` | `/api/users/{id}` | Obtiene ficha médica y credenciales de un buzo. |
| `UserController` | `PUT` | `/api/users/{id}` | Actualiza parámetros médicos (edad, IMC, test de esfuerzo). |
| `PlanController` | `GET` | `/api/plans` | Lista todos los planes de inmersión. |
| `PlanController` | `GET` | `/api/plans/{id}` | Obtiene el detalle de un plan específico. |
| `PlanController` | `POST` | `/api/plans` | Registra un nuevo plan de inmersión. |
| `PlanController` | `PUT` | `/api/plans/{id}` | Actualiza estado o datos de un plan existente. |
| `ChecklistController` | `GET` | `/api/checklists` | Lista los checklists sincronizados. |
| `ChecklistController` | `POST` | `/api/checklists` | Valida reglas críticas y sincroniza checklist pre/post inmersión. |
| `PostDiveLogController` | `GET` | `/api/post-dive-logs` | Lista las bitácoras post-inmersión registradas. |
| `PostDiveLogController` | `POST` | `/api/post-dive-logs` | Registra bitácora y genera alertas ante velocidades > 24/9 m/min. |
| `AlertController` | `GET` | `/api/alerts` | Lista alertas críticas de seguridad generadas. |
| `AlertController` | `GET` | `/api/alerts/{id}` | Consulta detalle de una alerta específica. |
| `AlertController` | `PUT` | `/api/alerts/{id}/review` | Marca una alerta como revisada por Jefatura (sin eliminarla). |

* **Validación Crítica en Servidor (`SafetyValidationService.java`):**
  * Si un buzo mayor de 45 años carece de test de esfuerzo hiperbárico vigente, el servidor rechaza la petición con código **`HTTP 422 Unprocessable Entity`** y genera automáticamente un registro inborrable en `safety_alerts`.
  * Si un equipo crítico (`MALETA_AIRE`, `FILTROS_COMPRESOR`, `ALETAS`, `DISPOSITIVO_CENSUS`, `COMPRESOR`, `BUZO_EMERGENCIA`) está evaluado como `RECHAZADO` o sin fotografía de línea base, se bloquea la sincronización.
* **Documentación Interactiva (Swagger UI / OpenAPI 3.0):**
  * Acceso local: **`http://localhost:8080/swagger-ui.html`**
  * Acceso en red Wi-Fi / Hotspot desde teléfono físico: **`http://<IP_NOTEBOOK>:8080/swagger-ui.html`**

---

## 7. Estructuración del Proyecto y Paquetes

```text
AquaCheck/
│
├── backend-springboot/              # MICROSERVICIO REST (SPRING BOOT 3 + JAVA 17)
│   ├── pom.xml                     # Dependencias: Web, JPA, H2, Validation, Springdoc OpenAPI
│   └── src/main/java/com/aquacheck/backend/
│       ├── controller/             # Endpoints REST (Auth, Plan, Checklist, PostDive, Alert)
│       ├── service/                # SafetyValidationService (Reglas DIRECTEMAR en servidor)
│       ├── model/                  # Entidades JPA (User, Plan, Checklist, PostDiveLog, Alert)
│       ├── repository/             # Repositorios Spring Data JPA
│       ├── dto/                    # Objetos de transferencia y sincronización
│       └── config/                 # OpenApiConfig (Swagger UI) y DataInitializer (Semillas)
│
└── app/src/main/java/com/example/aquacheck/  # CLIENTE ANDROID NATIVO (KOTLIN + COMPOSE)
    │
    ├── MainActivity.kt              # Single-Activity; inicializa repositorios y AppNavigation
    │
    ├── data/
    │   ├── preferences/            # SessionPreferences (Jetpack DataStore)
    │   └── sync/                   # SyncEntityStatus (PENDING, SYNCED, FAILED)
    │
    ├── model/                       # CAPA DE DATOS, DOMINIO Y RED
    │   ├── domain/                 # SafetyTrafficLightEngine, PostDiveTelemetryValidator
    │   ├── network/                # RetrofitClient, AquaCheckApiService, ExternalMarineWeatherApi
    │   ├── local/
    │   │   ├── AquaCheckDatabase.kt# Room DB SQLite, TypeConverters y Singleton Thread-Safe
    │   │   ├── dao/                # DAOs reactivos (Checklist, Plan, User, PostDive, Alert)
    │   │   └── entities/           # Entidades Room y Enums de Dominio con extensiones
    │   └── repository/
    │       └── AquaCheckRepository.kt # SSOT; orquesta Room, DAOs y siembra inicial
    │
    ├── worker/                      # TRABAJOS EN SEGUNDO PLANO
    │   └── SyncWorker.kt           # CoroutineWorker para sincronización asíncrona con Retrofit
    │
    ├── viewmodel/                   # CAPA DE NEGOCIO Y ESTADO (MVVM + STATEFLOW)
    │   ├── AuthViewModel.kt        # Login institucional y persistencia DataStore
    │   ├── ChecklistViewModel.kt   # Borrador de respuestas, semáforo reactivo y firmas
    │   ├── DashboardViewModel.kt   # Métricas operativas y telemetría marina externa
    │   ├── HistoryViewModel.kt     # Filtrado reactivo combinado (combine) y auditoría
    │   ├── HrViewModel.kt          # Módulo RRHH y configuración de parámetros dinámicos
    │   ├── PlannerViewModel.kt     # PlanFormState y validación de reglas de plan
    │   ├── PostDiveViewModel.kt    # Bitácora post-inmersión y alertas 24/9 m/min
    │   ├── ProfileViewModel.kt     # Credenciales marítimas del usuario
    │   └── ReportsViewModel.kt     # Gráficos y ranking de fallas
    │
    ├── view/                        # CAPA DE PRESENTACIÓN (JETPACK COMPOSE MATERIAL 3)
    │   ├── navigation/AppNavigation.kt # Grafo de navegación, Scaffold adaptativo y RBAC
    │   ├── components/             # Componentes reutilizables transversales DRY
    │   └── screens/                # Pantallas y submódulos SRP
    │
    └── ui/theme/                    # DESIGN SYSTEM Y ESTILOS
        ├── Color.kt                # Paleta dual WCAG AA (Modo Sol y Modo Bodega)
        ├── Theme.kt                # AquaCheckTheme y tokens aquaColors
        └── Type.kt                 # Jerarquía tipográfica Material Design 3
```

---

## 8. Catálogo Detallado de Clases y Módulos Creados

### 🗄️ Entidades de Dominio (`model/local/entities/`)
* **`User.kt`:** Modela al trabajador acuícola. Incluye el enum `UserRole` (`BUZO`, `BUZO_DE_EMERGENCIA`, `SUPERVISOR`, `JEFE_DE_CENTRO`, `PREVENCIONISTA`), `ProfileCategory` y las funciones de extensión de dominio (`isDiver()`, `isAdminOrSupervisor()`, `displayName()`).
* **`ImmersionPlan.kt`:** Define la faena de buceo. Contiene campos como `location`, `workType`, `duration`, `scheduledDate`, `supervisorId`, `diverIds` (String CSV), `standbyDiverId`, y los enums `ImmersionLevel` e `ImmersionStatus`.
* **`Template.kt` & `TemplateItem.kt`:** Plantillas de seguridad y sus parámetros individuales con niveles de importancia `ImportanceLevel` (`CRITICO_BLOQUEANTE`, `ALERTA_AMARILLA`, `INFORMATIVO`) y tipo de equipo `CriticalEquipmentType`.
* **`ChecklistRecord.kt`:** Registro inmutable de certificación de faena con auditoría forense, tipo de chequeo (`PRE`/`POST`), firmas digitales del supervisor y dotación, y la aceptación de responsabilidad.
* **`ChecklistAnswer.kt`:** Respuesta individual a un ítem con estado `AnswerStatus` (`APROBADO`, `RECHAZADO`, `OBSERVACION`), justificación escrita, URI de fotografía de línea base y metadatos forenses.
* **`PostDiveLog.kt`:** Bitácora de descompresión con profundidad, tiempo de fondo, velocidad de descenso y velocidad de ascenso.
* **`SafetyAlert.kt`:** Registro inmutable de alertas críticas y altas generado ante violaciones de velocidad o parámetros médicos.

### 🔌 Persistencia y Repositorio (`model/local/` & `model/repository/`)
* **`AquaCheckDatabase.kt`:** Clase abstracta de Room con versión de esquema controlada (`fallbackToDestructiveMigration()`), conversores bidireccionales `@TypeConverters` y companion object thread-safe `getInstance()`.
* **DAOs (`*Dao.kt`):** Interfaces con métodos corrutinados. Consultas de lectura retornan `Flow<List<T>>` para emisión reactiva; inserciones y actualizaciones utilizan `suspend fun`.
* **`AquaCheckRepository.kt`:** Única fuente de verdad. Centraliza el acceso a los DAOs e inserta datos semilla de prueba coherentes con relaciones válidas (`populateInitialData()`) si la base de datos está vacía.

### 🧠 Capa de Negocio (`viewmodel/`)
* **`PlannerViewModel.kt`:** Administra el estado inmutable `PlanFormState`. Su método `validateForm(): Boolean` procesa las 8 reglas normativas de DIRECTEMAR sin tocar la UI.
* **`ChecklistViewModel.kt`:** Mantiene `answers: StateFlow<Map<Int, DraftAnswer>>`. Utiliza la función inline `updateDraft()` para mutaciones atómicas, integra el motor del semáforo reactivo y conecta la firma digital automática con la sesión activa.
* **`HistoryViewModel.kt`:** Implementa el operador reactivo `combine` uniendo 4 flujos en memoria con RBAC para buzos. Controla la carga asíncrona del modal de auditoría forense (`selectEntryForDetail()`).
* **`DashboardViewModel.kt`:** Expone flujos filtrados de inmersiones y telemetría oceanográfica en vivo de Open-Meteo.
* **`PostDiveViewModel.kt`:** Evalúa parámetros de descompresión mediante `PostDiveTelemetryValidator` y persiste alertas inborrables en `SafetyAlertDao`.
* **`HrViewModel.kt`:** Gestiona la creación de parámetros dinámicos y la actualización de perfiles médicos de buzos.
* **`AuthViewModel.kt`:** Gestiona login institucional con credenciales reales y persistencia de sesión segura en DataStore.

---

## 9. Recursos Nativos del Dispositivo (Hardware y Sistema Operativo)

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

1. **Cámara Nativa (`TakePicturePreview`):** Ubicada en [`ChecklistScreen.kt`](app/src/main/java/com/example/aquacheck/view/screens/ChecklistScreen.kt). Delega la captura a la app del sistema mediante un Intent implícito y retorna directamente un `Bitmap` en memoria sin dependencias pesadas.
2. **Selector Multimedia Seguro (`PickVisualMedia`):** Ubicado en [`ChecklistScreen.kt`](app/src/main/java/com/example/aquacheck/view/screens/ChecklistScreen.kt). Implementa el estándar moderno de privacidad de Google sin requerir permisos peligrosos de almacenamiento.
3. **Calendario y Reloj Nativos Material 3 (`DatePickerDialog` & `TimePicker`):** Ubicados en [`PlannerComponents.kt`](app/src/main/java/com/example/aquacheck/view/screens/PlannerComponents.kt). Formateo en UTC con `SimpleDateFormat` garantizando compatibilidad total con APIs anteriores.

---

## 10. Suite Exhaustiva de Pruebas (>90% Cobertura) y Compose UI Test

La robustez del sistema está acreditada mediante **90 pruebas automatizadas** (85 unitarias Android + 5 pruebas de servicio Spring Boot) sin fallos:

```
┌────────────────────────────────────────────────────────────────────────────────────────┐
│                     REPORTE CONSOLIDADO DE PRUEBAS UNITARIAS Y COBERTURA                │
├───────────────────────────────────┬───────────────┬─────────────────┬──────────────────┤
│ Módulo / Capa                     │ Pruebas Green │ Cobertura Instr.│ Cobertura Ramas  │
├───────────────────────────────────┼───────────────┼─────────────────┼──────────────────┤
│ com.example.aquacheck.viewmodel   │ 56 tests      │ 90%             │ 69%              │
│ com.example.aquacheck.model.repo  │ 4 tests       │ 93%             │ 75%              │
│ com.example.aquacheck.model.domain│ 15 tests      │ 90%             │ 83%              │
│ com.example.aquacheck.model.local │ 8 tests       │ 81%             │ -                │
│ com.example.aquacheck.data.sync   │ 2 tests       │ -               │ -                │
│ backend-springboot (Service Tests)│ 5 tests       │ 100% pass       │ -                │
├───────────────────────────────────┼───────────────┼─────────────────┼──────────────────┤
│ TOTAL CONSOLIDADO                 │ 90 tests OK   │ ≥ 90% Lógica    │ 0 Fallos (100%)  │
└───────────────────────────────────┴───────────────┴─────────────────┴──────────────────┘
```

* **Pruebas de UI Instrumentadas (`ChecklistCriticalBlockUiTest.kt`):**
  * Implementadas con `createComposeRule()`.
  * Simulan la pulsación de **«Rechazado»** en un ítem crítico y verifican mediante aserciones de Compose que se visualiza `"SEMÁFORO: INMERSIÓN BLOQUEADA"` y el botón de certificación queda deshabilitado (`assertIsNotEnabled()`).
* **Reporte HTML de JaCoCo:**
  * Generable localmente con: `./gradlew createDebugUnitTestCoverageReport`.
  * Visualizable en: `app/build/reports/coverage/test/debug/index.html`.

---

## 11. Firma Digital Segura de APK y Seguridad en Git

Siguiendo las mejores prácticas de la industria y la rúbrica de seguridad:
* **Exclusión en Git (`.gitignore`):**
  ```gitignore
  # Keystore and signing files
  *.jks
  *.keystore
  keystore.properties
  ```
* **Plantilla de Firma (`keystore.properties.template`):** Archivo de ejemplo versionado para configurar `STORE_FILE`, `STORE_PASSWORD`, `KEY_ALIAS` y `KEY_PASSWORD`.
* **Carga Dinámica en `app/build.gradle.kts`:** Si el archivo local existe, se inyecta en `signingConfigs.release`; en su defecto, la compilación de desarrollo y CI continúa sin errores.

---

## 12. Instrucciones de Instalación, Despliegue y Pruebas

### Requisitos del Sistema
* **Android Studio:** Ladybug (2024.2.1) o superior.
* **JDK:** Java Development Kit 17 (configurado en `JAVA_HOME`).
* **Android SDK:** Compile SDK 37 / Min SDK 24 / Target SDK 37.
* **Dispositivo de Pruebas:** Emulador con Android 8.0 (API 26) o superior, o dispositivo físico con depuración USB habilitada.

### 1. Iniciar el Backend Spring Boot 3
```bash
cd backend-springboot
./mvnw clean spring-boot:run
# El microservicio iniciará en http://localhost:8080
# Swagger UI disponible en http://localhost:8080/swagger-ui.html
```

### 2. Ejecutar Pruebas Unitarias y Cobertura Android
```bash
# Ejecutar todas las 58 pruebas unitarias
./gradlew testDebugUnitTest

# Generar reporte de cobertura JaCoCo HTML
./gradlew createDebugUnitTestCoverageReport
```

### 3. Compilar APKs de Android
```bash
# Compilar APK Debug de desarrollo
./gradlew assembleDebug

# Compilar APK Release optimizado y firmado
./gradlew assembleRelease
```

> Los APK generados se ubicarán en `app/build/outputs/apk/debug/app-debug.apk` y `app/build/outputs/apk/release/app-release.apk` (firmado con tu `keystore.properties` local).

### 4. Instalar la APK Release en el Teléfono Android y Conectar al Backend
1. **Transferir el APK:** Copia `app/build/outputs/apk/release/app-release.apk` al teléfono físico (mediante cable USB, Google Drive o descarga directa).
2. **Habilitar instalación:** En el teléfono, abre el archivo `.apk` y, si Android lo solicita, autoriza **"Instalar aplicaciones desconocidas"** para el explorador de archivos o navegador utilizado.
3. **Completar instalación:** Pulsa **Instalar** y abre **AquaCheck**.
4. **Conectar por red Wi-Fi / Hotspot:**
   * Conecta el teléfono y el notebook donde corre Spring Boot a la misma red Wi-Fi (o al Hotspot del teléfono).
   * En la pantalla de Login de AquaCheck, toca el ícono de configuración (**⚙️**) arriba a la derecha e ingresa la IP local de tu notebook (por ejemplo, `192.168.43.100`).
   * Pulsa **Guardar**: la app persistirá la URL en DataStore y quedará lista para sincronizar en vivo con Spring Boot y Swagger.

---

## 13. Licencia y Derechos

Proyecto desarrollado con fines académicos y de vinculación con el medio (VcM) para la asignatura **DSY1105** en **Duoc UC**. Propiedad intelectual del equipo de desarrollo **CriticalCode 4** bajo colaboración técnica con problemáticas operativas de **AquaChile / DIRECTEMAR**.
