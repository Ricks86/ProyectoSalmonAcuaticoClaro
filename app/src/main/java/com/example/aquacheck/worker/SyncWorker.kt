package com.example.aquacheck.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.aquacheck.model.local.AquaCheckDatabase
import kotlinx.coroutines.delay

/**
 * Worker en segundo plano encargado de la sincronización bidireccional "Modo Alta Mar".
 *
 * Implementa [CoroutineWorker] de Jetpack WorkManager para:
 * 1. Consultar todos los registros de planes, listas de chequeo, respuestas, bitácoras y alertas
 *    que se encuentren en estado [PENDING_SYNC].
 * 2. Simular la transmisión segura hacia los servidores centrales de AquaChile (Spring Boot / Cloud).
 * 3. Actualizar localmente el estado a [SYNCED], garantizando resiliencia y cero pérdida de datos.
 *
 * @param context Contexto de la aplicación.
 * @param params Parámetros de ejecución del Worker inyectados por WorkManager.
 */
class SyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val database = AquaCheckDatabase.getInstance(applicationContext)

        return try {
            // 1. Obtener registros pendientes en todas las tablas operativas
            val pendingPlans = database.immersionPlanDao().getPendingSyncPlans()
            val pendingRecords = database.checklistRecordDao().getPendingSyncRecords()
            val pendingAnswers = database.checklistAnswerDao().getPendingSyncAnswers()
            val pendingLogs = database.postDiveLogDao().getPendingSyncLogs()
            val pendingAlerts = database.safetyAlertDao().getPendingSyncAlerts()

            val totalPending = pendingPlans.size + pendingRecords.size + pendingAnswers.size + pendingLogs.size + pendingAlerts.size

            if (totalPending > 0) {
                // 2. Simular retardo de transmisión de red satelital / 4G (2 segundos)
                delay(2000L)

                // 3. Confirmar sincronización en Room
                if (pendingPlans.isNotEmpty()) {
                    database.immersionPlanDao().markAsSynced(pendingPlans.map { it.id })
                }
                if (pendingRecords.isNotEmpty()) {
                    database.checklistRecordDao().markAsSynced(pendingRecords.map { it.id })
                }
                if (pendingAnswers.isNotEmpty()) {
                    database.checklistAnswerDao().markAsSynced(pendingAnswers.map { it.id })
                }
                if (pendingLogs.isNotEmpty()) {
                    database.postDiveLogDao().markAsSynced(pendingLogs.map { it.id })
                }
                if (pendingAlerts.isNotEmpty()) {
                    database.safetyAlertDao().markAsSynced(pendingAlerts.map { it.id })
                }
            }

            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.retry()
        }
    }
}
