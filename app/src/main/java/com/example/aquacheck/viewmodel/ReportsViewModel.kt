package com.example.aquacheck.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.aquacheck.model.local.dao.ItemFrequency
import com.example.aquacheck.model.local.entities.TemplateItem
import com.example.aquacheck.model.repository.AquaCheckRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel del módulo de Informes.
 *
 * Calcula métricas de rendimiento de seguridad a partir de los [ChecklistAnswer]
 * acumulados en la base de datos. Está orientado principalmente al Jefe de Centro
 * y al Prevencionista de Riesgos.
 *
 * Las métricas se calculan una sola vez al crear el ViewModel (en `init {}`),
 * ya que son datos analíticos históricos que no requieren actualización en tiempo real.
 * Si se necesitara refresco periódico, se podría migrar a un Flow reactivo.
 *
 * @param repository Fuente de datos centralizada.
 */
class ReportsViewModel(private val repository: AquaCheckRepository) : ViewModel() {

    // ─── Métricas globales ────────────────────────────────────────────────────

    /**
     * Encapsula los conteos y porcentajes globales de respuestas.
     * `null` indica que los datos aún están cargando desde la coroutine de `init {}`.
     */
    private val _metrics = MutableStateFlow<GlobalMetrics?>(null)
    val metrics: StateFlow<GlobalMetrics?> = _metrics.asStateFlow()

    // ─── Top fallas y observaciones ───────────────────────────────────────────

    /**
     * Los 3 ítems más frecuentemente RECHAZADOS.
     * Cada entrada contiene el id del ítem y el texto de su pregunta (enriquecido
     * al buscar el [TemplateItem] correspondiente en Room).
     */
    private val _topRejected = MutableStateFlow<List<RankedItem>>(emptyList())
    val topRejected: StateFlow<List<RankedItem>> = _topRejected.asStateFlow()

    /**
     * Los 3 ítems con más OBSERVACIONES.
     * Señales de mejora continua: no bloquearon faenas pero indican riesgos latentes.
     */
    private val _topObserved = MutableStateFlow<List<RankedItem>>(emptyList())
    val topObserved: StateFlow<List<RankedItem>> = _topObserved.asStateFlow()

    init {
        loadMetrics()
    }

    // ─── Carga de datos ───────────────────────────────────────────────────────

    /**
     * Consulta Room para obtener los conteos agregados y calcular los porcentajes.
     *
     * El cálculo de porcentajes se hace en Kotlin (no en SQL) para mayor legibilidad
     * y flexibilidad. Si total == 0, todos los porcentajes son 0f para evitar división por cero.
     */
    private fun loadMetrics() {
        viewModelScope.launch {
            val total       = repository.checklistAnswerDao.countTotal()
            val approved    = repository.checklistAnswerDao.countApproved()
            val rejected    = repository.checklistAnswerDao.countRejected()
            val observation = repository.checklistAnswerDao.countObservation()

            val safeTotal = if (total > 0) total.toFloat() else 1f

            _metrics.value = GlobalMetrics(
                totalAnswers         = total,
                approvedCount        = approved,
                rejectedCount        = rejected,
                observationCount     = observation,
                approvedPercent      = approved / safeTotal,
                rejectedPercent      = rejected / safeTotal,
                observationPercent   = observation / safeTotal
            )

            // Enriquecer los rankings con el texto de la pregunta buscando el TemplateItem.
            _topRejected.value = enrichWithQuestionText(
                repository.checklistAnswerDao.getTop3RejectedItems()
            )
            _topObserved.value = enrichWithQuestionText(
                repository.checklistAnswerDao.getTop3ObservedItems()
            )
        }
    }

    /**
     * Convierte una lista de [ItemFrequency] (ids + conteo) en [RankedItem]
     * (id + conteo + texto de la pregunta).
     *
     * Busca cada [TemplateItem] por id en Room para obtener el enunciado legible
     * de la pregunta y mostrarlo en el informe.
     *
     * @param frequencies Lista de ítems con sus frecuencias de fallo.
     * @return Lista enriquecida con el texto de cada pregunta.
     */
    private suspend fun enrichWithQuestionText(
        frequencies: List<ItemFrequency>
    ): List<RankedItem> {
        return frequencies.mapNotNull { freq ->
            val item = repository.templateItemDao.getById(freq.templateItemId)
            item?.let {
                RankedItem(
                    questionText = it.questionText,
                    count        = freq.rejectedCount
                )
            }
        }
    }

    /** Recarga las métricas. Útil si se llama desde un botón de refresco en la UI. */
    fun refresh() {
        loadMetrics()
    }

    // ─── Factory ─────────────────────────────────────────────────────────────

    /** Fábrica estándar de inyección manual de dependencias. */
    class Factory(private val repository: AquaCheckRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ReportsViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return ReportsViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}

// ─── Modelos de presentación ──────────────────────────────────────────────────

/**
 * Métricas globales de seguridad calculadas sobre todos los [ChecklistAnswer].
 *
 * @property totalAnswers Número total de respuestas registradas.
 * @property approvedCount Cantidad de respuestas APROBADO.
 * @property rejectedCount Cantidad de respuestas RECHAZADO.
 * @property observationCount Cantidad de respuestas OBSERVACION.
 * @property approvedPercent Fracción [0.0, 1.0] de respuestas aprobadas. Alimenta [LinearProgressIndicator].
 * @property rejectedPercent Fracción de rechazadas.
 * @property observationPercent Fracción de observadas.
 */
data class GlobalMetrics(
    val totalAnswers      : Int,
    val approvedCount     : Int,
    val rejectedCount     : Int,
    val observationCount  : Int,
    val approvedPercent   : Float,
    val rejectedPercent   : Float,
    val observationPercent: Float
)

/**
 * Ítem rankeado para el "Top 3" de fallas u observaciones.
 *
 * @property questionText Enunciado de la pregunta de seguridad fallida/observada.
 * @property count Número de veces que ocurrió el fallo o la observación.
 */
data class RankedItem(
    val questionText: String,
    val count       : Int
)
