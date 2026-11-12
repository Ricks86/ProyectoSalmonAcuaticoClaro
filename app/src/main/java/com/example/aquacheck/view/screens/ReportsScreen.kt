package com.example.aquacheck.view.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aquacheck.model.repository.AquaCheckRepository
import com.example.aquacheck.ui.theme.AquaCheckTheme
import com.example.aquacheck.ui.theme.aquaColors
import com.example.aquacheck.viewmodel.GlobalMetrics
import com.example.aquacheck.viewmodel.RankedItem
import com.example.aquacheck.viewmodel.ReportsViewModel

/**
 * Pantalla de Informes de Rendimiento y Seguridad (Componente Stateful).
 *
 * Presenta el análisis cuantitativo de los checklists completados:
 * - Resumen global: respuestas Aprobadas, Rechazadas y con Observación en barras de progreso.
 * - Top 3 fallas recurrentes: ítems más rechazados en la historia operativa.
 * - Top 3 observaciones frecuentes: condiciones que requirieron atención especial.
 *
 * @param repository Repositorio central de datos inyectado desde la navegación.
 * @param paddingValues Márgenes proporcionados por el Scaffold global.
 */
@Composable
fun ReportsScreen(
    repository   : AquaCheckRepository,
    paddingValues: PaddingValues,
    modifier     : Modifier = Modifier
) {
    val reportsViewModel: ReportsViewModel = viewModel(
        factory = ReportsViewModel.Factory(repository)
    )

    val metrics     by reportsViewModel.metrics.collectAsState()
    val topRejected by reportsViewModel.topRejected.collectAsState()
    val topObserved by reportsViewModel.topObserved.collectAsState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(paddingValues)
    ) {
        val currentMetrics = metrics
        if (currentMetrics == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else {
            ReportsContent(
                metrics     = currentMetrics,
                topRejected = topRejected,
                topObserved = topObserved
            )
        }
    }
}

/**
 * Componente visual puro (Stateless) de la pantalla de Informes.
 */
@Composable
fun ReportsContent(
    metrics    : GlobalMetrics,
    topRejected: List<RankedItem>,
    topObserved: List<RankedItem>,
    modifier   : Modifier = Modifier
) {
    LazyColumn(
        modifier            = modifier.fillMaxSize(),
        contentPadding      = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ── Encabezado de la pantalla ──────────────────────────────────────────
        item {
            Text(
                text       = "Informes de Seguridad y Rendimiento",
                style      = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color      = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text  = "Métricas acumuladas a partir de todos los checklists pre y post inmersión registrados.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // ── Indicadores globales ───────────────────────────────────────────────
        item {
            MetricsCard(metrics = metrics)
        }

        // ── Top 3 Fallas ───────────────────────────────────────────────────────
        item {
            SectionTitle(title = "🔴  Top 3 Fallas Recurrentes", color = MaterialTheme.colorScheme.error)
        }
        item {
            if (topRejected.isEmpty()) {
                EmptyRankingMessage("No hay fallas registradas aún.")
            } else {
                RankingList(items = topRejected, accentColor = MaterialTheme.colorScheme.error)
            }
        }

        // ── Top 3 Observaciones ────────────────────────────────────────────────
        item {
            SectionTitle(title = "🟡  Top 3 Observaciones Frecuentes", color = MaterialTheme.aquaColors.warning)
        }
        item {
            if (topObserved.isEmpty()) {
                EmptyRankingMessage("No hay observaciones registradas aún.")
            } else {
                RankingList(items = topObserved, accentColor = MaterialTheme.aquaColors.warning)
            }
        }
    }
}

// ─── Tarjeta de métricas ──────────────────────────────────────────────────────

/**
 * Tarjeta con los tres indicadores de progreso de las métricas globales.
 */
@Composable
fun MetricsCard(metrics: GlobalMetrics) {
    Card(
        modifier  = Modifier.fillMaxWidth(),
        colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border    = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape     = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text       = "Resumen de Respuestas",
                style      = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color      = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(14.dp))

            MetricBar(
                label      = "Aprobados",
                count      = metrics.approvedCount,
                fraction   = metrics.approvedPercent,
                barColor   = MaterialTheme.aquaColors.success
            )
            Spacer(Modifier.height(12.dp))

            MetricBar(
                label      = "Rechazados",
                count      = metrics.rejectedCount,
                fraction   = metrics.rejectedPercent,
                barColor   = MaterialTheme.colorScheme.error
            )
            Spacer(Modifier.height(12.dp))

            MetricBar(
                label      = "Observaciones",
                count      = metrics.observationCount,
                fraction   = metrics.observationPercent,
                barColor   = MaterialTheme.aquaColors.warning
            )
        }
    }
}

/**
 * Fila con etiqueta, barra de progreso y porcentaje para una métrica individual.
 */
@Composable
fun MetricBar(
    label   : String,
    count   : Int,
    fraction: Float,
    barColor: Color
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
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text       = "$pct%  ($count)",
                style      = MaterialTheme.typography.bodySmall,
                color      = barColor,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress   = { fraction.coerceIn(0f, 1f) },
            modifier   = Modifier
                .fillMaxWidth()
                .height(10.dp),
            color      = barColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeCap  = StrokeCap.Round
        )
    }
}

// ─── Ranking de ítems ─────────────────────────────────────────────────────────

/**
 * Título de sección con color semántico de acento.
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
 */
@Composable
fun RankingList(items: List<RankedItem>, accentColor: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors   = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border   = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape    = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            items.forEachIndexed { index, item ->
                if (index > 0) {
                    HorizontalDivider(
                        color    = MaterialTheme.colorScheme.outline,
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
 */
@Composable
fun RankingRow(
    position   : Int,
    item       : RankedItem,
    accentColor: Color
) {
    Row(
        modifier          = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape    = RoundedCornerShape(6.dp),
            color    = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.size(28.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text       = "$position",
                    style      = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color      = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        Text(
            text     = item.questionText,
            style    = MaterialTheme.typography.bodySmall,
            color    = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )

        Spacer(Modifier.width(8.dp))

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = accentColor.copy(alpha = 0.2f)
        ) {
            Text(
                text       = "${item.count} ${if (item.count == 1) "vez" else "veces"}",
                style      = MaterialTheme.typography.labelSmall,
                color      = accentColor,
                fontWeight = FontWeight.Bold,
                modifier   = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
    }
}

/**
 * Mensaje mostrado cuando una lista de ranking no contiene elementos.
 */
@Composable
fun EmptyRankingMessage(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors   = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border   = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape    = RoundedCornerShape(12.dp)
    ) {
        Box(
            modifier         = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text  = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ─── Preview ─────────────────────────────────────────────────────────────────

@Preview(showBackground = true)
@Composable
fun ReportsContentPreview() {
    AquaCheckTheme {
        ReportsContent(
            metrics     = GlobalMetrics(
                totalAnswers       = 100,
                approvedCount      = 85,
                rejectedCount      = 10,
                observationCount   = 5,
                approvedPercent    = 0.85f,
                rejectedPercent    = 0.10f,
                observationPercent = 0.05f
            ),
            topRejected = listOf(
                RankedItem("¿El ERA tiene 200 bar?", 6),
                RankedItem("¿El umbilical está libre de dobleces?", 3),
                RankedItem("¿El casco tiene prueba hidrostática?", 1)
            ),
            topObserved = listOf(
                RankedItem("¿La visibilidad submarina supera los 5 metros?", 4),
                RankedItem("¿La temperatura del agua es superior a 8°C?", 1)
            )
        )
    }
}
