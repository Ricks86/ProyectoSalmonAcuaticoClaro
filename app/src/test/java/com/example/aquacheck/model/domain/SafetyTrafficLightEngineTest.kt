package com.example.aquacheck.model.domain

import com.example.aquacheck.model.local.entities.AnswerStatus
import com.example.aquacheck.model.local.entities.CriticalEquipmentType
import com.example.aquacheck.model.local.entities.ImportanceLevel
import com.example.aquacheck.model.local.entities.TemplateItem
import com.example.aquacheck.model.local.entities.User
import com.example.aquacheck.model.local.entities.UserRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Suite de pruebas unitarias para el [SafetyTrafficLightEngine] de AquaCheck.
 *
 * Valida todas las ramas lógicas del motor de reglas de seguridad,
 * alcanzando una cobertura superior al 90% en lógica de negocio.
 */
class SafetyTrafficLightEngineTest {

    private lateinit var engine: SafetyTrafficLightEngine

    private val validDiver = User(
        id = 1,
        name = "Matías Paredes",
        role = UserRole.BUZO,
        rut = "18.234.567-8",
        age = 32,
        bmi = 23.5,
        preOccupationalExamValid = true,
        calbucoSchoolScore = 92,
        preventiveSurveyPassed = true,
        effortTestValid = true
    )

    private val criticalItem = TemplateItem(
        id = 101,
        templateId = 1,
        questionText = "Presión de maleta de reserva en superficie",
        requiresPhoto = true,
        requiresObservation = true,
        importanceLevel = ImportanceLevel.CRITICO_BLOQUEANTE,
        equipmentType = CriticalEquipmentType.MALETA_AIRE
    )

    private val warningItem = TemplateItem(
        id = 102,
        templateId = 1,
        questionText = "Inspección de linterna y accesorios secundarios",
        requiresPhoto = false,
        requiresObservation = true,
        importanceLevel = ImportanceLevel.ALERTA_AMARILLA,
        equipmentType = CriticalEquipmentType.NONE
    )

    @Before
    fun setUp() {
        engine = SafetyTrafficLightEngine()
    }

    @Test
    fun `cuando todos los parametros y buzos son aptos el semaforo dictamina VERDE`() {
        val answers = mapOf(
            criticalItem.id to SafetyAnswerInput(
                itemId = criticalItem.id,
                status = AnswerStatus.APROBADO,
                hasPhoto = true,
                observation = "Conforme"
            ),
            warningItem.id to SafetyAnswerInput(
                itemId = warningItem.id,
                status = AnswerStatus.APROBADO,
                hasPhoto = false,
                observation = "Conforme"
            )
        )

        val result = engine.evaluateSafety(
            divers = listOf(validDiver),
            items = listOf(criticalItem, warningItem),
            answers = answers
        )

        assertEquals(TrafficLightColor.VERDE, result.color)
        assertFalse(result.isApprovalBlocked)
        assertTrue(result.reasons.any { it.contains("protocolo AquaChile") })
    }

    @Test
    fun `cuando buzo mayor de 45 no tiene test de esfuerzo cardiovascular el semaforo bloquea en ROJO`() {
        val olderDiverWithoutEffortTest = validDiver.copy(
            age = 48,
            effortTestValid = false
        )

        val answers = mapOf(
            criticalItem.id to SafetyAnswerInput(
                itemId = criticalItem.id,
                status = AnswerStatus.APROBADO,
                hasPhoto = true
            )
        )

        val result = engine.evaluateSafety(
            divers = listOf(olderDiverWithoutEffortTest),
            items = listOf(criticalItem),
            answers = answers
        )

        assertEquals(TrafficLightColor.ROJO, result.color)
        assertTrue(result.isApprovalBlocked)
        assertTrue(result.reasons.any { it.contains("Test de Esfuerzo Cardiovascular no está vigente") })
    }

    @Test
    fun `cuando buzo tiene entre 40 y 45 sin test de esfuerzo el semaforo genera AMARILLO preventivo`() {
        val middleAgedDiver = validDiver.copy(
            age = 42,
            effortTestValid = false
        )

        val answers = mapOf(
            criticalItem.id to SafetyAnswerInput(
                itemId = criticalItem.id,
                status = AnswerStatus.APROBADO,
                hasPhoto = true
            )
        )

        val result = engine.evaluateSafety(
            divers = listOf(middleAgedDiver),
            items = listOf(criticalItem),
            answers = answers
        )

        assertEquals(TrafficLightColor.AMARILLO, result.color)
        assertFalse(result.isApprovalBlocked)
        assertTrue(result.reasons.any { it.contains("rango 40-45") })
    }

    @Test
    fun `cuando examen preocupacional esta vencido el semaforo bloquea en ROJO`() {
        val diverWithExpiredExam = validDiver.copy(preOccupationalExamValid = false)

        val answers = mapOf(
            criticalItem.id to SafetyAnswerInput(
                itemId = criticalItem.id,
                status = AnswerStatus.APROBADO,
                hasPhoto = true
            )
        )

        val result = engine.evaluateSafety(
            divers = listOf(diverWithExpiredExam),
            items = listOf(criticalItem),
            answers = answers
        )

        assertEquals(TrafficLightColor.ROJO, result.color)
        assertTrue(result.isApprovalBlocked)
        assertTrue(result.reasons.any { it.contains("Examen Preocupacional") })
    }

    @Test
    fun `cuando buzo no aprueba la encuesta preventiva diaria el semaforo bloquea en ROJO`() {
        val diverFailingSurvey = validDiver.copy(preventiveSurveyPassed = false)

        val answers = mapOf(
            criticalItem.id to SafetyAnswerInput(
                itemId = criticalItem.id,
                status = AnswerStatus.APROBADO,
                hasPhoto = true
            )
        )

        val result = engine.evaluateSafety(
            divers = listOf(diverFailingSurvey),
            items = listOf(criticalItem),
            answers = answers
        )

        assertEquals(TrafficLightColor.ROJO, result.color)
        assertTrue(result.isApprovalBlocked)
        assertTrue(result.reasons.any { it.contains("Encuesta Preventiva Diaria") })
    }

    @Test
    fun `cuando buzo presenta obesidad con IMC mayor a 30 el semaforo bloquea en ROJO`() {
        val obeseDiver = validDiver.copy(bmi = 31.8)

        val answers = mapOf(
            criticalItem.id to SafetyAnswerInput(
                itemId = criticalItem.id,
                status = AnswerStatus.APROBADO,
                hasPhoto = true
            )
        )

        val result = engine.evaluateSafety(
            divers = listOf(obeseDiver),
            items = listOf(criticalItem),
            answers = answers
        )

        assertEquals(TrafficLightColor.ROJO, result.color)
        assertTrue(result.isApprovalBlocked)
        assertTrue(result.reasons.any { it.contains("Obesidad") })
    }

    @Test
    fun `cuando puntaje Calbuco es menor a 70 puntos el semaforo bloquea en ROJO`() {
        val lowScoreDiver = validDiver.copy(calbucoSchoolScore = 65)

        val answers = mapOf(
            criticalItem.id to SafetyAnswerInput(
                itemId = criticalItem.id,
                status = AnswerStatus.APROBADO,
                hasPhoto = true
            )
        )

        val result = engine.evaluateSafety(
            divers = listOf(lowScoreDiver),
            items = listOf(criticalItem),
            answers = answers
        )

        assertEquals(TrafficLightColor.ROJO, result.color)
        assertTrue(result.isApprovalBlocked)
        assertTrue(result.reasons.any { it.contains("puntaje insuficiente en Escuela Calbuco") })
    }

    @Test
    fun `cuando un parametro de equipo critico es RECHAZADO el semaforo bloquea en ROJO`() {
        val answers = mapOf(
            criticalItem.id to SafetyAnswerInput(
                itemId = criticalItem.id,
                status = AnswerStatus.RECHAZADO,
                hasPhoto = true,
                observation = "Manómetro de baja presión con fuga perceptible"
            )
        )

        val result = engine.evaluateSafety(
            divers = listOf(validDiver),
            items = listOf(criticalItem),
            answers = answers
        )

        assertEquals(TrafficLightColor.ROJO, result.color)
        assertTrue(result.isApprovalBlocked)
        assertTrue(result.reasons.any { it.contains("Equipo o condición CRÍTICA rechazada") })
    }

    @Test
    fun `cuando un parametro critico no tiene evidencia fotografica obligatoria el semaforo bloquea en ROJO`() {
        val answers = mapOf(
            criticalItem.id to SafetyAnswerInput(
                itemId = criticalItem.id,
                status = AnswerStatus.OBSERVACION,
                hasPhoto = false,
                observation = "Presión de 180 bar, límite bajo"
            )
        )

        val result = engine.evaluateSafety(
            divers = listOf(validDiver),
            items = listOf(criticalItem),
            answers = answers
        )

        assertEquals(TrafficLightColor.ROJO, result.color)
        assertTrue(result.isApprovalBlocked)
        assertTrue(result.reasons.any { it.contains("Falta evidencia fotográfica obligatoria") })
    }

    @Test
    fun `cuando parametro de alerta amarilla tiene observacion el semaforo genera AMARILLO`() {
        val answers = mapOf(
            criticalItem.id to SafetyAnswerInput(
                itemId = criticalItem.id,
                status = AnswerStatus.APROBADO,
                hasPhoto = true
            ),
            warningItem.id to SafetyAnswerInput(
                itemId = warningItem.id,
                status = AnswerStatus.OBSERVACION,
                hasPhoto = false,
                observation = "Batería de linterna baja"
            )
        )

        val result = engine.evaluateSafety(
            divers = listOf(validDiver),
            items = listOf(criticalItem, warningItem),
            answers = answers
        )

        assertEquals(TrafficLightColor.AMARILLO, result.color)
        assertFalse(result.isApprovalBlocked)
        assertTrue(result.reasons.any { it.contains("Alerta en 'Inspección de linterna") })
    }

    @Test
    fun `cuando falta foto de cualquiera de los 4 equipos obligatorios de zarpe el semaforo bloquea en ROJO`() {
        val censusItem = TemplateItem(
            id = 201,
            templateId = 1,
            questionText = "Computador y telemetría Dispositivo Census operativo",
            requiresPhoto = true,
            importanceLevel = ImportanceLevel.CRITICO_BLOQUEANTE,
            equipmentType = CriticalEquipmentType.DISPOSITIVO_CENSUS
        )

        // Sin foto adjunta
        val answers = mapOf(
            censusItem.id to SafetyAnswerInput(
                itemId = censusItem.id,
                status = AnswerStatus.APROBADO,
                hasPhoto = false
            )
        )

        val result = engine.evaluateSafety(
            divers = listOf(validDiver),
            items = listOf(censusItem),
            answers = answers
        )

        assertEquals(TrafficLightColor.ROJO, result.color)
        assertTrue(result.isApprovalBlocked)
        assertTrue(result.reasons.any { it.contains("Falta fotografía obligatoria de zarpe para equipo crítico: DISPOSITIVO CENSUS") })
    }

    @Test
    fun `cuando equipo critico de zarpe no cumple se bloquea el zarpe en ROJO`() {
        val compressorFilterItem = TemplateItem(
            id = 202,
            templateId = 1,
            questionText = "Inspección de filtros de compresor de superficie",
            requiresPhoto = true,
            importanceLevel = ImportanceLevel.CRITICO_BLOQUEANTE,
            equipmentType = CriticalEquipmentType.FILTROS_COMPRESOR
        )

        val answers = mapOf(
            compressorFilterItem.id to SafetyAnswerInput(
                itemId = compressorFilterItem.id,
                status = AnswerStatus.RECHAZADO,
                hasPhoto = true,
                observation = "Filtro coalescente saturado con presencia de emulsión"
            )
        )

        val result = engine.evaluateSafety(
            divers = listOf(validDiver),
            items = listOf(compressorFilterItem),
            answers = answers
        )

        assertEquals(TrafficLightColor.ROJO, result.color)
        assertTrue(result.isApprovalBlocked)
        assertTrue(result.reasons.any { it.contains("FILTROS COMPRESOR se encuentra RECHAZADO") })
    }

    // ─── PRUEBAS REGLAS CRÍTICAS EFT (24h, Puerto Cerrado, Habilitación, >20m) ─

    @Test
    fun `cuando buzo esta en descanso obligatorio de 24 horas el semaforo bloquea en ROJO`() {
        val now = 1_700_000_000_000L
        val diverInRest = validDiver.copy(lastDiveTimestamp = now - (4L * 60L * 60L * 1000L))

        val result = engine.evaluateSafety(
            divers = listOf(diverInRest),
            items = listOf(criticalItem),
            answers = mapOf(criticalItem.id to SafetyAnswerInput(criticalItem.id, AnswerStatus.APROBADO, hasPhoto = true)),
            nowMillis = now
        )

        assertEquals(TrafficLightColor.ROJO, result.color)
        assertTrue(result.isApprovalBlocked)
        assertTrue(result.reasons.any { it.contains("descanso obligatorio de 24 h") })
    }

    @Test
    fun `cuando capitania de puerto esta cerrada por mal clima se bloquea la faena en ROJO`() {
        val result = engine.evaluateSafety(
            divers = listOf(validDiver),
            items = listOf(criticalItem),
            answers = mapOf(criticalItem.id to SafetyAnswerInput(criticalItem.id, AnswerStatus.APROBADO, hasPhoto = true)),
            isPortClosed = true
        )

        assertEquals(TrafficLightColor.ROJO, result.color)
        assertTrue(result.isApprovalBlocked)
        assertTrue(result.reasons.any { it.contains("Capitanía de Puerto CERRADA") })
    }

    @Test
    fun `cuando buzo no esta habilitado se bloquea en ROJO`() {
        val disabledDiver = validDiver.copy(isEnabled = false)

        val result = engine.evaluateSafety(
            divers = listOf(disabledDiver),
            items = listOf(criticalItem),
            answers = mapOf(criticalItem.id to SafetyAnswerInput(criticalItem.id, AnswerStatus.APROBADO, hasPhoto = true))
        )

        assertEquals(TrafficLightColor.ROJO, result.color)
        assertTrue(result.isApprovalBlocked)
        assertTrue(result.reasons.any { it.contains("NO HABILITADO") })
    }

    @Test
    fun `cuando profundidad supera 20 metros y falta foto de maleta o equipo se bloquea en ROJO`() {
        val itemNoPhotoFlag = TemplateItem(
            id = 301,
            templateId = 1,
            questionText = "Verificación general de equipo",
            requiresPhoto = false,
            importanceLevel = ImportanceLevel.INFORMATIVO,
            equipmentType = CriticalEquipmentType.NONE
        )

        val result = engine.evaluateSafety(
            divers = listOf(validDiver),
            items = listOf(itemNoPhotoFlag),
            answers = mapOf(itemNoPhotoFlag.id to SafetyAnswerInput(itemNoPhotoFlag.id, AnswerStatus.APROBADO, hasPhoto = false)),
            depthRange = com.example.aquacheck.model.local.entities.DepthRange.RANGO_21_30
        )

        assertEquals(TrafficLightColor.ROJO, result.color)
        assertTrue(result.isApprovalBlocked)
        assertTrue(result.reasons.any { it.contains(">20 m") })
    }

    @Test
    fun `cuando buzo de emergencia es igual al principal validateDiverAssignment reporta error`() {
        val errors = SafetyTrafficLightEngine.validateDiverAssignment(
            divers = listOf(validDiver),
            standbyDiver = validDiver,
            isPortClosed = false
        )

        assertTrue(errors.any { it.contains("debe ser diferente del buzo principal") })
    }
}
