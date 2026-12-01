package com.example.aquacheck.model.domain

import com.example.aquacheck.model.local.entities.AnswerStatus
import com.example.aquacheck.model.local.entities.DepthRange
import com.example.aquacheck.model.local.entities.FaenaResult
import com.example.aquacheck.model.local.entities.ImportanceLevel
import com.example.aquacheck.model.local.entities.TemplateItem
import com.example.aquacheck.model.local.entities.User
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Color resultante del análisis del Semáforo de Seguridad de AquaCheck.
 */
enum class TrafficLightColor {
    /** Inmersión segura; todos los chequeos médicos y técnicos cumplen con los estándares. */
    VERDE,

    /** Advertencias no bloqueantes detectadas; requiere supervisión preventiva o aclaración en bitácora. */
    AMARILLO,

    /** Condición insegura crítica; bloqueo automático de la certificación y descenso. */
    ROJO
}

/**
 * Representación desacoplada de la respuesta ingresada por el supervisor para un ítem del checklist.
 * Permite ejecutar las reglas de negocio del semáforo sin depender de clases de UI o de Android Framework.
 *
 * @property itemId Identificador único del ítem de plantilla evaluado.
 * @property status Estado de la respuesta (APROBADO, OBSERVACION, RECHAZADO o null si no se ha respondido).
 * @property hasPhoto Indica si se ha adjuntado evidencia fotográfica válida.
 * @property observation Comentarios u observaciones textuales ingresadas.
 */
data class SafetyAnswerInput(
    val itemId: Int,
    val status: AnswerStatus?,
    val hasPhoto: Boolean,
    val observation: String = ""
)

/**
 * Resultado integral de la evaluación de seguridad previa a la inmersión.
 *
 * @property color Estado general del semáforo ([TrafficLightColor.VERDE], [TrafficLightColor.AMARILLO] o [TrafficLightColor.ROJO]).
 * @property isApprovalBlocked Verdadero si la inmersión no puede ser certificada bajo ninguna circunstancia.
 * @property reasons Lista descriptiva de los motivos técnicos, médicos u operativos que fundamentan la evaluación.
 * @property evaluatedAtTimestamp Marca temporal en milisegundos en la que se generó la evaluación.
 * @property validatorName Nombre del supervisor o responsable que generó la validación.
 */
data class TrafficLightEvaluation(
    val color: TrafficLightColor,
    val isApprovalBlocked: Boolean,
    val reasons: List<String>,
    val evaluatedAtTimestamp: Long = System.currentTimeMillis(),
    val validatorName: String = "Sistema Automático AquaCheck"
) {
    /** Mapea el dictamen del semáforo al estado visible exigido para la faena. */
    fun toFaenaResult(): FaenaResult = when (color) {
        TrafficLightColor.VERDE -> FaenaResult.APROBADA_PARA_REVISION
        TrafficLightColor.AMARILLO -> FaenaResult.OBSERVADA
        TrafficLightColor.ROJO -> FaenaResult.BLOQUEADA
    }
}

/**
 * Motor de Reglas de Negocio para el Semáforo de Seguridad de Faenas de Buceo.
 *
 * Esta clase es de dominio puro (no importa clases de `android.*`) para permitir
 * una cobertura de pruebas unitarias superior al 90% con JUnit y MockK.
 *
 * Cruza en tiempo real:
 * 1. Antecedentes médicos, edad, IMC y certificaciones de la dotación de buzos asignada.
 * 2. Estado de inspección de equipos y parámetros dinámicos clasificados por nivel de criticidad.
 * 3. Cumplimiento de evidencias obligatorias (fotografías y observaciones justificadas).
 */
class SafetyTrafficLightEngine {

    companion object {
        /** Regla de descanso obligatorio tras una inmersión: 24 horas en milisegundos. */
        const val REST_PERIOD_MILLIS: Long = 24L * 60L * 60L * 1000L

        /** Determina si el buzo aún se encuentra dentro del período de descanso de 24 horas. */
        fun isDiverInRestPeriod(
            lastDiveTimestamp: Long?,
            nowMillis: Long = System.currentTimeMillis()
        ): Boolean {
            if (lastDiveTimestamp == null) return false
            val elapsed = nowMillis - lastDiveTimestamp
            return elapsed in 0 until REST_PERIOD_MILLIS
        }

        /** Calcula el timestamp exacto en que el buzo vuelve a estar disponible (+24 h). */
        fun nextAvailableTimestamp(lastDiveTimestamp: Long?): Long? =
            lastDiveTimestamp?.plus(REST_PERIOD_MILLIS)

        /** Formatea la fecha y hora de próxima disponibilidad para mostrar en UI. */
        fun formatNextAvailableDateTime(lastDiveTimestamp: Long?): String {
            val nextTs = nextAvailableTimestamp(lastDiveTimestamp) ?: return "Disponible ahora"
            return SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(nextTs))
        }

        /**
         * Valida las reglas de asignación de buzos antes de planificar una faena:
         * - Puerto abierto (no cerrado por mal clima).
         * - Buzo habilitado, con puntaje de escuela >= 70 y sin descanso de 24h pendiente.
         * - Buzo de emergencia distinto del buzo principal.
         */
        fun validateDiverAssignment(
            divers: List<User>,
            standbyDiver: User?,
            isPortClosed: Boolean = false,
            nowMillis: Long = System.currentTimeMillis()
        ): List<String> {
            val errors = mutableListOf<String>()
            if (isPortClosed) {
                errors.add("Capitanía de Puerto CERRADA por mal clima. No es posible iniciar ni cerrar faenas.")
            }
            for (diver in divers) {
                if (!diver.isEnabled) {
                    errors.add("Buzo ${diver.name} se encuentra NO HABILITADO para inmersión.")
                }
                if (diver.calbucoSchoolScore <= 0) {
                    errors.add("Buzo ${diver.name} no tiene puntaje o grado de escuela de buceo registrado.")
                } else if (diver.calbucoSchoolScore < 70) {
                    errors.add("Buzo ${diver.name} tiene puntaje insuficiente (${diver.calbucoSchoolScore}/100 < 70).")
                }
                if (isDiverInRestPeriod(diver.lastDiveTimestamp, nowMillis)) {
                    val nextAvail = formatNextAvailableDateTime(diver.lastDiveTimestamp)
                    errors.add("Buzo ${diver.name} en descanso obligatorio de 24 h. Próxima disponibilidad: $nextAvail.")
                }
                if (standbyDiver != null && standbyDiver.id == diver.id) {
                    errors.add("El buzo de emergencia (${standbyDiver.name}) debe ser diferente del buzo principal.")
                }
            }
            if (standbyDiver != null) {
                if (!standbyDiver.isEnabled) {
                    errors.add("Buzo de emergencia ${standbyDiver.name} no está habilitado.")
                }
                if (isDiverInRestPeriod(standbyDiver.lastDiveTimestamp, nowMillis)) {
                    val nextAvail = formatNextAvailableDateTime(standbyDiver.lastDiveTimestamp)
                    errors.add("Buzo de emergencia ${standbyDiver.name} en descanso de 24 h. Próxima disponibilidad: $nextAvail.")
                }
            }
            return errors
        }
    }

    /**
     * Evalúa la seguridad global de una operación de buceo contrastando buzos, plantilla,
     * respuestas, rango de profundidad y estado de Capitanía de Puerto.
     */
    fun evaluateSafety(
        divers: List<User>,
        items: List<TemplateItem>,
        answers: Map<Int, SafetyAnswerInput>,
        supervisorName: String = "Supervisor de Turno",
        depthRange: DepthRange = DepthRange.RANGO_11_20,
        isPortClosed: Boolean = false,
        nowMillis: Long = System.currentTimeMillis()
    ): TrafficLightEvaluation {
        val blockingReasons = mutableListOf<String>()
        val warningReasons = mutableListOf<String>()

        // 0. REGLA DE CAPITANÍA DE PUERTO (MAL CLIMA BLOQUEANTE)
        if (isPortClosed) {
            blockingReasons.add("Capitanía de Puerto CERRADA por mal clima: faena bloqueada para inicio o cierre.")
        }

        // -------------------------------------------------------------
        // 1. REGLAS MÉDICAS Y DE APTITUD DE LA DOTACIÓN DE BUZOS (ROJO / AMARILLO)
        // -------------------------------------------------------------
        if (divers.isEmpty()) {
            warningReasons.add("No se ha asignado ningún buzo a la inmersión.")
        } else {
            for (diver in divers) {
                val diverLabel = "${diver.name} (RUT: ${diver.rut.ifBlank { "N/A" }})"

                // Estado de habilitación del buzo
                if (!diver.isEnabled) {
                    blockingReasons.add("Buzo $diverLabel se encuentra NO HABILITADO para faenas de buceo.")
                }

                // Regla de descanso obligatorio de 24 horas tras última inmersión
                if (isDiverInRestPeriod(diver.lastDiveTimestamp, nowMillis)) {
                    val nextAvail = formatNextAvailableDateTime(diver.lastDiveTimestamp)
                    blockingReasons.add("Buzo $diverLabel en descanso obligatorio de 24 h. Próxima disponibilidad: $nextAvail.")
                }

                // Examen Preocupacional vigente (Crítico Bloqueante)
                if (!diver.preOccupationalExamValid) {
                    blockingReasons.add("Buzo $diverLabel no cuenta con Examen Preocupacional vigente.")
                }

                // Encuesta Preventiva Diaria (Crítico Bloqueante)
                if (!diver.preventiveSurveyPassed) {
                    blockingReasons.add("Buzo $diverLabel no ha aprobado la Encuesta Preventiva Diaria de Salud.")
                }

                // Test de Esfuerzo según edad
                if (diver.age > 45) {
                    if (!diver.effortTestValid) {
                        blockingReasons.add("Buzo $diverLabel tiene ${diver.age} años (>45) y su Test de Esfuerzo Cardiovascular no está vigente.")
                    }
                } else if (diver.age in 40..45) {
                    if (!diver.effortTestValid) {
                        warningReasons.add("Buzo $diverLabel tiene ${diver.age} años (rango 40-45) sin Test de Esfuerzo preventivo actualizado.")
                    }
                }

                // Índice de Masa Corporal (IMC)
                if (diver.bmi > 30.0) {
                    blockingReasons.add("Buzo $diverLabel presenta Obesidad (IMC ${diver.bmi} > 30.0). Inmersión de riesgo elevado no autorizada.")
                } else if (diver.bmi > 27.5) {
                    warningReasons.add("Buzo $diverLabel presenta Sobrepeso moderado (IMC ${diver.bmi}). Se recomienda monitoreo de tiempos de fondo.")
                }

                // Puntaje de Calbuco / Certificación de Buceo
                if (diver.calbucoSchoolScore < 70) {
                    blockingReasons.add("Buzo $diverLabel posee puntaje insuficiente en Escuela Calbuco (${diver.calbucoSchoolScore}/100 < 70 pts).")
                } else if (diver.calbucoSchoolScore in 70..79) {
                    warningReasons.add("Buzo $diverLabel posee puntaje regular en Escuela Calbuco (${diver.calbucoSchoolScore}/100 pts). Requiere supervisión cercana.")
                }
            }
        }

        // -------------------------------------------------------------
        // 2. REGLAS DE EQUIPOS Y PARÁMETROS DINÁMICOS DEL CHECKLIST
        // -------------------------------------------------------------
        for (item in items) {
            val answer = answers[item.id]

            if (answer == null || answer.status == null) {
                if (item.importanceLevel == ImportanceLevel.CRITICO_BLOQUEANTE) {
                    blockingReasons.add("Parámetro crítico '${item.questionText}' se encuentra pendiente de verificación.")
                } else {
                    warningReasons.add("Parámetro '${item.questionText}' aún no ha sido respondido.")
                }
                continue
            }

            // Validación por Nivel de Criticidad y Estado
            when (item.importanceLevel) {
                ImportanceLevel.CRITICO_BLOQUEANTE -> {
                    if (answer.status == AnswerStatus.RECHAZADO) {
                        blockingReasons.add("Equipo o condición CRÍTICA rechazada: '${item.questionText}'. Falla de seguridad inminente.")
                    } else if (answer.status == AnswerStatus.OBSERVACION) {
                        warningReasons.add("Equipo crítico '${item.questionText}' aceptado bajo observación: '${answer.observation}'.")
                    }
                }
                ImportanceLevel.ALERTA_AMARILLA -> {
                    if (answer.status == AnswerStatus.RECHAZADO || answer.status == AnswerStatus.OBSERVACION) {
                        warningReasons.add("Alerta en '${item.questionText}': Estado ${answer.status.name}. Observación: '${answer.observation.ifBlank { "Sin detalle" }}'.")
                    }
                }
                ImportanceLevel.INFORMATIVO -> {
                    if (answer.status == AnswerStatus.RECHAZADO) {
                        warningReasons.add("Observación informativa rechazada en '${item.questionText}'.")
                    }
                }
            }

            // ---------------------------------------------------------
            // 2.1 Regla Obligatoria EA4: Equipos Críticos de Zarpe
            // (Maleta de aire, Filtros del compresor, Aletas y Dispositivo Census)
            // ---------------------------------------------------------
            val isMandatoryDepartureEquipment = item.equipmentType in setOf(
                com.example.aquacheck.model.local.entities.CriticalEquipmentType.MALETA_AIRE,
                com.example.aquacheck.model.local.entities.CriticalEquipmentType.FILTROS_COMPRESOR,
                com.example.aquacheck.model.local.entities.CriticalEquipmentType.ALETAS,
                com.example.aquacheck.model.local.entities.CriticalEquipmentType.DISPOSITIVO_CENSUS
            )

            if (isMandatoryDepartureEquipment) {
                if (!answer.hasPhoto) {
                    blockingReasons.add(
                        "Falta fotografía obligatoria de zarpe para equipo crítico: ${item.equipmentType.name.replace("_", " ")} ('${item.questionText}')."
                    )
                }
                if (answer.status == AnswerStatus.RECHAZADO) {
                    blockingReasons.add(
                        "Equipo crítico de zarpe ${item.equipmentType.name.replace("_", " ")} se encuentra RECHAZADO ('No Cumple'). Zarpe bloqueado."
                    )
                }
            }

            // Exigencia de Foto Obligatoria configurada por RRHH/Prevención
            if (item.requiresPhoto && !answer.hasPhoto && answer.status != AnswerStatus.APROBADO) {
                if (item.importanceLevel == ImportanceLevel.CRITICO_BLOQUEANTE) {
                    blockingReasons.add("Falta evidencia fotográfica obligatoria para el ítem crítico '${item.questionText}'.")
                } else {
                    warningReasons.add("Falta evidencia fotográfica requerida para '${item.questionText}'.")
                }
            }

            // Exigencia de Justificación Textual en Observaciones
            if (item.requiresObservation && (answer.status == AnswerStatus.OBSERVACION || answer.status == AnswerStatus.RECHAZADO)) {
                if (answer.observation.isBlank()) {
                    warningReasons.add("El ítem '${item.questionText}' requiere justificación escrita detallada de la anomalía.")
                }
            }
        }

        // -------------------------------------------------------------
        // 2.2 REGLA DE PROFUNDIDAD > 20 METROS (EVIDENCIA OBLIGATORIA DE MALETA/EQUIPO)
        // -------------------------------------------------------------
        if (depthRange.requiresEquipmentPhoto) {
            val maletaOrEquipmentPhotoPresent = items.any { item ->
                val ans = answers[item.id]
                ans?.hasPhoto == true && (
                    item.equipmentType == com.example.aquacheck.model.local.entities.CriticalEquipmentType.MALETA_AIRE ||
                        item.requiresPhoto
                    )
            } || answers.values.any { it.hasPhoto }

            if (!maletaOrEquipmentPhotoPresent) {
                blockingReasons.add(
                    "Profundidad ${depthRange.label} (>20 m): la fotografía de la maleta o equipo de seguridad es obligatoria. Sin evidencia, la faena no puede cerrarse."
                )
            }
        }

        // -------------------------------------------------------------
        // 3. DICTAMEN FINAL DEL SEMÁFORO
        // -------------------------------------------------------------
        return when {
            blockingReasons.isNotEmpty() -> {
                TrafficLightEvaluation(
                    color = TrafficLightColor.ROJO,
                    isApprovalBlocked = true,
                    reasons = blockingReasons + warningReasons,
                    validatorName = supervisorName
                )
            }
            warningReasons.isNotEmpty() -> {
                TrafficLightEvaluation(
                    color = TrafficLightColor.AMARILLO,
                    isApprovalBlocked = false,
                    reasons = warningReasons,
                    validatorName = supervisorName
                )
            }
            else -> {
                TrafficLightEvaluation(
                    color = TrafficLightColor.VERDE,
                    isApprovalBlocked = false,
                    reasons = listOf("Dotación médica en regla y todos los chequeos de seguridad aprobados conforme al protocolo AquaChile."),
                    validatorName = supervisorName
                )
            }
        }
    }
}
