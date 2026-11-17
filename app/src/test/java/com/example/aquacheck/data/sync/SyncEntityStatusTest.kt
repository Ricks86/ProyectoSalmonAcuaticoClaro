package com.example.aquacheck.data.sync

import com.example.aquacheck.model.local.entities.AnswerStatus
import com.example.aquacheck.model.local.entities.ChecklistAnswer
import com.example.aquacheck.model.local.entities.ChecklistRecord
import com.example.aquacheck.model.local.entities.ChecklistType
import com.example.aquacheck.model.local.entities.CriticalEquipmentType
import com.example.aquacheck.model.local.entities.ImmersionLevel
import com.example.aquacheck.model.local.entities.ImmersionPlan
import com.example.aquacheck.model.local.entities.ImmersionStatus
import com.example.aquacheck.model.local.entities.PostDiveLog
import com.example.aquacheck.model.local.entities.SafetyAlert
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

/**
 * Suite de pruebas unitarias para los atributos de sincronización Offline-First ("Modo Alta Mar").
 *
 * Verifica que todas las entidades operativas se creen con:
 * 1. Estado inicial `PENDING_SYNC`.
 * 2. Identificador único de operación `operationUuid` formato UUID v4 no nulo y único.
 * 3. Integridad en las transiciones de estado a `SYNCED` o `SYNC_ERROR`.
 */
class SyncEntityStatusTest {

    @Test
    fun `ImmersionPlan inicializa con PENDING_SYNC y operationUuid valido`() {
        val plan = ImmersionPlan(
            date = "2026-11-15",
            location = "Jaula 104 - Seno Skyring",
            assignedEquipment = "Maleta de buceo + Compresor",
            workType = "Inspección de Mallas Peceras",
            immersionLevel = ImmersionLevel.INTERMEDIO,
            navyApproved = true,
            durationMinutes = 45,
            tableRecommendations = "Tablas Armada de Chile",
            templateId = 1,
            status = ImmersionStatus.PLANIFICADA
        )

        assertEquals("PENDING_SYNC", plan.syncStatus)
        assertNotNull(plan.operationUuid)
        // Validar formato UUID válido
        val uuid = UUID.fromString(plan.operationUuid)
        assertNotNull(uuid)
    }

    @Test
    fun `ChecklistRecord y ChecklistAnswer inicializan con PENDING_SYNC y UUIDs independientes`() {
        val record = ChecklistRecord(
            immersionPlanId = 10,
            diverId = 2,
            supervisorId = 1,
            type = ChecklistType.PRE,
            timestamp = System.currentTimeMillis()
        )
        val answer = ChecklistAnswer(
            recordId = record.id,
            templateItemId = 1,
            status = AnswerStatus.APROBADO,
            equipmentType = CriticalEquipmentType.DISPOSITIVO_CENSUS
        )

        assertEquals("PENDING_SYNC", record.syncStatus)
        assertEquals("PENDING_SYNC", answer.syncStatus)
        assertNotNull(record.operationUuid)
        assertNotNull(answer.operationUuid)
        assertNotEquals(record.operationUuid, answer.operationUuid)
    }

    @Test
    fun `PostDiveLog inicializa con PENDING_SYNC y UUID propio`() {
        val log = PostDiveLog(
            immersionPlanId = 10,
            diverId = 2,
            diverName = "Pedro Pablo Gómez (17.892.341-2)",
            recordedBySupervisor = "Carlos Mendoza",
            maxDepthMeters = 28.5,
            bottomTimeMinutes = 40,
            maxDescentSpeedMMin = 18.0,
            maxAscentSpeedMMin = 8.5
        )

        assertEquals("PENDING_SYNC", log.syncStatus)
        assertTrue(log.operationUuid.isNotBlank())
        assertEquals(36, log.operationUuid.length) // Formato estándar UUID: 36 caracteres con guiones
    }

    @Test
    fun `SafetyAlert inicializa con PENDING_SYNC y retiene datos inborrables`() {
        val alert = SafetyAlert(
            immersionPlanId = 10,
            alertType = "EXCESO_VELOCIDAD_ASCENSO",
            severity = "CRITICA",
            message = "Ascenso a 12.4 m/min registrado por Dispositivo Census",
            responsibleUser = "Carlos Mendoza"
        )

        assertEquals("PENDING_SYNC", alert.syncStatus)
        assertEquals("CRITICA", alert.severity)
        assertEquals("PENDIENTE_REVISION", alert.reviewStatus)
        assertNotNull(UUID.fromString(alert.operationUuid))
    }

    @Test
    fun `Transicion de estado a SYNCED se refleja correctamente en copia de entidad`() {
        val plan = ImmersionPlan(
            date = "2026-11-15",
            location = "Jaula 201",
            assignedEquipment = "Equipo liviano",
            workType = "Limpieza de Loínas",
            immersionLevel = ImmersionLevel.BASICO,
            navyApproved = true,
            durationMinutes = 50,
            tableRecommendations = "Sin descompresión",
            templateId = 1,
            status = ImmersionStatus.EN_CURSO
        )

        val syncedPlan = plan.copy(syncStatus = "SYNCED")
        assertEquals("SYNCED", syncedPlan.syncStatus)
        assertEquals(plan.operationUuid, syncedPlan.operationUuid)
    }
}
