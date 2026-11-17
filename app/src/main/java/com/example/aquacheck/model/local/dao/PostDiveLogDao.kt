package com.example.aquacheck.model.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.aquacheck.model.local.entities.PostDiveLog
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) para la gestión y consulta de bitácoras post-inmersión.
 */
@Dao
interface PostDiveLogDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: PostDiveLog): Long

    @Update
    suspend fun update(log: PostDiveLog)

    @Query("SELECT * FROM post_dive_logs ORDER BY timestamp DESC")
    fun getAll(): Flow<List<PostDiveLog>>

    @Query("SELECT * FROM post_dive_logs WHERE immersionPlanId = :planId LIMIT 1")
    suspend fun getByPlanId(planId: Int): PostDiveLog?

    @Query("SELECT * FROM post_dive_logs WHERE immersionPlanId = :planId LIMIT 1")
    fun observeByPlanId(planId: Int): Flow<PostDiveLog?>

    @Query("SELECT * FROM post_dive_logs WHERE diverId = :diverId ORDER BY timestamp DESC")
    fun getByDiverId(diverId: Int): Flow<List<PostDiveLog>>

    @Query("SELECT * FROM post_dive_logs WHERE hasSpeedViolation = 1 ORDER BY timestamp DESC")
    fun getViolations(): Flow<List<PostDiveLog>>

    /** Obtiene todas las bitácoras pendientes de sincronizar. */
    @Query("SELECT * FROM post_dive_logs WHERE syncStatus = 'PENDING_SYNC'")
    suspend fun getPendingSyncLogs(): List<PostDiveLog>

    /** Marca bitácoras como sincronizadas. */
    @Query("UPDATE post_dive_logs SET syncStatus = 'SYNCED' WHERE id IN (:ids)")
    suspend fun markAsSynced(ids: List<Int>)
}
