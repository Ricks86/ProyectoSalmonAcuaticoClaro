package com.example.aquacheck.model.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Registro de Bitácora Oficial Post-Inmersión de Faenas de Buceo Acuícola.
 *
 * Registra los parámetros reales de fondo alcanzados durante la faena (profundidad, tiempos y telemetría de ascenso/descenso),
 * ya sea capturados automáticamente por el computador de buceo/dispositivo Census o reportados por supervisión.
 *
 * Cumple con el Anexo Técnico EA4 de DIRECTEMAR para auditorías de descompresión y accidentes de buceo.
 *
 * @property id Identificador primario autogenerado.
 * @property immersionPlanId Identificador del plan de inmersión asociado ([ImmersionPlan]).
 * @property diverId Identificador del buzo que realizó la inmersión.
 * @property diverName Nombre y RUT del buzo ejecutante.
 * @property recordedBySupervisor Nombre del supervisor que certifica la bitácora.
 * @property timestamp Marca temporal de cierre y registro de la inmersión.
 * @property maxDepthMeters Profundidad máxima registrada en metros.
 * @property bottomTimeMinutes Tiempo de fondo real transcurrido en minutos.
 * @property maxDescentSpeedMMin Velocidad máxima de descenso registrada en metros por minuto (límite seguro: 24 m/min).
 * @property maxAscentSpeedMMin Velocidad máxima de ascenso registrada en metros por minuto (límite crítico seguro: 9 m/min).
 * @property dataSource Origen de los datos ("DISPOSITIVO_CENSUS" o "SIMULACION_MANUAL").
 * @property observations Observaciones o incidentes reportados en la bitácora.
 * @property hasSpeedViolation `true` si se violó cualquiera de los límites de velocidad de descompresión.
 * @property syncStatus Estado de sincronización para soporte offline-first.
 */
@Entity(
    tableName = "post_dive_logs",
    foreignKeys = [
        ForeignKey(
            entity = ImmersionPlan::class,
            parentColumns = ["id"],
            childColumns = ["immersionPlanId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("immersionPlanId")]
)
data class PostDiveLog(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val immersionPlanId: Int,
    val diverId: Int,
    val diverName: String,
    val recordedBySupervisor: String,
    val timestamp: Long = System.currentTimeMillis(),
    val maxDepthMeters: Double,
    val bottomTimeMinutes: Int,
    val maxDescentSpeedMMin: Double,
    val maxAscentSpeedMMin: Double,
    val dataSource: String = "DISPOSITIVO_CENSUS",
    val observations: String = "",
    val hasSpeedViolation: Boolean = false,
    val syncStatus: String = "PENDING_SYNC",
    val operationUuid: String = java.util.UUID.randomUUID().toString()
)
