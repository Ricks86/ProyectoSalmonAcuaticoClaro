package com.example.aquacheck.data.sync

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.aquacheck.data.preferences.SessionPreferences
import com.example.aquacheck.model.repository.AquaCheckRepository
import com.example.aquacheck.worker.SyncWorker
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first

/**
 * Gestor Central de Sincronización y Resiliencia "Modo Alta Mar".
 *
 * Coordina la cola de trabajos en segundo plano con [WorkManager], supervisa
 * la cantidad de registros locales pendientes de sincronizar y administra
 * el simulador de desconexión para la evaluación docente.
 *
 * @param context Contexto de la aplicación.
 * @param repository Repositorio de datos de AquaCheck.
 * @param sessionPreferences Preferencias persistentes en DataStore.
 */
class SyncManager(
    private val context: Context,
    private val repository: AquaCheckRepository,
    val sessionPreferences: SessionPreferences
) {

    private val workManager = WorkManager.getInstance(context)

    companion object {
        const val UNIQUE_SYNC_WORK_NAME = "aquacheck_high_seas_sync_work"
    }

    /**
     * Conteo reactivo en tiempo real de todos los registros pendientes de sincronizar.
     */
    val pendingSyncCount: Flow<Int> = combine(
        repository.immersionPlanDao.observePendingSyncCount(),
        repository.safetyAlertDao.observePendingCount()
    ) { pendingPlans, pendingAlerts ->
        // Agrupa planes y alertas pendientes como indicador principal de cola de red
        pendingPlans + pendingAlerts
    }

    /**
     * Encola la sincronización en segundo plano con [WorkManager].
     *
     * @param requireNetwork `true` si debe esperar obligatoriamente conexión a internet activa.
     */
    fun enqueueSync(requireNetwork: Boolean = true) {
        val constraintsBuilder = Constraints.Builder()
        if (requireNetwork) {
            constraintsBuilder.setRequiredNetworkType(NetworkType.CONNECTED)
        }

        val syncRequest = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(constraintsBuilder.build())
            .build()

        workManager.enqueueUniqueWork(
            UNIQUE_SYNC_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            syncRequest
        )
    }

    /**
     * Alterna el estado del simulador de "Modo Alta Mar".
     * Si se desactiva (simulando recuperación de conectividad), dispara inmediatamente el [SyncWorker].
     */
    suspend fun toggleOfflineSimulation() {
        val current = sessionPreferences.isOfflineSimulation.first()
        val newState = !current
        sessionPreferences.setOfflineSimulation(newState)

        if (!newState) {
            // Conexión recuperada: sincronizar inmediatamente la cola local
            enqueueSync(requireNetwork = false)
        }
    }
}
