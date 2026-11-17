package com.example.aquacheck.model.domain

import com.example.aquacheck.model.local.entities.AnswerStatus
import com.example.aquacheck.model.local.entities.ImportanceLevel
import com.example.aquacheck.model.local.entities.TemplateItem
import com.example.aquacheck.model.local.entities.User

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
)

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

    /**
     * Evalúa la seguridad global de una operación de buceo contrastando buzos, plantilla y respuestas.
     *
     * @param divers Lista de buzos asignados a la operación.
     * @param items Lista de ítems dinámicos configurados en la plantilla de inspección.
     * @param answers Mapa de respuestas ingresadas, indexadas por el `itemId`.
     * @param supervisorName Nombre del supervisor que realiza la inspección.
     * @return [TrafficLightEvaluation] con el color dictaminado, razones y si la aprobación queda bloqueada.
     */
    fun evaluateSafety(
        divers: List<User>,
        items: List<TemplateItem>,
        answers: Map<Int, SafetyAnswerInput>,
        supervisorName: String = "Supervisor de Turno"
    ): TrafficLightEvaluation {
        val blockingReasons = mutableListOf<String>()
        val warningReasons = mutableListOf<String>()

        // -------------------------------------------------------------
        // 1. REGLAS MÉDICAS Y DE APTITUD DE LA DOTACIÓN DE BUZOS (ROJO / AMARILLO)
        // -------------------------------------------------------------
        if (divers.isEmpty()) {
            warningReasons.add("No se ha asignado ningún buzo a la inmersión.")
        } else {
            for (diver in divers) {
                val diverLabel = "${diver.name} (RUT: ${diver.rut.ifBlank { "N/A" }})"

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
