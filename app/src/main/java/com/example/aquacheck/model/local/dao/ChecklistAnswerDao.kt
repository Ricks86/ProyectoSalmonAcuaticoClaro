package com.example.aquacheck.model.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.aquacheck.model.local.entities.ChecklistAnswer
import kotlinx.coroutines.flow.Flow

/**
 * DAO para operaciones sobre la tabla de [ChecklistAnswer].
 *
 * Es el DAO de escritura más frecuente durante la ejecución de un chequeo:
 * cada vez que el Supervisor responde una pregunta en la UI, se llama a [update]
 * para persistir el veredicto ([ChecklistAnswer.status]) y la evidencia fotográfica simulada.
 */
@Dao
interface ChecklistAnswerDao {

    /** Inserta una respuesta individual para un ítem del checklist. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(answer: ChecklistAnswer)

    /**
     * Inserta todas las respuestas de un chequeo de una vez.
     * Se usa al iniciar un [ChecklistRecord]: se crean las respuestas en blanco
     * (una por cada [TemplateItem]) para que el Supervisor las vaya completando.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(answers: List<ChecklistAnswer>)

    /** Actualiza el estado y/o la evidencia de una respuesta ya existente. */
    @Update
    suspend fun update(answer: ChecklistAnswer)

    /**
     * Retorna todas las respuestas de un registro de chequeo específico.
     * Este [Flow] alimenta la lista de ítems en la pantalla de ejecución del checklist.
     */
    @Query("SELECT * FROM checklist_answers WHERE recordId = :recordId ORDER BY id ASC")
    fun getByRecordId(recordId: Int): Flow<List<ChecklistAnswer>>

    /** Busca una respuesta por su id. Útil para obtener el estado de un ítem individual. */
    @Query("SELECT * FROM checklist_answers WHERE id = :id")
    suspend fun getById(id: Int): ChecklistAnswer?

    // ─── Consultas de agregación para el módulo de Informes ──────────────────

    /**
     * Total global de respuestas con estado APROBADO en toda la base de datos.
     * Usado para calcular el porcentaje de éxito en [ReportsViewModel].
     */
    @Query("SELECT COUNT(*) FROM checklist_answers WHERE status = 'APROBADO'")
    suspend fun countApproved(): Int

    /**
     * Total global de respuestas con estado RECHAZADO.
     * Un alto número indica problemas recurrentes en equipos o procedimientos.
     */
    @Query("SELECT COUNT(*) FROM checklist_answers WHERE status = 'RECHAZADO'")
    suspend fun countRejected(): Int

    /**
     * Total global de respuestas con estado OBSERVACION.
     * Señales de alerta temprana que no bloquearon la inmersión pero requieren seguimiento.
     */
    @Query("SELECT COUNT(*) FROM checklist_answers WHERE status = 'OBSERVACION'")
    suspend fun countObservation(): Int

    /** Total global de respuestas. Denominador para todos los porcentajes de métricas. */
    @Query("SELECT COUNT(*) FROM checklist_answers")
    suspend fun countTotal(): Int

    /**
     * Retorna los 3 ítems de plantilla más frecuentemente RECHAZADOS.
     * El resultado incluye el id del ítem y la cantidad de veces que fue rechazado,
     * lo que permite identificar los puntos de falla más recurrentes en seguridad.
     *
     * La columna `rejectedCount` es un alias calculado por SQLite.
     */
    @Query("""
        SELECT templateItemId, COUNT(*) AS rejectedCount
        FROM checklist_answers
        WHERE status = 'RECHAZADO'
        GROUP BY templateItemId
        ORDER BY rejectedCount DESC
        LIMIT 3
    """)
    suspend fun getTop3RejectedItems(): List<ItemFrequency>

    /**
     * Retorna los 3 ítems con más OBSERVACIONES.
     * Complementa a [getTop3RejectedItems] para el cuadro de mejora continua.
     */
    @Query("""
        SELECT templateItemId, COUNT(*) AS rejectedCount
        FROM checklist_answers
        WHERE status = 'OBSERVACION'
        GROUP BY templateItemId
        ORDER BY rejectedCount DESC
        LIMIT 3
    """)
    suspend fun getTop3ObservedItems(): List<ItemFrequency>

    /** Obtiene todas las respuestas pendientes de sincronizar. */
    @Query("SELECT * FROM checklist_answers WHERE syncStatus = 'PENDING_SYNC'")
    suspend fun getPendingSyncAnswers(): List<ChecklistAnswer>

    /** Marca respuestas como sincronizadas. */
    @Query("UPDATE checklist_answers SET syncStatus = 'SYNCED' WHERE id IN (:ids)")
    suspend fun markAsSynced(ids: List<Int>)
}

/**
 * Proyección de datos para las consultas de ítems más frecuentes.
 *
 * Room no puede devolver un tipo arbitrario directamente: necesita una data class
 * cuyos campos coincidan exactamente con los alias de las columnas en la consulta SQL.
 *
 * @property templateItemId Id del [TemplateItem] que fue rechazado u observado.
 * @property rejectedCount Cantidad de veces que ese ítem fue evaluado negativamente.
 */
data class ItemFrequency(
    val templateItemId: Int,
    val rejectedCount : Int
)
