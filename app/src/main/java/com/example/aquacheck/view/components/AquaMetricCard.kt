package com.example.aquacheck.view.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Tarjeta estándar de métrica o KPI reutilizable en todo el proyecto AquaCheck.
 *
 * Unifica la presentación visual de indicadores compactos (condiciones oceanográficas,
 * credenciales náuticas y métricas operativas) garantizando consistencia del Design System
 * y cumplimiento del principio DRY entre pantallas (Dashboard, Perfil, etc.).
 *
 * @param title Etiqueta o título superior del indicador (ej. "Temp. Agua", "Matrícula Armada").
 * @param value Valor principal destacado (ej. "9.5°C", "DIRECTEMAR", "Al día").
 * @param subtitle Subtexto descriptivo opcional en tipografía reducida (ej. "DIRECTEMAR", "Registrado").
 * @param valueColor Color semántico para destacar el valor (por defecto `MaterialTheme.colorScheme.primary`).
 * @param modifier Modificador de Compose para soportar pesos (`weight(1f)`) en filas y grids.
 */
@Composable
fun AquaMetricCard(
    title     : String,
    value     : String,
    subtitle  : String? = null,
    valueColor: Color = MaterialTheme.colorScheme.primary,
    modifier  : Modifier = Modifier
) {
    Card(
        modifier  = modifier,
        shape     = RoundedCornerShape(10.dp),
        colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border    = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier            = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text      = title,
                style     = MaterialTheme.typography.labelSmall,
                color     = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text       = value,
                style      = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color      = valueColor,
                textAlign  = TextAlign.Center
            )
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text      = subtitle,
                    style     = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color     = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
