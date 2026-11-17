package com.example.aquacheck.model.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Suite de pruebas unitarias para el validador telemétrico [PostDiveTelemetryValidator].
 *
 * Verifica el cumplimiento riguroso de los límites de velocidad de descompresión
 * establecidos por DIRECTEMAR (Máximo 24 m/min en descenso y 9 m/min en ascenso).
 */
class PostDiveTelemetryValidatorTest {

    private lateinit var validator: PostDiveTelemetryValidator

    @Before
    fun setUp() {
        validator = PostDiveTelemetryValidator()
    }

    @Test
    fun `cuando velocidades y parametros estan dentro de norma el resultado es CONFORME`() {
        val result = validator.validateTelemetry(
            depthMeters = 25.0,
            bottomTimeMinutes = 40,
            descentSpeedMMin = 18.0, // <= 24.0
            ascentSpeedMMin = 8.0   // <= 9.0
        )

        assertTrue(result.isValid)
        assertFalse(result.hasDescentViolation)
        assertFalse(result.hasAscentViolation)
        assertEquals("NORMAL", result.alertSeverity)
        assertTrue(result.violations.isEmpty())
    }

    @Test
    fun `cuando velocidad de ascenso supera 9 m por minuto se detecta VIOLACION CRITICA`() {
        val result = validator.validateTelemetry(
            depthMeters = 30.0,
            bottomTimeMinutes = 45,
            descentSpeedMMin = 16.0,
            ascentSpeedMMin = 13.5 // Infracción crítica (> 9.0)
        )

        assertFalse(result.isValid)
        assertTrue(result.hasAscentViolation)
        assertFalse(result.hasDescentViolation)
        assertEquals("CRITICA", result.alertSeverity)
        assertTrue(result.violations.any { it.contains("VIOLACIÓN CRÍTICA DE ASCENSO") })
    }

    @Test
    fun `cuando velocidad de descenso supera 24 m por minuto se detecta ADVERTENCIA DE DESCENSO`() {
        val result = validator.validateTelemetry(
            depthMeters = 22.0,
            bottomTimeMinutes = 30,
            descentSpeedMMin = 26.5, // Infracción (> 24.0)
            ascentSpeedMMin = 7.5
        )

        assertFalse(result.isValid)
        assertFalse(result.hasAscentViolation)
        assertTrue(result.hasDescentViolation)
        assertEquals("ALTA", result.alertSeverity)
        assertTrue(result.violations.any { it.contains("ADVERTENCIA DE DESCENSO RÁPIDO") })
    }

    @Test
    fun `cuando ocurren ambas violaciones la severidad resultante es CRITICA`() {
        val result = validator.validateTelemetry(
            depthMeters = 35.0,
            bottomTimeMinutes = 50,
            descentSpeedMMin = 28.0,
            ascentSpeedMMin = 14.0
        )

        assertFalse(result.isValid)
        assertTrue(result.hasDescentViolation)
        assertTrue(result.hasAscentViolation)
        assertEquals("CRITICA", result.alertSeverity)
        assertEquals(2, result.violations.size)
    }

    @Test
    fun `cuando profundidad es menor o igual a cero se detecta inconsistencia`() {
        val result = validator.validateTelemetry(
            depthMeters = 0.0,
            bottomTimeMinutes = 30,
            descentSpeedMMin = 10.0,
            ascentSpeedMMin = 6.0
        )

        assertFalse(result.isValid)
        assertTrue(result.violations.any { it.contains("profundidad máxima debe ser superior a 0") })
    }

    @Test
    fun `cuando profundidad excede 50 metros se requiere protocolo de saturacion`() {
        val result = validator.validateTelemetry(
            depthMeters = 54.0,
            bottomTimeMinutes = 20,
            descentSpeedMMin = 15.0,
            ascentSpeedMMin = 7.0
        )

        assertFalse(result.isValid)
        assertTrue(result.violations.any { it.contains("protocolo de saturación") })
    }
}
