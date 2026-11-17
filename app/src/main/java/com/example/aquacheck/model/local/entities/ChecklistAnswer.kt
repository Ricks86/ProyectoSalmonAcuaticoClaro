package com.example.aquacheck.model.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Respuesta individual a un [TemplateItem] dentro de un [ChecklistRecord], con metadatos forenses.
 *
 * Registra el veredicto del Supervisor sobre una pregunta específica de seguridad,
 * la ruta persistida de la evidencia fotográfica en disco y los metadatos forenses
 * exigidos por DIRECTEMAR y la pauta técnica EA4:
 *
 * @property id Llave primaria autogenerada.
 * @property recordId FK al [ChecklistRecord] al que pertenece esta respuesta.
 * @property templateItemId FK al [TemplateItem] (la pregunta) que se está respondiendo.
 * @property status Resultado de la evaluación del Supervisor para este ítem. Ver [AnswerStatus].
 * @property mockImageUri Ruta absoluta del archivo de imagen en disco (`/evidence/...`) o URI persistente.
 * @property planId Identificador de la faena de inmersión vinculada.
 * @property equipmentType Clasificación del equipo crítico inspeccionado ([CriticalEquipmentType]).
 * @property capturedAtTimestamp Marca temporal en milisegundos de la captura de la evidencia.
 * @property responsibleUserName Nombre y cargo del supervisor responsable de la captura.
 * @property baselineComparisonNotes Justificación u observaciones técnicas al comparar con la línea base de referencia.
 */
@Entity(
    tableName = "checklist_answers",
    foreignKeys = [
        ForeignKey(
            entity = ChecklistRecord::class,
            parentColumns = ["id"],
            childColumns = ["recordId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TemplateItem::class,
            parentColumns = ["id"],
            childColumns = ["templateItemId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("recordId"), Index("templateItemId")]
)
data class ChecklistAnswer(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val recordId: Int,
    val templateItemId: Int,
    val status: AnswerStatus,
    val mockImageUri: String? = null,
    val planId: Int = 0,
    val equipmentType: CriticalEquipmentType = CriticalEquipmentType.NONE,
    val capturedAtTimestamp: Long = 0L,
    val responsibleUserName: String = "",
    val baselineComparisonNotes: String = "",
    val syncStatus: String = "PENDING_SYNC",
    val operationUuid: String = java.util.UUID.randomUUID().toString()
)

/**
 * Resultado de la evaluación de un ítem de seguridad por parte del Supervisor.
 *
 * - [APROBADO]: El ítem cumple con los estándares de seguridad. No requiere acción.
 * - [RECHAZADO]: El ítem presenta una falla o incumplimiento. Puede bloquear la inmersión.
 * - [OBSERVACION]: El ítem presenta una anomalía menor que se registra pero no bloquea la faena.
 */
enum class AnswerStatus {
    APROBADO,
    RECHAZADO,
    OBSERVACION
}
