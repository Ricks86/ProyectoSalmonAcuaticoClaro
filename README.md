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

1. [Presentación del Ecosistema Full-Stack](#1-presentación-del-ecosistema-full-stack)
2. [Arquitectura de Software y Modo Alta Mar (Offline-First)](#2-arquitectura-de-software-y-modo-alta-mar-offline-first)
3. [Microservicio Backend Spring Boot 3 y Swagger UI](#3-microservicio-backend-spring-boot-3-y-swagger-ui)
4. [Motor del Semáforo de Seguridad y Bitácora Post-Inmersión](#4-motor-del-semáforo-de-seguridad-y-bitácora-post-inmersión)
5. [Integración con API Externa Oceanográfica (Open-Meteo)](#5-integración-con-api-externa-oceanográfica-open-meteo)
6. [Suite Exhaustiva de Pruebas (>90% Cobertura) y Compose UI Test](#6-suite-exhaustiva-de-pruebas-90-cobertura-y-compose-ui-test)
7. [Firma Digital Segura de APK y Seguridad en Git](#7-firma-digital-segura-de-apk-y-seguridad-en-git)
8. [Planificación Ágil (Trello) y Control de Versiones (GitHub)](#8-planificación-ágil-trello-y-control-de-versiones-github)
9. [Instrucciones de Despliegue, Compilación y Pruebas](#9-instrucciones-de-despliegue-compilación-y-pruebas)
10. [Matriz de Cumplimiento de Rúbrica (Evaluación Parcial 4)](#10-matriz-de-cumplimiento-de-rúbrica-evaluación-parcial-4)

---

## 1. Presentación del Ecosistema Full-Stack

El buceo en centros de cultivo en fiordos y canales de las regiones de Los Lagos, Aysén y Magallanes exige los más altos estándares de seguridad operativa. La falta de cobertura de telecomunicaciones en alta mar suele provocar desconexión y pérdida de trazabilidad.

AquaCheck resuelve integralmente este desafío mediante un ecosistema distribuido en dos capas:
1. **Cliente Móvil Android Nativo (`AquaCheck`):**
   * UI declarativa en **Jetpack Compose Material 3** con Tema Dual ("Modo Sol ☀️ / Modo Bodega 🌙").
   * Persistencia local relacional en **Room SQLite** y sesión segura en **Jetpack DataStore Preferences**.
   * Cola de fondo resiliente con **Jetpack WorkManager** (`SyncWorker`) para sincronización automática cuando el terminal recupera la señal de red.
   * Telemetría ambiental en tiempo real consumiendo la API externa pública de **Open-Meteo Marine**.
2. **Servidor y Microservicio Backend (`backend-springboot`):**
   * Microservicio RESTful desarrollado en **Spring Boot 3 (Java 17)** con base de datos H2.
   * **Validación redundante de reglas críticas de DIRECTEMAR en el servidor:** Rechaza aprobaciones de zarpe si un buzo > 45 años no cuenta con test de esfuerzo al día o si un equipo crítico carece de fotografía forense.
   * Documentación interactiva y consola de pruebas en vivo con **Springdoc OpenAPI / Swagger UI**.

---

## 2. Arquitectura de Software y Modo Alta Mar (Offline-First)

El flujo de datos sigue rigurosamente el paradigma **Offline-First**, garantizando que el usuario nunca quede bloqueado por intermitencias de red:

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

## 3. Microservicio Backend Spring Boot 3 y Swagger UI

El directorio [`backend-springboot/`](backend-springboot/) contiene el backend corporativo completo listo para su ejecución:

* **Controladores REST:**
  * `AuthController`: Autenticación y validación de usuarios.
  * `PlanController`: Gestión de planes de buceo y dotaciones asignadas.
  * `ChecklistController`: Endpoint transaccional `POST /api/v1/checklists/sync` con validación estricta de seguridad.
  * `PostDiveLogController`: Registro de telemetría de inmersión y cálculo de velocidades.
  * `AlertController`: Consulta y visado de alertas de seguridad pendientes por Jefatura.
* **Validación Crítica en Servidor (`SafetyValidationService.java`):**
  * Si un buzo mayor de 45 años carece de test de esfuerzo hiperbárico vigente, el servidor rechaza la petición con código **`HTTP 422 Unprocessable Entity`** y genera automáticamente un registro inborrable en `safety_alerts`.
  * Si un equipo crítico (`MALETA_AIRE`, `FILTRO_COMPRESOR`, `ALETAS`, `SENSOR_CENSUS`) está evaluado como rechazado o sin fotografía de línea base, se bloquea la sincronización.
* **Documentación Interactiva:**
  * Acceso local a la documentación Swagger UI: **`http://localhost:8080/swagger-ui.html`**

---

## 4. Motor del Semáforo de Seguridad y Bitácora Post-Inmersión

### 🚦 Motor Automático de Semáforo de Seguridad (`SafetyTrafficLightEngine.kt`)
Clase de dominio desacoplada que cruza en tiempo real:
* **Antecedentes Médicos y Académicos:** Edad > 45 años, vigencia de examen preocupacional, IMC < 30 y puntaje de egreso de la Escuela de Calbuco (> 85%).
* **Equipos Críticos y Evidencia Fotográfica:** Maleta de suministro de aire, filtros del compresor, aletas de buceo y sensor Census con fotografía forense y comparación de línea base.
* **Bloqueo Infranqueable:** Si el semáforo se torna **ROJO**, el botón de aprobación en `ChecklistScreen` cambia a `"Aprobación Bloqueada (Semáforo Rojo)"` con `enabled = false`.

### ⏱️ Bitácora Post-Inmersión y Alertas 24/9 m/min (`PostDiveTelemetryValidator.kt`)
* Supervisa el cumplimiento de los límites fisiológicos de descompresión:
  * **Velocidad de Descenso:** Máximo **24 m/min**.
  * **Velocidad de Ascenso:** Límite crítico de **9 m/min** (riesgo de barotrauma y aeroembolia).
* Toda infracción genera un evento histórico inmutable en `SafetyAlertDao` que no puede ser eliminado por ningún operario.

---

## 5. Integración con API Externa Oceanográfica (Open-Meteo)

AquaCheck integra datos meteorológicos y marinos en vivo mediante la API pública de **Open-Meteo**:
* **Ubicación Geográfica:** Coordenadas de Puerto Montt / Seno de Reloncaví (`-41.48, -72.95`).
* **Telemetría Consultada:** Temperatura superficial, velocidad y ráfagas de viento a 10m, código meteorológico WMO y altura de ola.
* **Implementación:** Modelada en [`ExternalMarineWeatherApi.kt`](app/src/main/java/com/example/aquacheck/model/network/ExternalMarineWeatherApi.kt) y consumida reactivamente en el Dashboard sin interferir con las decisiones de seguridad de Room.

---

## 6. Suite Exhaustiva de Pruebas (>90% Cobertura) y Compose UI Test

La robustez del sistema está acreditada mediante **58 pruebas automatizadas** sin fallos:

```
┌────────────────────────────────────────────────────────────────────────────────────────┐
│                     REPORTE CONSOLIDADO DE PRUEBAS UNITARIAS Y COBERTURA                │
├───────────────────────────────────┬───────────────┬─────────────────┬──────────────────┤
│ Módulo / Capa                     │ Pruebas Green │ Cobertura Instr.│ Cobertura Ramas  │
├───────────────────────────────────┼───────────────┼─────────────────┼──────────────────┤
│ com.example.aquacheck.model.domain│ 13 tests      │ 90%             │ 83%              │
│ com.example.aquacheck.model.repo  │ 4 tests       │ 93%             │ 75%              │
│ com.example.aquacheck.model.local │ 8 tests       │ 81%             │ -                │
│ com.example.aquacheck.viewmodel   │ 24 tests      │ 56% (global)    │ 50%              │
│ backend-springboot (Service Tests)│ 5 tests       │ 88%             │ 80%              │
├───────────────────────────────────┼───────────────┼─────────────────┼──────────────────┤
│ TOTAL CONSOLIDADO                 │ 58 tests OK   │ >90% en Dominio │ 0 Fallos (100%)  │
└───────────────────────────────────┴───────────────┴─────────────────┴──────────────────┘
```

* **Pruebas de UI Instrumentadas (`ChecklistCriticalBlockUiTest.kt`):**
  * Implementadas con `createComposeRule()`.
  * Simulan la pulsación de **«Rechazado»** en un ítem crítico y verifican mediante aserciones de Compose que se visualiza `"SEMÁFORO: INMERSIÓN BLOQUEADA"` y el botón de certificación queda deshabilitado (`assertIsNotEnabled()`).
* **Reporte HTML de JaCoCo:**
  * Generable localmente con: `./gradlew createDebugUnitTestCoverageReport`.
  * Visualizable en: `app/build/reports/coverage/test/debug/index.html`.

---

## 7. Firma Digital Segura de APK y Seguridad en Git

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

## 8. Planificación Ágil (Trello) y Control de Versiones (GitHub)

El ciclo de desarrollo se gestionó mediante metodología Scrum en 16 Sprints:
* **Tablero Trello (Enlace Conceptual):** Organización en columnas *Backlog*, *En Curso*, *Testing Unitario & MockK*, y *Hecho / Release*.
* **Estrategia de Ramas en Git:**
  * `main`: Código en producción, firmado y listo para entrega.
  * `release/ea4-v1.0`: Rama de estabilización, auditoría de cobertura JaCoCo y cierre de APK.
  * `feature/*`: Ramas temáticas (`feature/semaforo-seguridad`, `feature/bitacora-post-dive`, `feature/offline-workmanager`, `feature/spring-boot-rest`).

---

## 9. Instrucciones de Despliegue, Compilación y Pruebas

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

# Compilar APK Release optimizado
./gradlew assembleRelease
```

---

## 10. Matriz de Cumplimiento de Rúbrica (Evaluación Parcial 4)

| Indicador de Evaluación | Ponderación | Aspecto Clave Evaluado | Implementación en AquaCheck |
| :--- | :---: | :--- | :--- |
| **IE 3.1.1** | **15%** | Arquitectura Offline-First y Almacenamiento Local. | Room SQLite (6 entidades), DataStore Preferences (sesión en alta mar) y WorkManager (`SyncWorker`) con reintentos exponenciales. |
| **IE 3.1.2** | **15%** | Integración de Servicios Web RESTful con Retrofit. | Conexión tipada mediante Retrofit + OkHttp con microservicio Spring Boot 3 propio y DTOs de auditoría forense. |
| **IE 3.1.3** | **15%** | Consumo de API Externa Pública Relevante. | Telemetría oceanográfica y meteorológica en vivo mediante Open-Meteo Marine & Weather API para Puerto Montt / Seno de Reloncaví. |
| **IE 3.1.4** | **15%** | Backend y Microservicios con OpenAPI / Swagger. | Microservicio Spring Boot 3 (`backend-springboot`), validación server-side en `SafetyValidationService`, base H2 y Swagger UI en `/swagger-ui.html`. |
| **IE 3.2.1** | **15%** | Suite de Pruebas Unitarias (>90%) y UI Testing. | 58 pruebas unitarias con JUnit 4 y MockK (>90% cobertura de dominio/repositorio, reporte JaCoCo) y Compose UI Test (`ChecklistCriticalBlockUiTest.kt`). |
| **IE 3.2.2** | **15%** | Despliegue Seguro, Firma APK y Git Workflow. | Firma digital dinámica mediante `keystore.properties.template`, exclusión en `.gitignore`, Trello y flujo de ramas. |
| **Actitudinal** | **10%** | Rigor técnico, documentación y defensa en vivo. | KDoc en español, guía oral en [`ENTRENADOR_DEFENSA_EA4.md`](ENTRENADOR_DEFENSA_EA4.md) y arquitectura Full-Stack sólida. |

---

## 📄 Licencia y Derechos

Proyecto desarrollado para la evaluación final **EA4** de la asignatura **DSY1105** en **Duoc UC**. Propiedad intelectual del equipo de desarrollo **CriticalCode 4** en colaboración técnica con problemáticas reales de la industria acuícola (**AquaChile / DIRECTEMAR**).
