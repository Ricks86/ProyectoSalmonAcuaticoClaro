package com.example.aquacheck.view.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.Badge
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aquacheck.model.repository.AquaCheckRepository
import com.example.aquacheck.ui.theme.AquaCheckTheme
import com.example.aquacheck.ui.theme.AquaDanger
import com.example.aquacheck.ui.theme.AquaNavy
import com.example.aquacheck.ui.theme.AquaOrange
import com.example.aquacheck.ui.theme.AquaSuccess
import com.example.aquacheck.ui.theme.AquaSurface
import com.example.aquacheck.ui.theme.AquaSurfaceVariant
import com.example.aquacheck.ui.theme.AquaWarning
import com.example.aquacheck.viewmodel.GlobalMetrics
import com.example.aquacheck.viewmodel.RankedItem
import com.example.aquacheck.viewmodel.ReportsViewModel

// ─── Pantalla Informes (Stateful) ─────────────────────────────────────────────

/**
 * Pantalla de Informes de Rendimiento de Seguridad.
 *
 * Orientada principalmente al Jefe de Centro y al Prevencionista de Riesgos.
 * Carga las métricas desde [ReportsViewModel] y las renderiza en [ReportsContent].
 *
 * @param repository Repositorio de datos para el ViewModel.
 */
@Composable
fun ReportsScreen(
    repository   : AquaCheckRepository,
    paddingValues: PaddingValues = PaddingValues()
) {
    val viewModel: ReportsViewModel = viewModel(
        factory = ReportsViewModel.Factory(repository)
    )
    val metrics     by viewModel.metrics.collectAsState()
    val topRejected by viewModel.topRejected.collectAsState()
    val topObserved by viewModel.topObserved.collectAsState()

    if (metrics == null) {
        // Pantalla de carga mientras la coroutine calcula las métricas
        Box(
            modifier         = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = AquaOrange)
                Spacer(Modifier.height(16.dp))
                Text("Calculando métricas…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        return
    }

    ReportsContent(
        metrics       = metrics!!,
        topRejected   = topRejected,
        topObserved   = topObserved,
        paddingValues = paddingValues
    )
}

// ─── Contenido Visual (Stateless) ────────────────────────────────────────────

/**
 * Componente visual puro del módulo de Informes. Stateless.
 *
 * Secciones:
 * 1. **Indicadores globales**: tres barras de progreso coloreadas mostrando el
 *    porcentaje de Aprobados, Rechazados y Observaciones.
 * 2. **Top 3 Fallas**: los ítems de seguridad más frecuentemente rechazados.
 * 3. **Top 3 Observaciones**: los ítems con más alertas de seguimiento.
 *
 * @param metrics Métricas agregadas globales calculadas por [ReportsViewModel].
 * @param topRejected Top 3 ítems rechazados con frecuencia.
 * @param topObserved Top 3 ítems con más observaciones.
 * @param paddingValues Insets entregados por el Scaffold contenedor en [AppNavigation].
 */
@Composable
fun ReportsContent(
    metrics      : GlobalMetrics,
    topRejected  : List<RankedItem>,
    topObserved  : List<RankedItem>,
    paddingValues: PaddingValues = PaddingValues()
) {
    LazyColumn(
        modifier            = Modifier
            .fillMaxSize()
            .padding(paddingValues),
        contentPadding      = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        // ── Encabezado ────────────────────────────────────────────────────────
        item {
            Column {
                Text(
                    text       = "Informe de Seguridad",
                    style      = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text  = "Métricas globales sobre ${metrics.totalAnswers} respuestas registradas",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // ── Indicadores globales ───────────────────────────────────────────────
        item {
            MetricsCard(metrics = metrics)
        }

        // ── Top 3 Fallas ───────────────────────────────────────────────────────
        item {
            SectionTitle(title = "🔴  Top 3 Fallas Recurrentes", color = AquaDanger)
        }
        item {
            if (topRejected.isEmpty()) {
                EmptyRankingMessage("No hay fallas registradas aún.")
            } else {
                RankingList(items = topRejected, accentColor = AquaDanger)
            }
        }

        // ── Top 3 Observaciones ────────────────────────────────────────────────
        item {
            SectionTitle(title = "🟡  Top 3 Observaciones Frecuentes", color = AquaWarning)
        }
        item {
            if (topObserved.isEmpty()) {
                EmptyRankingMessage("No hay observaciones registradas aún.")
            } else {
                RankingList(items = topObserved, accentColor = AquaWarning)
            }
        }
    }
}

// ─── Tarjeta de métricas ──────────────────────────────────────────────────────

/**
 * Tarjeta con los tres indicadores de progreso de las métricas globales.
 *
 * Cada [MetricBar] muestra:
 * - Label del estado (Aprobado, Rechazado, Observación).
 * - [LinearProgressIndicator] con la fracción correspondiente.
 * - Porcentaje y conteo absoluto a la derecha.
 *
 * @param metrics Las métricas calculadas por [ReportsViewModel].
 */
@Composable
fun MetricsCard(metrics: GlobalMetrics) {
    Card(
        modifier  = Modifier.fillMaxWidth(),
        colors    = CardDefaults.cardColors(containerColor = AquaSurface),
        shape     = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text       = "Resumen de Respuestas",
                style      = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color      = AquaOrange
            )
            Spacer(Modifier.height(14.dp))

            MetricBar(
                label      = "Aprobados",
                count      = metrics.approvedCount,
                fraction   = metrics.approvedPercent,
                barColor   = AquaSuccess
            )
            Spacer(Modifier.height(12.dp))

            MetricBar(
                label      = "Rechazados",
                count      = metrics.rejectedCount,
                fraction   = metrics.rejectedPercent,
                barColor   = AquaDanger
            )
            Spacer(Modifier.height(12.dp))

            MetricBar(
                label      = "Observaciones",
                count      = metrics.observationCount,
                fraction   = metrics.observationPercent,
                barColor   = AquaWarning
            )
        }
    }
}

/**
 * Fila con etiqueta, barra de progreso y porcentaje para una métrica individual.
 *
 * @param label Nombre del estado que representa la barra.
 * @param count Cantidad absoluta de respuestas en este estado.
 * @param fraction Fracción [0.0, 1.0] para la longitud de la barra.
 * @param barColor Color semántico de la barra (verde, rojo o amarillo).
 */
@Composable
fun MetricBar(
    label    : String,
    count    : Int,
    fraction : Float,
    barColor : Color
) {
    val pct = (fraction * 100).toInt()

    Column {
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Text(
                text  = label,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text  = "$pct%  ($count)",
                style = MaterialTheme.typography.bodySmall,
                color = barColor,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress         = { fraction.coerceIn(0f, 1f) },
            modifier         = Modifier.fillMaxWidth().height(10.dp),
            color            = barColor,
            trackColor       = AquaSurfaceVariant,
            strokeCap        = StrokeCap.Round
        )
    }
}

// ─── Ranking de ítems ─────────────────────────────────────────────────────────

/**
 * Título de sección con color semántico de acento.
 *
 * @param title Texto del encabezado.
 * @param color Color del texto, alineado con el tipo de resultado (falla u observación).
 */
@Composable
fun SectionTitle(title: String, color: Color) {
    Text(
        text       = title,
        style      = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color      = color
    )
}

/**
 * Lista visual del ranking de los 3 ítems más problemáticos.
 *
 * Cada fila muestra la posición, el texto de la pregunta y el conteo de ocurrencias.
 *
 * @param items Lista de [RankedItem] a mostrar.
 * @param accentColor Color para el badge de conteo y la numeración.
 */
@Composable
fun RankingList(items: List<RankedItem>, accentColor: Color) {
    Card(
        modifier  = Modifier.fillMaxWidth(),
        colors    = CardDefaults.cardColors(containerColor = AquaSurface),
        shape     = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            items.forEachIndexed { index, item ->
                if (index > 0) {
                    HorizontalDivider(
                        color    = AquaSurfaceVariant,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                RankingRow(position = index + 1, item = item, accentColor = accentColor)
            }
        }
    }
}

/**
 * Fila individual del ranking con número de posición, pregunta y badge de conteo.
 *
 * @param position Número de posición en el ranking (1, 2 o 3).
 * @param item El [RankedItem] con el texto de la pregunta y la frecuencia.
 * @param accentColor Color del badge y del número de posición.
 */
@Composable
fun RankingRow(position: Int, item: RankedItem, accentColor: Color) {
    Row(
        modifier          = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Número de posición
        Text(
            text       = "#$position",
            style      = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color      = accentColor,
            modifier   = Modifier.width(32.dp)
        )
        Spacer(Modifier.width(8.dp))

        // Texto de la pregunta
        Text(
            text     = item.questionText,
            style    = MaterialTheme.typography.bodySmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(8.dp))

        // Badge con el conteo de ocurrencias
        Badge(containerColor = accentColor.copy(alpha = 0.15f)) {
            Text(
                text  = "×${item.count}",
                style = MaterialTheme.typography.labelSmall,
                color = accentColor,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}

/**
 * Mensaje de estado vacío para rankings sin datos.
 * @param message Texto descriptivo del estado.
 */
@Composable
fun EmptyRankingMessage(message: String) {
    Box(
        modifier         = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text  = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// ─── Preview ─────────────────────────────────────────────────────────────────

@Preview(showBackground = true)
@Composable
fun ReportsContentPreview() {
    AquaCheckTheme {
        ReportsContent(
            metrics = GlobalMetrics(
                totalAnswers       = 27,
                approvedCount      = 20,
                rejectedCount      = 4,
                observationCount   = 3,
                approvedPercent    = 0.74f,
                rejectedPercent    = 0.15f,
                observationPercent = 0.11f
            ),
            topRejected = listOf(
                RankedItem("¿El equipo de respiración está cargado?", 3),
                RankedItem("¿El traje está libre de rasgaduras?", 2),
                RankedItem("¿El sistema umbilical funciona correctamente?", 1)
            ),
            topObserved = listOf(
                RankedItem("¿Se verificó la tabla de descompresión?", 2),
                RankedItem("¿El cordón umbilical está libre de enredos?", 1)
            )
        )
    }
}
