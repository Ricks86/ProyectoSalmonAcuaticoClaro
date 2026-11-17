package com.example.aquacheck.model.domain

/**
 * Resultado de la validación de telemetría de una inmersión concluida.
 *
 * @property isValid `true` si todas las velocidades de descompresión y parámetros respetan los límites normativos.
 * @property hasDescentViolation `true` si la velocidad de descenso superó los 24 m/min.
 * @property hasAscentViolation `true` si la velocidad de ascenso superó los 9 m/min (riesgo crítico de barotrauma y enfermedad descompresiva).
 * @property violations Lista descriptiva de las infracciones técnicas detectadas.
 * @property alertSeverity Nivel de criticidad para notificación ("CRITICA", "ALTA", "NORMAL").
 */
data class TelemetryValidationResult(
    val isValid: Boolean,
    val hasDescentViolation: Boolean,
    val hasAscentViolation: Boolean,
    val violations: List<String>,
    val alertSeverity: String
)

/**
 * Validador de Reglas de Negocio Hiperbáricas y Telemetría Post-Inmersión.
 *
 * Clase de dominio puro (sin dependencias de Android Framework) para permitir
 * cobertura de pruebas unitarias superior al 90%.
 *
 * Implementa las reglas estrictas de seguridad de descompresión exigidas por DIRECTEMAR y AquaChile:
 * 1. Límite de velocidad de descenso: Máximo 24 m/min ([MAX_SAFE_DESCENT_SPEED]).
 * 2. Límite crítico de velocidad de ascenso: Máximo 9 m/min ([MAX_SAFE_ASCENT_SPEED]). Superar este umbral
 *    incrementa drásticamente el riesgo de embolia gaseosa arterial y enfermedad descompresiva aguda.
 */
class PostDiveTelemetryValidator {

    companion object {
        /** Velocidad máxima de descenso segura permitida por directiva acuícola: 24 metros por minuto. */
        const val MAX_SAFE_DESCENT_SPEED: Double = 24.0

        /** Velocidad máxima crítica de ascenso permitida por tablas de descompresión: 9 metros por minuto. */
        const val MAX_SAFE_ASCENT_SPEED: Double = 9.0

        /** Profundidad máxima habitual para buceo con aire en centros de cultivo (metros). */
        const val MAX_STANDARD_DEPTH_METERS: Double = 50.0
    }

    /**
     * Evalúa los parámetros telemétricos ingresados manualmente o sincronizados desde el dispositivo Census.
     *
     * @param depthMeters Profundidad máxima alcanzada en metros.
     * @param bottomTimeMinutes Tiempo de fondo real en minutos.
     * @param descentSpeedMMin Velocidad de descenso en metros por minuto.
     * @param ascentSpeedMMin Velocidad de ascenso en metros por minuto.
     * @return [TelemetryValidationResult] con el veredicto y el desglose de alertas generadas.
     */
    fun validateTelemetry(
        depthMeters: Double,
        bottomTimeMinutes: Int,
        descentSpeedMMin: Double,
        ascentSpeedMMin: Double
    ): TelemetryValidationResult {
        val violations = mutableListOf<String>()
        var hasDescentViolation = false
        var hasAscentViolation = false

        // 1. Verificación de velocidad de ascenso (Prioridad Crítica Vital: Máx 9 m/min)
        if (ascentSpeedMMin > MAX_SAFE_ASCENT_SPEED) {
            hasAscentViolation = true
            val excess = String.format("%.1f", ascentSpeedMMin - MAX_SAFE_ASCENT_SPEED)
            violations.add(
                "VIOLACIÓN CRÍTICA DE ASCENSO: Velocidad registrada de $ascentSpeedMMin m/min supera el límite seguro de $MAX_SAFE_ASCENT_SPEED m/min (+${excess} m/min). Riesgo severo de descompresión."
            )
        }

        // 2. Verificación de velocidad de descenso (Máx 24 m/min)
        if (descentSpeedMMin > MAX_SAFE_DESCENT_SPEED) {
            hasDescentViolation = true
            val excess = String.format("%.1f", descentSpeedMMin - MAX_SAFE_DESCENT_SPEED)
            violations.add(
                "ADVERTENCIA DE DESCENSO RÁPIDO: Velocidad registrada de $descentSpeedMMin m/min supera el límite normativo de $MAX_SAFE_DESCENT_SPEED m/min (+${excess} m/min)."
            )
        }

        // 3. Verificaciones de consistencia operativa
        if (depthMeters <= 0.0) {
            violations.add("La profundidad máxima debe ser superior a 0 metros.")
        } else if (depthMeters > MAX_STANDARD_DEPTH_METERS) {
            violations.add("Inmersión profunda ($depthMeters m) excede la cota estándar de 50 metros. Requiere protocolo de saturación/mezclas.")
        }

        if (bottomTimeMinutes <= 0) {
            violations.add("El tiempo de fondo registrado debe ser mayor a 0 minutos.")
        }

        val isValid = !hasAscentViolation && !hasDescentViolation && violations.isEmpty()
        val severity = when {
            hasAscentViolation -> "CRITICA"
            hasDescentViolation -> "ALTA"
            violations.isNotEmpty() -> "MODERADA"
            else -> "NORMAL"
        }

        return TelemetryValidationResult(
            isValid = isValid,
            hasDescentViolation = hasDescentViolation,
            hasAscentViolation = hasAscentViolation,
            violations = violations,
            alertSeverity = severity
        )
    }
}
