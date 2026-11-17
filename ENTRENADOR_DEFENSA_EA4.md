# 🎯 AquaCheck — Entrenador de Defensa Oral y Modificación en Vivo (EA4 Full-Stack)

Guía estratégica integral para la **Evaluación Parcial 4 (EA4)** de la asignatura **DSY1105 - Desarrollo de Aplicaciones Móviles (Duoc UC)**.  
Este documento proporciona el guion de demostración paso a paso y las recetas exactas de modificación en vivo en menos de 3 minutos.

---

## 🧭 1. Guion de Demostración Paso a Paso (Demostración de 7 a 10 Minutos)

Sigue esta secuencia exacta durante la exposición para impresionar a la comisión y cubrir todos los indicadores de rúbrica:

```
┌────────────────────────────────────────────────────────────────────────────────────────┐
│                        SECUENCIA MAESTRA DE DEMOSTRACIÓN EA4                           │
├─────────────┬──────────────────────────────────────────┬───────────────────────────────┤
│ Fase        │ Acción en Vivo / Pantalla                 │ Argumento Técnico Clave       │
├─────────────┼──────────────────────────────────────────┼───────────────────────────────┤
│ 1. Seguridad│ Pre-Chequeo con buzo no apto             │ Motor de Semáforo en ROJO y   │
│             │ o equipo crítico sin foto                │ botón de certificar bloqueado │
├─────────────┼──────────────────────────────────────────┼───────────────────────────────┤
│ 2. Telemetría│ Bitácora Post-Inmersión con velocidad   │ Alerta inborrable 24/9 m/min  │
│             │ de ascenso > 9 m/min o descenso > 24     │ en Room y SafetyAlertDao      │
├─────────────┼──────────────────────────────────────────┼───────────────────────────────┤
│ 3. Offline  │ Activar "Modo Alta Mar" (Desconexión),   │ Persistencia DataStore/Room,  │
│    First    │ guardar faena, reconectar y ver Sync     │ WorkManager y SyncWorker      │
├─────────────┼──────────────────────────────────────────┼───────────────────────────────┤
│ 4. Backend  │ Abrir Swagger UI (localhost:8080)        │ Spring Boot 3, validación     │
│    REST     │ y probar endpoint de sincronización      │ server-side y HTTP 422        │
└─────────────┴──────────────────────────────────────────┴───────────────────────────────┘
```

---

### Paso 1: Motor del Semáforo de Seguridad (Bloqueo Pre-Chequeo)
1. **Acción:** En la app, inicia sesión como Supervisor (`carlos.mendoza@aquachile.cl` / `password123`) o selecciona el perfil en el selector rápido.
2. **Navegación:** Ve al módulo de **Planificador**, selecciona una faena planificada e ingresa al **Pre-Chequeo**.
3. **Demostración del Bloqueo:**
   - En un ítem crítico bloqueante (ej. *Maleta de suministro de aire* o *Filtro de compresor*), selecciona **«Rechazado»**.
   - Observa inmediatamente en la parte superior el banner rojo: **`SEMÁFORO: INMERSIÓN BLOQUEADA`** con la justificación técnica automática de DIRECTEMAR.
   - Desplázate al final de la pantalla: el botón principal dice **`"Aprobación Bloqueada (Semáforo Rojo)"`** y está deshabilitado (`enabled = false`).
4. **Relato Técnico:**
   > *"AquaCheck implementa un motor desacoplado `SafetyTrafficLightEngine` en la capa de dominio. Evalúa reactivamente mediante un StateFlow combinado la dotación médica del buzo (edad, IMC, test de esfuerzo) y la integridad de los equipos críticos. Si se detecta un incumplimiento normativo de DIRECTEMAR, la certificación se bloquea de manera infranqueable a nivel algorítmico."*

---

### Paso 2: Bitácora Post-Inmersión y Alertas Hiperbáricas Inborrables (24/9 m/min)
1. **Acción:** Accede al módulo **Bitácora Post-Inmersión** para una inmersión en curso o finalizada.
2. **Simulación de Infracción:**
   - Ingresa una velocidad de ascenso de **`14.0 m/min`** (o pulsa *«Simular Telemetría Sensor Census»* con valores anómalos).
   - Observa la alerta roja en pantalla: **`¡ALERTA CRÍTICA DE DESCOMPRESIÓN!`** (Superó el umbral máximo legal de 9.0 m/min).
3. **Persistencia e Inmutabilidad:**
   - Guarda el registro de la bitácora.
   - Navega al **Panel de Alertas de Seguridad**: la infracción aparece registrada con severidad `CRÍTICA`, hora exacta, responsable y estado *Pendiente de Revisión*.
4. **Relato Técnico:**
   > *"Bajo las tablas de descompresión de la Armada de Chile, ascender a más de 9 m/min o descender a más de 24 m/min genera riesgos graves de barotrauma pulmonar y enfermedad descompresiva. Nuestro validador de dominio `PostDiveTelemetryValidator` detecta la transgresión y la persiste en `SafetyAlertDao` como un evento inborrable que exige visado obligatorio de Jefatura."*

---

### Paso 3: Arquitectura Offline-First y Sincronización en Alta Mar
1. **Acción:** Ve al menú lateral o Dashboard y activa el switch **`"Modo Alta Mar (Simular Sin Red)"`** (o desactiva la red en el emulador).
2. **Operación Desconectada:**
   - Guarda un checklist o una bitácora.
   - Observa que la app responde con fluidez a 60 FPS sin arrojar errores de red, registrando el estado con `syncStatus = SYNC_PENDING` en Room SQLite.
3. **Reconexión y SyncWorker:**
   - Desactiva el modo alta mar (o reactiva la red).
   - `SyncWorker` (orquestado por `WorkManager` con constraint `NetworkType.CONNECTED`) se despierta automáticamente en segundo plano y despacha los registros pendientes mediante Retrofit hacia el microservicio.
4. **Relato Técnico:**
   > *"Los centros acuícolas en fiordos australes operan habitualmente sin cobertura 4G. La arquitectura Offline-First de AquaCheck garantiza cero pérdida de datos: la sesión se custodia en Jetpack DataStore Preferences, las faenas se graban en Room SQLite y Jetpack WorkManager gestiona la cola de subida con reintentos exponenciales automáticos."*

---

### Paso 4: Backend Spring Boot 3 y Documentación OpenAPI / Swagger
1. **Acción:** En tu navegador web, abre:
   ```
   http://localhost:8080/swagger-ui.html
   ```
2. **Prueba en Vivo del Endpoint:**
   - Despliega el controlador `checklist-controller` y el endpoint `POST /api/v1/checklists/sync`.
   - Haz clic en **Try it out** y ejecuta el JSON de prueba.
   - Muestra cómo el servicio `SafetyValidationService` valida del lado del servidor: si el buzo tiene más de 45 años y su test de esfuerzo es falso, el servidor responde con **`HTTP 422 Unprocessable Entity`** y almacena la auditoría en base de datos.
3. **Relato Técnico:**
   > *"No confiamos únicamente en la validación del cliente móvil. Nuestro backend Spring Boot 3 implementa validación redundante de reglas críticas de DIRECTEMAR en el servidor y documenta toda la API REST de forma interactiva con Springdoc OpenAPI 3.0."*

---

## ⚡ 2. Las 4 Recetas de Modificación en Vivo (Máximo 3 Minutos)

Durante el examen, el docente evaluará tu dominio solicitando un cambio específico en tiempo real. Aquí tienes las 4 recetas preparadas con archivo, línea exacta y código antes/después:

---

### 🍳 Receta 1: Modificación Backend Spring Boot
**Solicitud del profesor:** *"Cambia la regla del servidor para que el semáforo rojo se active cuando el buzo tenga más de 50 años en vez de 45."*

* **Archivo:** `backend-springboot/src/main/java/com/aquacheck/backend/service/SafetyValidationService.java`
* **Línea a buscar:** ~85
* **Código ANTES:**
  ```java
  // ─── REGLA CRÍTICA 1: Buzo > 45 años sin Test de Esfuerzo Hiperbárico ────
  if (diver != null && diver.getAge() > 45 && !diver.isEffortTestValid()) {
  ```
* **Código DESPUÉS:**
  ```java
  // ─── REGLA CRÍTICA 1: Buzo > 50 años sin Test de Esfuerzo Hiperbárico ────
  if (diver != null && diver.getAge() > 50 && !diver.isEffortTestValid()) {
  ```
* **Guion de relato (15 segundos):**
  > *"He modificado la constante de validación en `SafetyValidationService.java` línea 85. Al cambiar el umbral de 45 a 50 años, el microservicio ahora permitirá el zarpe a buzos de 48 años sin test de esfuerzo, aplicando la nueva política de prevención inmediatamente en el endpoint de sincronización."*

---

### 🍳 Receta 2: Modificación Android de Dominio (Telemetría)
**Solicitud del profesor:** *"Modifica el límite máximo de velocidad de ascenso seguro de 9.0 a 10.0 metros por minuto en la app móvil."*

* **Archivo:** `app/src/main/java/com/example/aquacheck/model/domain/PostDiveTelemetryValidator.kt`
* **Línea a buscar:** ~38
* **Código ANTES:**
  ```kotlin
  /** Velocidad máxima crítica de ascenso permitida por tablas de descompresión: 9 metros por minuto. */
  const val MAX_SAFE_ASCENT_SPEED: Double = 9.0
  ```
* **Código DESPUÉS:**
  ```kotlin
  /** Velocidad máxima crítica de ascenso permitida por tablas de descompresión: 10 metros por minuto. */
  const val MAX_SAFE_ASCENT_SPEED: Double = 10.0
  ```
* **Guion de relato (15 segundos):**
  > *"El validador de telemetría es una clase pura de dominio sin dependencias de Android. Al actualizar la constante `MAX_SAFE_ASCENT_SPEED` a 10.0 en el companion object, tanto la interfaz de usuario en `PostDiveViewModel` como las pruebas unitarias de JUnit reevalúan el ascenso con el nuevo margen de tolerancia."*

---

### 🍳 Receta 3: Modificación Retrofit / API Externa
**Solicitud del profesor:** *"Cambia la ubicación oceanográfica consultada por Retrofit para apuntar al centro de cultivo en Castro (Chiloé) en lugar de Puerto Montt."*

* **Archivo:** `app/src/main/java/com/example/aquacheck/model/network/ExternalMarineWeatherApi.kt`
* **Líneas a buscar:** ~57-58
* **Código ANTES:**
  ```kotlin
  @GET("v1/forecast")
  suspend fun getForecast(
      @Query("latitude") latitude: Double = -41.48,
      @Query("longitude") longitude: Double = -72.95,
      @Query("current") currentParams: String = "temperature_2m,wind_speed_10m,weather_code"
  ): Response<OpenMeteoWeatherResponse>
  ```
* **Código DESPUÉS:**
  ```kotlin
  @GET("v1/forecast")
  suspend fun getForecast(
      @Query("latitude") latitude: Double = -42.48, // Coordenadas Castro (Chiloé)
      @Query("longitude") longitude: Double = -73.76,
      @Query("current") currentParams: String = "temperature_2m,wind_speed_10m,weather_code"
  ): Response<OpenMeteoWeatherResponse>
  ```
* **Guion de relato (15 segundos):**
  > *"He actualizado los parámetros por defecto de la anotación `@Query` de Retrofit en `OpenMeteoApiService`. Al sincronizar con la API pública de Open-Meteo, el Dashboard consumirá ahora la altura de ola y viento correspondientes a las coordenadas del centro de Chiloé."*

---

### 🍳 Receta 4: Modificación Jetpack Compose (UI)
**Solicitud del profesor:** *"Agrega un indicador visual o ícono de advertencia de error al diálogo de detalle de historial cuando la faena esté en curso o con observaciones."*

* **Archivo:** `app/src/main/java/com/example/aquacheck/view/screens/HistoryComponents.kt`
* **Líneas a buscar:** ~331-335
* **Código ANTES:**
  ```kotlin
  val (statusText, statusBg, statusColor) = when (plan.status) {
      ImmersionStatus.FINALIZADA  -> Triple("FINALIZADA", MaterialTheme.aquaColors.successContainer, MaterialTheme.aquaColors.onSuccessContainer)
      ImmersionStatus.EN_CURSO    -> Triple("EN CURSO", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
      ImmersionStatus.PLANIFICADA -> Triple("PLANIFICADA", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
  }
  ```
* **Código DESPUÉS:**
  ```kotlin
  val (statusText, statusBg, statusColor) = when (plan.status) {
      ImmersionStatus.FINALIZADA  -> Triple("FINALIZADA", MaterialTheme.aquaColors.successContainer, MaterialTheme.aquaColors.onSuccessContainer)
      ImmersionStatus.EN_CURSO    -> Triple("⚠️ EN CURSO (AUDITORÍA)", MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.onErrorContainer)
      ImmersionStatus.PLANIFICADA -> Triple("PLANIFICADA", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
  }
  ```
* **Guion de relato (15 segundos):**
  > *"He modificado el mapeo semántico de estados en `HistoryDetailDialog`. Gracias a nuestro Design System con tokens de Material 3, al cambiar el contenedor a `errorContainer` y `onErrorContainer`, Compose actualiza inmediatamente el color y contraste WCAG del badge adaptándose de forma automática al Modo Sol y Modo Bodega."*

---

## 🛡️ 3. Checklist de Seguridad Pre-Defensa
Antes de presentarte a la comisión evaluadora:
- [x] Archivo `.gitignore` verificado: `*.jks`, `*.keystore` y `keystore.properties` están excluidos.
- [x] Plantilla `keystore.properties.template` disponible sin secretos para que el docente pueda compilar.
- [x] Pruebas unitarias al día: `./gradlew testDebugUnitTest` ejecuta las 58 pruebas en verde al 100%.
- [x] Servidor Spring Boot compilado: `./mvnw test` en `backend-springboot/` exitoso.
- [x] Swagger UI accesible en local: `http://localhost:8080/swagger-ui.html`.
