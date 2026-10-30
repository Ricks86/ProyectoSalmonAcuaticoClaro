package com.example.aquacheck.view.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Modelo de datos para las tarjetas métricas del Dashboard.
 *
 * @property title Título de la tarjeta (ej. "En Curso", "Inmersiones Hoy").
 * @property count Número o valor cuantitativo destacado visualmente.
 * @property subtitle Texto secundario que contextualiza el contador.
 * @property accentColor Color de acento según la semántica del indicador.
 */
data class DashboardCardData(
    val title      : String,
    val count      : Int,
    val subtitle   : String,
    val accentColor: Color
)

/**
 * Tarjeta individual del grid de resumen del Dashboard.
 * Muestra un contador prominente y una descripción del estado de las faenas.
 */
@Composable
fun SummaryCard(
    data    : DashboardCardData,
    modifier: Modifier = Modifier
) {
    Card(
        modifier  = modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(12.dp),
        colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border    = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text       = data.count.toString(),
                style      = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.ExtraBold,
                color      = data.accentColor
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text       = data.title,
                style      = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color      = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text  = data.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Cuadrícula visual 2x2 para renderizar métricas operativas clave en el Dashboard.
 *
 * Centraliza la estructura de filas pareadas de dos columnas con pesos equivalentes,
 * eliminando la duplicación de diseño estructural en las vistas de Buzo y Supervisor/Administrador.
 */
@Composable
fun DashboardMetricGrid(
    item1   : DashboardCardData,
    item2   : DashboardCardData,
    item3   : DashboardCardData,
    item4   : DashboardCardData,
    modifier: Modifier = Modifier
) {
    Column(
        modifier            = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                SummaryCard(data = item1)
            }
            Box(modifier = Modifier.weight(1f)) {
                SummaryCard(data = item2)
            }
        }
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                SummaryCard(data = item3)
            }
            Box(modifier = Modifier.weight(1f)) {
                SummaryCard(data = item4)
            }
        }
    }
}
