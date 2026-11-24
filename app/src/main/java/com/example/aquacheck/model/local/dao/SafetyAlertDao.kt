package com.example.aquacheck.model.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.aquacheck.model.local.entities.SafetyAlert
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) para las alertas de seguridad y trazabilidad inborrable.
 *
 * REGLA NORMATIVA DE AUDITORÍA DIRECTEMAR:
 * Esta interfaz **NO CONTIENE métodos de eliminación (`@Delete`)**.
 * Ningún usuario, supervisor o administrador puede borrar alertas históricas;
 * únicamente se autoriza la actualización de su estado de revisión ([markAsReviewed]).
 */
@Dao
interface SafetyAlertDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(alert: SafetyAlert): Long

    @Update
    suspend fun update(alert: SafetyAlert)

    @Query("SELECT * FROM safety_alerts ORDER BY createdAtTimestamp DESC")
    fun getAll(): Flow<List<SafetyAlert>>

    @Query("SELECT * FROM safety_alerts WHERE reviewStatus = 'PENDIENTE_REVISION' ORDER BY createdAtTimestamp DESC")
    fun getPendingAlerts(): Flow<List<SafetyAlert>>

    @Query("SELECT * FROM safety_alerts WHERE immersionPlanId = :planId ORDER BY createdAtTimestamp DESC")
    fun getAlertsByPlan(planId: Int): Flow<List<SafetyAlert>>

    @Query("SELECT COUNT(*) FROM safety_alerts WHERE reviewStatus = 'PENDIENTE_REVISION'")
    fun observePendingCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM safety_alerts WHERE syncStatus = 'PENDING_SYNC'")
    fun observePendingSyncCount(): Flow<Int>

    @Query("""
        UPDATE safety_alerts 
        SET reviewStatus = 'REVISADA_POR_JEFE_CENTRO', 
            reviewedBy = :reviewedBy, 
            reviewedAtTimestamp = :timestamp 
        WHERE id = :alertId
    """)
    suspend fun markAsReviewed(alertId: Int, reviewedBy: String, timestamp: Long)

    /** Obtiene todas las alertas pendientes de sincronizar. */
    @Query("SELECT * FROM safety_alerts WHERE syncStatus = 'PENDING_SYNC'")
    suspend fun getPendingSyncAlerts(): List<SafetyAlert>

    /** Marca alertas como sincronizadas. */
    @Query("UPDATE safety_alerts SET syncStatus = 'SYNCED' WHERE id IN (:ids)")
    suspend fun markAsSynced(ids: List<Int>)
}
