# 🐬 AquaCheck Backend — Guía de Ejecución, Swagger UI y Reglas de Negocio en Servidor

Este microservicio Spring Boot 3 (`backend-springboot`) implementa el backend corporativo de **AquaCheck** para la empresa salmonera **AquaChile**. Gestiona la autenticación institucional, la sincronización de planes de inmersión, el control de zarpe regulatorio (DIRECTEMAR), la bitácora telemétrica post-inmersión y el motor de alertas hiperbáricas inborrables.

---

## 🚀 1. Cómo Iniciar el Servidor (Un Solo Comando)

Desde la raíz del proyecto o dentro del directorio `backend-springboot`:

```bash
cd backend-springboot
./mvnw spring-boot:run
```

*(Si tienes Maven instalado globalmente, también puedes ejecutar `mvn spring-boot:run`).*

El servidor se iniciará en el puerto `8080`:
* **URL Base de la API:** `http://localhost:8080/api/`
* **Swagger UI (Documentación Interactiva):** `http://localhost:8080/swagger-ui.html`
* **Especificación OpenAPI JSON:** `http://localhost:8080/api-docs`
* **Consola H2 Database:** `http://localhost:8080/h2-console`
  * *JDBC URL:* `jdbc:h2:file:./data/aquacheck_db`
  * *User Name:* `sa`
  * *Password:* *(dejar vacío)*

---

## 👥 2. Usuarios y Perfiles Pre-Cargados (DataInitializer)

Al arrancar por primera vez, el servidor inicializa la base de datos con los siguientes usuarios de AquaChile:

| Rol | Nombre | Correo Institucional | Contraseña | Condición Especial / Caso de Prueba |
| :--- | :--- | :--- | :--- | :--- |
| **SUPERVISOR** | Carlos Mendoza | `carlos.mendoza@aquachile.cl` | `admin123` | Matrícula y licencia vigente (42 años) |
| **BUZO** | Pedro Pablo Gómez | `pedro.gomez@aquachile.cl` | `buzo123` | 29 años, Examen médico y Test de esfuerzo vigentes (Apto zarpe) |
| **BUZO** | **Juan Pérez Miranda** | `juan.perez@aquachile.cl` | `buzo123` | **48 años, SIN Test de esfuerzo vigente** ⚠️ *(Caso Crítico de Bloqueo)* |
| **PREVENCIONISTA** | Dr. Roberto Arismendi | `roberto.arismendi@aquachile.cl` | `prev123` | Auditor de seguridad hiperbárica |
| **JEFE_CENTRO** | Claudio Salgado | `claudio.salgado@aquachile.cl` | `jefe123` | Receptor y auditor de alertas inborrables |
| **RECURSOS_HUMANOS** | Mariana Soto | `mariana.soto@aquachile.cl` | `rrhh123` | Administrador de parámetros y personal |

---

## 🛡️ 3. Reglas Críticas Validadas en Servidor (Rúbrica EA4)

### A. Regla Bloqueante de Buzo Mayor de 45 Años (Anexo Técnico A)
Por normativa DIRECTEMAR, todo buzo mayor de 45 años debe contar obligatoriamente con un **Test de Esfuerzo Hiperbárico** vigente.
* Si el cliente intenta autorizar un checklist para el buzo ID `3` (Juan Pérez, 48 años), el servidor **rechaza la petición con HTTP 422 Unprocessable Entity**:
  ```json
  {
    "status": 422,
    "error": "Unprocessable Entity",
    "message": "BLOQUEO DIRECTEMAR EN SERVIDOR: El buzo asignado Juan Pérez Miranda (RUT: 11.223.344-5, Edad: 48 años) NO cuenta con Test de Esfuerzo Hiperbárico vigente..."
  }
  ```
* Además, el servidor genera de forma automática una **Alerta de Seguridad Inborrable** (`BLOQUEO_SEMAFORO_ROJO`, Severidad: `CRITICA`) indicando el supervisor responsable y fecha/hora.

### B. Regla Bloqueante de Equipos Críticos
Si algún equipo de la lista crítica (*Compresor, Buzo de Emergencia, Maleta de aire, Filtros, Aletas, Dispositivo Census*) es marcado como `RECHAZADO` o **carece de fotografía forense obligatoria**, el servidor rechaza con **HTTP 422**.

### C. Regla Telemétrica Post-Inmersión (24 m/min y 9 m/min)
Al recibir una bitácora en `@POST /api/post-dive-logs`:
* Si `maxDescentSpeedMMin > 24.0`: Se genera alerta `EXCESO_VELOCIDAD_DESCENSO` (Severidad `ALTA`).
* Si `maxAscentSpeedMMin > 9.0`: Se genera alerta `EXCESO_VELOCIDAD_ASCENSO` (Severidad `CRITICA` — Riesgo inminente de Enfermedad por Descompresión EDC).
* **Las alertas jamás se pueden eliminar:** No existe endpoint `DELETE /api/alerts`. Solo el Jefe de Centro puede auditarlas con `@PUT /api/alerts/{id}/review`.

---

## 🧪 4. Pruebas Rápidas con `curl` o Swagger UI

### 1. Iniciar Sesión (`POST /api/auth/login`)
```bash
curl -X POST "http://localhost:8080/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "carlos.mendoza@aquachile.cl",
    "password": "admin123"
  }'
```

---

### 2. Demostración del Bloqueo en Servidor (Buzo > 45 años)
Intenta enviar un checklist previo asignado al buzo `3` (Juan Pérez, 48 años):

```bash
curl -X POST "http://localhost:8080/api/checklists" \
  -H "Content-Type: application/json" \
  -d '{
    "immersionPlanId": 2,
    "diverId": 3,
    "supervisorId": 1,
    "type": "PRE",
    "answers": [
      {
        "templateItemId": 1,
        "equipmentType": "MALETA_AIRE",
        "status": "APROBADO",
        "mockImageUri": "content://evidence/foto_maleta.jpg"
      }
    ]
  }'
```
**Resultado esperado:**
* Respuesta: `HTTP 422 Unprocessable Entity`
* Mensaje: `BLOQUEO DIRECTEMAR EN SERVIDOR: El buzo asignado Juan Pérez Miranda... NO cuenta con Test de Esfuerzo...`

---

### 3. Registro de Bitácora con Exceso de Velocidad de Ascenso (> 9 m/min)
```bash
curl -X POST "http://localhost:8080/api/post-dive-logs" \
  -H "Content-Type: application/json" \
  -d '{
    "immersionPlanId": 1,
    "diverId": 2,
    "diverName": "Pedro Pablo Gómez",
    "recordedBySupervisor": "Carlos Mendoza",
    "timestamp": 1731682800000,
    "maxDepthMeters": 32.5,
    "bottomTimeMinutes": 45,
    "maxDescentSpeedMMin": 18.0,
    "maxAscentSpeedMMin": 13.8,
    "dataSource": "DISPOSITIVO_CENSUS"
  }'
```
**Resultado esperado:**
* Retorna `HTTP 201 Created` con `hasSpeedViolation: true`.
* Al consultar `GET /api/alerts`, aparecerá la nueva alerta crítica:
  `"ALERTA HIPERBÁRICA CRÍTICA: Ascenso veloz a 13.8 m/min (Límite normativo: 9.0 m/min)..."`

---

### 4. Auditoría de Alertas por el Jefe de Centro (`PUT /api/alerts/{id}/review`)
```bash
curl -X PUT "http://localhost:8080/api/alerts/1/review" \
  -H "Content-Type: application/json" \
  -d '{
    "reviewedBy": "Claudio Salgado (Jefe de Centro)",
    "reviewStatus": "REVISADA_POR_JEFE_CENTRO"
  }'
```
La alerta queda auditada formalmente, conservando la trazabilidad y fecha/hora sin borrarse.
