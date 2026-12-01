package com.example.aquacheck.model.repository

import com.example.aquacheck.model.local.AquaCheckDatabase
import com.example.aquacheck.model.local.dao.ChecklistAnswerDao
import com.example.aquacheck.model.local.dao.ChecklistRecordDao
import com.example.aquacheck.model.local.dao.ImmersionPlanDao
import com.example.aquacheck.model.local.dao.TemplateDao
import com.example.aquacheck.model.local.dao.TemplateItemDao
import com.example.aquacheck.model.local.dao.UserDao
import com.example.aquacheck.model.local.dao.PostDiveLogDao
import com.example.aquacheck.model.local.dao.SafetyAlertDao
import com.example.aquacheck.model.local.entities.CriticalEquipmentType
import com.example.aquacheck.model.local.entities.PostDiveLog
import com.example.aquacheck.model.local.entities.SafetyAlert
import com.example.aquacheck.model.local.entities.ImmersionLevel
import com.example.aquacheck.model.local.entities.ImmersionPlan
import com.example.aquacheck.model.local.entities.ImmersionStatus
import com.example.aquacheck.model.local.entities.ImportanceLevel
import com.example.aquacheck.model.local.entities.Template
import com.example.aquacheck.model.local.entities.TemplateItem
import com.example.aquacheck.model.local.entities.User
import com.example.aquacheck.model.local.entities.UserRole

/**
 * Repositorio central de AquaCheck. Es la única fuente de verdad (Single Source of Truth)
 * para toda la capa de datos de la aplicación.
 *
 * Abstrae la base de datos Room de los ViewModels: ningún ViewModel debe acceder
 * directamente a un DAO. Cualquier operación de lectura o escritura pasa por aquí.
 *
 * Expone los DAOs de forma pública para que los ViewModels puedan suscribirse a sus
 * [kotlinx.coroutines.flow.Flow] directamente (patrón Observer reactivo).
 *
 * @param db La instancia única de [AquaCheckDatabase] inyectada desde [MainActivity].
 */
class AquaCheckRepository(private val db: AquaCheckDatabase) {

    // ─── Exposición de DAOs ───────────────────────────────────────────────────
    val userDao: UserDao                       = db.userDao()
    val templateDao: TemplateDao               = db.templateDao()
    val templateItemDao: TemplateItemDao       = db.templateItemDao()
    val immersionPlanDao: ImmersionPlanDao     = db.immersionPlanDao()
    val checklistRecordDao: ChecklistRecordDao = db.checklistRecordDao()
    val checklistAnswerDao: ChecklistAnswerDao = db.checklistAnswerDao()
    val postDiveLogDao: PostDiveLogDao         = db.postDiveLogDao()
    val safetyAlertDao: SafetyAlertDao         = db.safetyAlertDao()

    // ─── Operaciones de Autenticación y RRHH ───────────────────────────────────

    /** Autentica credenciales reales contra Room SQLite. */
    suspend fun authenticate(email: String, password: String): User? =
        userDao.authenticate(email, password)

    /** Actualiza la ficha de un usuario (edad, IMC, vigencias médicas) desde el panel RRHH. */
    suspend fun updateUser(user: User) = userDao.update(user)

    /** Inserta un nuevo parámetro o pregunta de checklist. */
    suspend fun insertTemplateItem(item: TemplateItem) = templateItemDao.insert(item)

    /** Actualiza la configuración de un parámetro de seguridad. */
    suspend fun updateTemplateItem(item: TemplateItem) = templateItemDao.update(item)

    /** Elimina un parámetro de seguridad. */
    suspend fun deleteTemplateItem(item: TemplateItem) = templateItemDao.delete(item)

    // ─── Datos Simulados (Mock Data) ──────────────────────────────────────────

    /**
     * Puebla la base de datos con datos de prueba si aún está vacía.
     *
     * Se ejecuta al iniciar la app (desde [AuthViewModel]). Verifica primero si ya
     * existen usuarios antes de insertar, evitando duplicados en reinicios de la app.
     *
     * Inserta en orden respetando las dependencias de Foreign Key:
     * 1. Usuarios → 2. Plantillas → 3. Ítems de Plantilla → 4. Planes de Inmersión.
     */
    suspend fun populateInitialData() {
        if (userDao.count() == 0) {
            insertMockUsers()
        }

        val templateIds = if (templateDao.count() == 0) {
            insertMockTemplates()
        } else {
            listOf(1, 2)
        }

        if (templateItemDao.count() == 0) {
            insertMockTemplateItems(templateIds)
        }

        if (immersionPlanDao.count() == 0) {
            insertMockImmersionPlans(templateIds)
            insertMockPostDiveAndAlerts()
        }
    }

    /**
     * Inserta los usuarios oficiales de prueba con credenciales reales para el Login
     * y casos diseñados específicamente para el Semáforo de Seguridad.
     */
    private suspend fun insertMockUsers() {
        userDao.insertAll(
            listOf(
                // Buzo 1: Caso Óptimo / Verde (32 años, IMC 23.0, Escuela Calbuco 92)
                User(
                    id                       = 1,
                    name                     = "Carlos Mendoza",
                    role                     = UserRole.BUZO,
                    email                    = "carlos.mendoza@aquachile.cl",
                    password                 = "Aqua2026!",
                    age                      = 32,
                    bmi                      = 23.0,
                    preOccupationalExamValid = true,
                    calbucoSchoolScore       = 92,
                    preventiveSurveyPassed   = true,
                    effortTestValid          = true,
                    centersCsv               = "Centro Melinka, Centro Huito, Centro Quellón",
                    isEnabled                = true,
                    diveSchoolGrade          = "Buzo Comercial — Calbuco (92 pts)"
                ),
                // Buzo de Emergencia: Acreditado y listo en superficie
                User(
                    id                       = 2,
                    name                     = "Roberto Silva",
                    role                     = UserRole.BUZO_DE_EMERGENCIA,
                    email                    = "roberto.silva@aquachile.cl",
                    password                 = "Aqua2026!",
                    age                      = 29,
                    bmi                      = 22.8,
                    preOccupationalExamValid = true,
                    calbucoSchoolScore       = 88,
                    preventiveSurveyPassed   = true,
                    effortTestValid          = true,
                    centersCsv               = "Centro Melinka, Centro Huito",
                    isEnabled                = true,
                    diveSchoolGrade          = "Buzo de Emergencia — Calbuco (88 pts)"
                ),
                // Supervisor de Buceo
                User(
                    id                       = 3,
                    name                     = "María González",
                    role                     = UserRole.SUPERVISOR,
                    email                    = "supervisor@aquachile.cl",
                    password                 = "Aqua2026!",
                    age                      = 41,
                    bmi                      = 24.5,
                    preOccupationalExamValid = true,
                    calbucoSchoolScore       = 95,
                    preventiveSurveyPassed   = true,
                    effortTestValid          = true
                ),
                // Jefe de Centro de Cultivo
                User(
                    id                       = 4,
                    name                     = "Pedro Herrera",
                    role                     = UserRole.JEFE_DE_CENTRO,
                    email                    = "jefe.centro@aquachile.cl",
                    password                 = "Aqua2026!",
                    age                      = 46,
                    bmi                      = 25.1
                ),
                // Prevencionista de Riesgos
                User(
                    id                       = 5,
                    name                     = "Ana Castillo",
                    role                     = UserRole.PREVENCIONISTA,
                    email                    = "prevencionista@aquachile.cl",
                    password                 = "Aqua2026!",
                    age                      = 37,
                    bmi                      = 21.9
                ),
                // Recursos Humanos (Gestión de Parámetros y Fichas de Buzos)
                User(
                    id                       = 6,
                    name                     = "Camila Morales",
                    role                     = UserRole.RECURSOS_HUMANOS,
                    email                    = "rrhh@aquachile.cl",
                    password                 = "Aqua2026!",
                    age                      = 34,
                    bmi                      = 22.1
                ),
                // Buzo 2: Caso Crítico > 45 años sin test de esfuerzo (Dispara Semáforo ROJO en vivo)
                User(
                    id                       = 7,
                    name                     = "Marcelo Castro",
                    role                     = UserRole.BUZO,
                    email                    = "marcelo.castro@aquachile.cl",
                    password                 = "Aqua2026!",
                    age                      = 48,
                    bmi                      = 26.5,
                    preOccupationalExamValid = true,
                    calbucoSchoolScore       = 85,
                    preventiveSurveyPassed   = true,
                    effortTestValid          = false, // ¡Sin test de esfuerzo vigente!
                    centersCsv               = "Centro Huito, Centro Calbuco",
                    isEnabled                = false,
                    diveSchoolGrade          = "Buzo Comercial — Calbuco (85 pts)"
                ),
                // Buzo 3: Caso en descanso obligatorio de 24 horas (inmersión hace 4 horas)
                User(
                    id                       = 8,
                    name                     = "Diego Soto",
                    role                     = UserRole.BUZO,
                    email                    = "diego.soto@aquachile.cl",
                    password                 = "Aqua2026!",
                    age                      = 31,
                    bmi                      = 24.0,
                    preOccupationalExamValid = true,
                    calbucoSchoolScore       = 89,
                    preventiveSurveyPassed   = true,
                    effortTestValid          = true,
                    centersCsv               = "Centro Melinka, Centro Quellón",
                    isEnabled                = true,
                    lastDiveTimestamp        = System.currentTimeMillis() - (4L * 60L * 60L * 1000L),
                    diveSchoolGrade          = "Buzo Especialista — Calbuco (89 pts)"
                )
            )
        )
    }

    /**
     * Crea dos plantillas de checklist representativas de las faenas más comunes en AquaChile.
     * @return Lista con los ids autogenerados de las plantillas, en orden de inserción.
     */
    private suspend fun insertMockTemplates(): List<Int> {
        val idCosecha = templateDao.insert(
            Template(
                title           = "Chequeo Estándar — Cosecha (Pre-Inmersión)",
                difficultyLevel = "Comercial",
                workType        = "Cosecha"
            )
        )
        val idRedes = templateDao.insert(
            Template(
                title           = "Chequeo Mantención de Redes",
                difficultyLevel = "Intermedio",
                workType        = "Mantención de redes"
            )
        )
        return listOf(idCosecha.toInt(), idRedes.toInt())
    }

    /**
     * Inserta los ítems de seguridad para cada plantilla incorporando los equipos críticos
     * exigidos por DIRECTEMAR y niveles de importancia para el motor de semáforo.
     *
     * @param templateIds Los ids de las plantillas creadas en [insertMockTemplates].
     */
    private suspend fun insertMockTemplateItems(templateIds: List<Int>) {
        val idCosecha = templateIds.getOrNull(0) ?: 1
        val idRedes = templateIds.getOrNull(1) ?: 2

        // Ítems para "Chequeo Estándar — Cosecha (Pre-Inmersión)"
        templateItemDao.insertAll(
            listOf(
                // 1. Maleta de suministro de aire (Crítico Bloqueante con Foto Obligatoria)
                TemplateItem(
                    templateId           = idCosecha,
                    questionText         = "¿La maleta de suministro de aire y reguladores tienen presiones nominales verificadas?",
                    requiresPhoto        = true,
                    requiresObservation  = false,
                    importanceLevel      = ImportanceLevel.CRITICO_BLOQUEANTE,
                    equipmentType        = CriticalEquipmentType.MALETA_AIRE
                ),
                // 2. Filtros del compresor (Crítico Bloqueante con Foto Obligatoria)
                TemplateItem(
                    templateId           = idCosecha,
                    questionText         = "¿Los filtros coalescentes del compresor están libres de saturación y purgados?",
                    requiresPhoto        = true,
                    requiresObservation  = false,
                    importanceLevel      = ImportanceLevel.CRITICO_BLOQUEANTE,
                    equipmentType        = CriticalEquipmentType.FILTROS_COMPRESOR
                ),
                // 3. Aletas de buceo (Crítico Bloqueante con Foto Obligatoria)
                TemplateItem(
                    templateId           = idCosecha,
                    questionText         = "¿Las aletas de buceo se encuentran libres de fisuras y con correas de ajuste íntegras?",
                    requiresPhoto        = true,
                    requiresObservation  = false,
                    importanceLevel      = ImportanceLevel.CRITICO_BLOQUEANTE,
                    equipmentType        = CriticalEquipmentType.ALETAS
                ),
                // 4. Dispositivo Census (Crítico Bloqueante con Foto Obligatoria)
                TemplateItem(
                    templateId           = idCosecha,
                    questionText         = "¿El dispositivo Census de telemetría submarina está encendido y sincronizado?",
                    requiresPhoto        = true,
                    requiresObservation  = false,
                    importanceLevel      = ImportanceLevel.CRITICO_BLOQUEANTE,
                    equipmentType        = CriticalEquipmentType.DISPOSITIVO_CENSUS
                ),
                // 5. Estado del Buzo de Emergencia en Standby (Crítico Bloqueante con Foto Obligatoria)
                TemplateItem(
                    templateId           = idCosecha,
                    questionText         = "¿El buzo de emergencia se encuentra 100% equipado y en standby listo en superficie?",
                    requiresPhoto        = true,
                    requiresObservation  = false,
                    importanceLevel      = ImportanceLevel.CRITICO_BLOQUEANTE,
                    equipmentType        = CriticalEquipmentType.BUZO_EMERGENCIA
                ),
                // 6. Comunicaciones (Crítico Bloqueante)
                TemplateItem(
                    templateId           = idCosecha,
                    questionText         = "¿El sistema de comunicaciones umbilical con audio bidireccional funciona nítidamente?",
                    requiresPhoto        = false,
                    requiresObservation  = false,
                    importanceLevel      = ImportanceLevel.CRITICO_BLOQUEANTE,
                    equipmentType        = CriticalEquipmentType.NONE
                ),
                // 7. Tablas de descompresión (Alerta Amarilla)
                TemplateItem(
                    templateId           = idCosecha,
                    questionText         = "¿Se ha verificado la tabla de descompresión y tiempo límite de fondo para la profundidad?",
                    requiresPhoto        = false,
                    requiresObservation  = false,
                    importanceLevel      = ImportanceLevel.ALERTA_AMARILLA,
                    equipmentType        = CriticalEquipmentType.NONE
                ),
                // 8. Estado del cordón umbilical (Informativo)
                TemplateItem(
                    templateId           = idCosecha,
                    questionText         = "¿El cordón umbilical de seguridad está libre de enredos y sujeto firmemente al pontón?",
                    requiresPhoto        = false,
                    requiresObservation  = false,
                    importanceLevel      = ImportanceLevel.INFORMATIVO,
                    equipmentType        = CriticalEquipmentType.NONE
                ),
                // 9. Condiciones de entorno y señalización (EFT)
                TemplateItem(
                    templateId           = idCosecha,
                    questionText         = "¿Las condiciones de entorno (corriente/oleaje) y señalización marítima (bandera Alfa) están conformes?",
                    requiresPhoto        = false,
                    requiresObservation  = true,
                    importanceLevel      = ImportanceLevel.CRITICO_BLOQUEANTE,
                    equipmentType        = CriticalEquipmentType.NONE
                ),
                // 10. Oxígeno de emergencia (EFT)
                TemplateItem(
                    templateId           = idCosecha,
                    questionText         = "¿El equipo de oxígeno medicinal de emergencia cuenta con carga completa y mascarilla operativa?",
                    requiresPhoto        = false,
                    requiresObservation  = true,
                    importanceLevel      = ImportanceLevel.CRITICO_BLOQUEANTE,
                    equipmentType        = CriticalEquipmentType.NONE
                )
            )
        )

        // Ítems para "Chequeo Mantención de Redes"
        templateItemDao.insertAll(
            listOf(
                TemplateItem(
                    templateId           = idRedes,
                    questionText         = "¿El equipo de iluminación subacuática principal y de respaldo funciona correctamente?",
                    requiresPhoto        = true,
                    importanceLevel      = ImportanceLevel.CRITICO_BLOQUEANTE,
                    equipmentType        = CriticalEquipmentType.NONE
                ),
                TemplateItem(
                    templateId           = idRedes,
                    questionText         = "¿El cuchillo de buceo de acero inoxidable está accesible y afilado?",
                    requiresPhoto        = false,
                    importanceLevel      = ImportanceLevel.CRITICO_BLOQUEANTE,
                    equipmentType        = CriticalEquipmentType.NONE
                ),
                TemplateItem(
                    templateId           = idRedes,
                    questionText         = "¿El buzo completó el briefing de seguridad previo al descenso con el supervisor?",
                    requiresPhoto        = false,
                    importanceLevel      = ImportanceLevel.ALERTA_AMARILLA,
                    equipmentType        = CriticalEquipmentType.NONE
                ),
                TemplateItem(
                    templateId           = idRedes,
                    questionText         = "¿El equipo de rescate en superficie está desplegado y con botiquín hiperbárico disponible?",
                    requiresPhoto        = false,
                    importanceLevel      = ImportanceLevel.CRITICO_BLOQUEANTE,
                    equipmentType        = CriticalEquipmentType.BUZO_EMERGENCIA
                )
            )
        )
    }

    /**
     * Crea tres planes de inmersión de prueba en distintos estados del ciclo de vida,
     * permitiendo visualizar el dashboard con datos reales desde el primer arranque.
     *
     * @param templateIds Los ids de las plantillas, usados como FK en los planes.
     */
    private suspend fun insertMockImmersionPlans(templateIds: List<Int>) {
        val idCosecha = templateIds.getOrNull(0) ?: 1
        val idRedes = templateIds.getOrNull(1) ?: 2

        immersionPlanDao.insertAll(
            listOf(
                ImmersionPlan(
                    date                 = "2026-11-12",
                    location             = "Jaula 104 — Centro Melinka",
                    assignedEquipment    = "DESCO Modelo X + Maleta Aire Bauer + Census",
                    workType             = "Cosecha",
                    immersionLevel       = ImmersionLevel.COMERCIAL,
                    navyApproved         = true,
                    durationMinutes      = 45,
                    tableRecommendations = "Tabla US Navy Rev.7 — NDL 30min a 30m",
                    templateId           = idCosecha,
                    status               = ImmersionStatus.PLANIFICADA,
                    supervisorId         = 3,
                    diverIds             = "1", // Buzo 1: Carlos Mendoza (Verde)
                    standbyDiverId       = 2,
                    centerName           = "Centro Melinka",
                    depthRange           = com.example.aquacheck.model.local.entities.DepthRange.RANGO_21_30,
                    finalResult          = com.example.aquacheck.model.local.entities.FaenaResult.PENDIENTE
                ),
                ImmersionPlan(
                    date                 = "2026-11-11",
                    location             = "Jaula 12 — Centro Huito",
                    assignedEquipment    = "DESCO Modelo Y + Compresor Yanmar",
                    workType             = "Mantención de redes",
                    immersionLevel       = ImmersionLevel.INTERMEDIO,
                    navyApproved         = true,
                    durationMinutes      = 60,
                    tableRecommendations = "Tabla NOAA — NDL 40min a 20m",
                    templateId           = idRedes,
                    status               = ImmersionStatus.EN_CURSO,
                    supervisorId         = 3,
                    diverIds             = "7", // Buzo 2: Marcelo Castro (Crítico >45)
                    standbyDiverId       = 2,
                    centerName           = "Centro Huito",
                    depthRange           = com.example.aquacheck.model.local.entities.DepthRange.RANGO_11_20,
                    finalResult          = com.example.aquacheck.model.local.entities.FaenaResult.BLOQUEADA
                ),
                ImmersionPlan(
                    date                 = "2026-11-10",
                    location             = "Jaula 5 — Sector C",
                    assignedEquipment    = "DESCO Modelo X + Compresor Honda GX200",
                    workType             = "Cosecha",
                    immersionLevel       = ImmersionLevel.COMERCIAL,
                    navyApproved         = true,
                    durationMinutes      = 75,
                    tableRecommendations = "Tabla US Navy Rev.7 — NDL 25min a 33m",
                    templateId           = idCosecha,
                    status               = ImmersionStatus.FINALIZADA,
                    supervisorId         = 3,
                    diverIds             = "1",
                    standbyDiverId       = 2,
                    centerName           = "Centro Quellón",
                    depthRange           = com.example.aquacheck.model.local.entities.DepthRange.RANGO_31_40,
                    finalResult          = com.example.aquacheck.model.local.entities.FaenaResult.APROBADA_PARA_REVISION
                )
            )
        )
    }

    /**
     * Siembra registros demostrativos de Bitácora Post-Inmersión y Alertas Hiperbáricas
     * para verificar en vivo el comportamiento de los límites 24/9 m/min y la trazabilidad inborrable.
     */
    private suspend fun insertMockPostDiveAndAlerts() {
        // Bitácora de la inmersión finalizada (Plan 3 - Cosecha Jaula 5)
        postDiveLogDao.insert(
            PostDiveLog(
                id                   = 1,
                immersionPlanId      = 3,
                diverId              = 1,
                diverName            = "Carlos Mendoza (RUT: 16.421.905-2)",
                recordedBySupervisor = "Juan Pérez (Supervisor de Buceo)",
                timestamp            = System.currentTimeMillis() - 86400000L, // Ayer
                maxDepthMeters       = 28.5,
                bottomTimeMinutes    = 35,
                maxDescentSpeedMMin  = 18.2, // Seguro (< 24)
                maxAscentSpeedMMin   = 12.4, // VIOLACIÓN (> 9 m/min)
                dataSource           = "DISPOSITIVO_CENSUS",
                observations         = "Ascenso rápido registrado por computador Census en los últimos 10 metros.",
                hasSpeedViolation    = true
            )
        )

        // Alerta inborrable notificada automáticamente al Jefe de Centro
        safetyAlertDao.insert(
            SafetyAlert(
                id                  = 1,
                immersionPlanId     = 3,
                alertType           = "EXCESO_VELOCIDAD_ASCENSO",
                severity            = "CRITICA",
                message             = "Velocidad de ascenso registrada de 12.4 m/min superó el límite crítico de 9.0 m/min (+3.4 m/min). Buzo: Carlos Mendoza en Jaula 5.",
                createdAtTimestamp  = System.currentTimeMillis() - 86350000L,
                responsibleUser     = "Juan Pérez (Supervisor de Buceo)",
                reviewStatus        = "PENDIENTE_REVISION"
            )
        )
    }
}
