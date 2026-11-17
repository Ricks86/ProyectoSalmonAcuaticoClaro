package com.example.aquacheck.model.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Nivel de criticidad o importancia de un parámetro de seguridad para el Motor de Semáforo.
 */
enum class ImportanceLevel {
    /** Su rechazo o incumplimiento de evidencia fotográfica bloquea al 100% la autorización (Semáforo ROJO). */
    CRITICO_BLOQUEANTE,
    /** Condiciones que no suspenden la inmersión pero requieren revisión obligatoria (Semáforo AMARILLO). */
    ALERTA_AMARILLA,
    /** Información complementaria de bitácora que no altera el semáforo. */
    INFORMATIVO
}

/**
 * Categorías de equipos de seguridad críticos requeridos por normativa DIRECTEMAR.
 */
enum class CriticalEquipmentType {
    NONE,
    MALETA_AIRE,
    FILTROS_COMPRESOR,
    ALETAS,
    DISPOSITIVO_CENSUS,
    COMPRESOR,
    BUZO_EMERGENCIA
}

/**
 * Pregunta individual de una [Template] de seguridad.
 *
 * Cada TemplateItem representa un ítem concreto que el Supervisor debe validar
 * durante el chequeo Pre o Post inmersión (ej. "¿El equipo de respiración tiene presión
 * suficiente?", "¿El cordón umbilical está libre de enredos?").
 *
 * La relación con [Template] es de tipo 1→N: una plantilla tiene muchos ítems.
 * Al eliminarse la plantilla padre, sus ítems se eliminan en cascada (CASCADE).
 *
 * @property id Llave primaria autogenerada.
 * @property templateId FK que vincula este ítem con su [Template] padre.
 * @property questionText Enunciado de la pregunta de seguridad tal como aparecerá en pantalla.
 * @property requiresPhoto Indica si el Supervisor debe adjuntar evidencia fotográfica obligatoria.
 * @property requiresObservation Indica si se exige una observación técnica escrita obligatoria.
 * @property importanceLevel Nivel de criticidad que pondera el Motor de Semáforo de Seguridad.
 * @property equipmentType Tipo de equipo crítico específico al que pertenece este parámetro.
 * @property baselineImageUri Fotografía de línea base o referencia técnica para comparar en terreno.
 */
@Entity(
    tableName = "template_items",
    foreignKeys = [
        ForeignKey(
            entity = Template::class,
            parentColumns = ["id"],
            childColumns = ["templateId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("templateId")]
)
data class TemplateItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val templateId: Int,
    val questionText: String,
    val requiresPhoto: Boolean = false,
    val requiresObservation: Boolean = false,
    val importanceLevel: ImportanceLevel = ImportanceLevel.CRITICO_BLOQUEANTE,
    val equipmentType: CriticalEquipmentType = CriticalEquipmentType.NONE,
    val baselineImageUri: String? = null
)
