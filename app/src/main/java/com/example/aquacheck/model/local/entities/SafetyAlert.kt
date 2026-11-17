package com.example.aquacheck.model.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Alerta de Seguridad Hiperbárica e Incumplimiento de Procedimiento.
 *
 * Registra eventos críticos detectados durante la faena (excesos de velocidad de ascenso/descenso,
 * intentos de forzado ante semáforo en rojo o fallas graves de equipamiento).
 *
 * Por diseño normativo y exigencia de DIRECTEMAR, las alertas son **estrictamente inborrables**;
 * solo pueden ser marcadas como revisadas por la jefatura de centro o prevencionista,
 * conservando la trazabilidad forense intacta.
 *
 * @property id Llave primaria autogenerada.
 * @property immersionPlanId Identificador de la faena donde ocurrió la alerta.
 * @property alertType Código del tipo de alerta (ej. "EXCESO_VELOCIDAD_ASCENSO", "EXCESO_VELOCIDAD_DESCENSO", "BLOQUEO_SEMAFORO_ROJO").
 * @property severity Nivel de severidad ("CRITICA", "ALTA", "MODERADA").
 * @property message Descripción detallada del evento y parámetros registrados.
 * @property createdAtTimestamp Marca temporal de generación de la alerta.
 * @property responsibleUser Usuario que operaba o supervisaba la faena.
 * @property reviewStatus Estado de revisión ("PENDIENTE_REVISION", "REVISADA_POR_JEFE_CENTRO").
 * @property reviewedBy Nombre del Jefe de Centro o Prevencionista que revisó el evento.
 * @property reviewedAtTimestamp Marca temporal de la revisión.
 */
@Entity(tableName = "safety_alerts")
data class SafetyAlert(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val immersionPlanId: Int,
    val alertType: String,
    val severity: String = "CRITICA",
    val message: String,
    val createdAtTimestamp: Long = System.currentTimeMillis(),
    val responsibleUser: String,
    val reviewStatus: String = "PENDIENTE_REVISION",
    val reviewedBy: String? = null,
    val reviewedAtTimestamp: Long? = null,
    val syncStatus: String = "PENDING_SYNC",
    val operationUuid: String = java.util.UUID.randomUUID().toString()
)
