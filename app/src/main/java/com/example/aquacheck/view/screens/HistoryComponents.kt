package com.example.aquacheck.view.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.aquacheck.model.local.entities.AnswerStatus
import com.example.aquacheck.model.local.entities.ChecklistType
import com.example.aquacheck.model.local.entities.ImmersionStatus
import com.example.aquacheck.model.local.entities.displayName
import com.example.aquacheck.ui.theme.aquaColors
import com.example.aquacheck.viewmodel.HistoryAuditDetail
import com.example.aquacheck.viewmodel.HistoryEntry
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Componentes de interfaz de usuario de soporte para la pantalla de Historial y Auditoría.
 *
 * Desacoplados de [HistoryScreen.kt] para cumplir con el Principio de Responsabilidad Única (SRP).
 * Consumen exclusivamente tokens dinámicos de [MaterialTheme.colorScheme] y [MaterialTheme.aquaColors].
 */

// ─── Tarjeta de Entrada de Historial ─────────────────────────────────────────

/**
 * Tarjeta individual que representa una inmersión en la lista del historial.
 *
 * @param entry La entrada combinada del historial con plan y registro.
 * @param onClick Callback invocado al pulsar la tarjeta o el botón de detalle.
 */
@Composable
fun HistoryCard(
    entry  : HistoryEntry,
    onClick: () -> Unit = {}
) {
    val isFullCycle = entry.record?.type == ChecklistType.POST
    val (statusBg, statusFg) = when (entry.plan.status) {
        ImmersionStatus.FINALIZADA  -> MaterialTheme.aquaColors.successContainer to MaterialTheme.aquaColors.onSuccessContainer
        ImmersionStatus.EN_CURSO    -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        ImmersionStatus.PLANIFICADA -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
    }
    val statusIcon = when (entry.plan.status) {
        ImmersionStatus.FINALIZADA  -> Icons.Default.Check
        ImmersionStatus.EN_CURSO    -> Icons.AutoMirrored.Filled.List
        ImmersionStatus.PLANIFICADA -> Icons.Default.DateRange
    }
    val statusLabel = when (entry.plan.status) {
        ImmersionStatus.FINALIZADA  -> if (isFullCycle) "Ciclo completo" else "Finalizada"
        ImmersionStatus.EN_CURSO    -> "En curso"
        ImmersionStatus.PLANIFICADA -> "Planificada"
    }

    OutlinedCard(
        onClick   = onClick,
        modifier  = Modifier.fillMaxWidth(),
        border    = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.outlinedCardElevation(defaultElevation = 1.dp),
        colors    = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    // Ubicación y faena
                    Text(
                        text       = entry.plan.location,
                        style      = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color      = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text  = "${entry.plan.workType}  ·  ${entry.plan.immersionLevel.displayName()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(6.dp))

                    // Fecha del registro
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector        = Icons.Default.DateRange,
                            contentDescription = null,
                            tint               = MaterialTheme.colorScheme.primary,
                            modifier           = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text  = "Fecha: ${entry.plan.date}  ·  Duración: ${entry.plan.durationMinutes} min",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Supervisor o firmante
                    entry.record?.let { rec ->
                        Spacer(Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector        = Icons.Default.Person,
                                contentDescription = null,
                                tint               = MaterialTheme.colorScheme.primary,
                                modifier           = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text  = "Firmado: ${rec.supervisorSignature}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (rec.responsibilityAccepted) {
                            Spacer(Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector        = Icons.Default.Check,
                                    contentDescription = null,
                                    tint               = MaterialTheme.aquaColors.success,
                                    modifier           = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text  = "Declaración jurada DIRECTEMAR aceptada",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.aquaColors.success
                                )
                            }
                        }
                    }

                    if (entry.record == null) {
                        Spacer(Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector        = Icons.Default.DateRange,
                                contentDescription = null,
                                tint               = MaterialTheme.colorScheme.primary,
                                modifier           = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text  = "Checklist pendiente de ejecución",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(Modifier.width(8.dp))

                // Badge de estado operativo con semantic containers
                Card(
                    colors = CardDefaults.cardColors(containerColor = statusBg),
                    shape  = RoundedCornerShape(20.dp)
                ) {
                    Row(
                        modifier          = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector        = statusIcon,
                            contentDescription = null,
                            tint               = statusFg,
                            modifier           = Modifier.size(12.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text       = statusLabel,
                            style      = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color      = statusFg
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Text(
                    text  = entry.record?.let { "Registrado: ${formatTimestamp(it.timestamp)}" } ?: "Sin fecha de firma",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                TextButton(onClick = onClick) {
                    Text(
                        text       = "Ver Auditoría DIRECTEMAR ➜",
                        style      = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color      = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

// ─── Diálogo Modal de Detalle de Auditoría DIRECTEMAR ─────────────────────────

/**
 * Diálogo modal que despliega la auditoría forense inmutable de una inmersión:
 * - Datos del plan de buceo y tipo de faena.
 * - Dotación de buceo, firma del supervisor y declaración jurada.
 * - Respuestas ítem por ítem con estado (Aprobado/Rechazado/Observación), justificaciones y fotos.
 */
@Composable
fun HistoryDetailDialog(
    detail   : HistoryAuditDetail,
    onDismiss: () -> Unit
) {
    val plan = detail.entry.plan
    val record = detail.entry.record
    val answers = detail.answers

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor   = MaterialTheme.colorScheme.surface,
        title = {
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text       = "Auditoría Inmersión #${plan.id}",
                        style      = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color      = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text  = "Registro oficial DIRECTEMAR",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector        = Icons.Default.Close,
                        contentDescription = "Cerrar",
                        tint               = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            LazyColumn(
                modifier            = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Cabecera de la inmersión
                item {
                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth(),
                        colors   = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border   = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text       = "📍 ${plan.location}",
                                style      = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color      = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text  = "⚙️ ${plan.workType}  ·  ${plan.immersionLevel.displayName()}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text  = "📅 Fecha: ${plan.date}  ·  ⏱ ${plan.durationMinutes} min",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text  = "🤿 Equipo: ${plan.assignedEquipment}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(6.dp))

                            val (statusText, statusBg, statusColor) = when (plan.status) {
                                ImmersionStatus.FINALIZADA  -> Triple("FINALIZADA", MaterialTheme.aquaColors.successContainer, MaterialTheme.aquaColors.onSuccessContainer)
                                ImmersionStatus.EN_CURSO    -> Triple("EN CURSO", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                                ImmersionStatus.PLANIFICADA -> Triple("PLANIFICADA", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                            }
                            Card(
                                colors = CardDefaults.cardColors(containerColor = statusBg),
                                shape  = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text       = "  $statusText  ",
                                    style      = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color      = statusColor,
                                    modifier   = Modifier.padding(vertical = 2.dp, horizontal = 4.dp)
                                )
                            }
                        }
                    }
                }

                // 2. Dotación, Firmas y Declaración Jurada
                item {
                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth(),
                        colors   = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border   = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text       = "👥 Dotación y Certificación",
                                style      = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color      = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(6.dp))

                            Text(
                                text       = "Supervisor:",
                                style      = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color      = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text  = record?.supervisorSignature ?: "No registrado aún",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(Modifier.height(4.dp))
                            Text(
                                text       = "Dotación de Buzos:",
                                style      = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color      = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text  = record?.diverSignature ?: "No registrada aún",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(Modifier.height(6.dp))
                            val accepted = record?.responsibilityAccepted == true
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector        = if (accepted) Icons.Default.CheckCircle else Icons.Default.Warning,
                                    contentDescription = null,
                                    tint               = if (accepted) MaterialTheme.aquaColors.success else MaterialTheme.aquaColors.warning,
                                    modifier           = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text       = if (accepted) "Declaración jurada firmada" else "Sin declaración jurada",
                                    style      = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color      = if (accepted) MaterialTheme.aquaColors.success else MaterialTheme.aquaColors.warning
                                )
                            }
                        }
                    }
                }

                // 3. Respuestas Detalladas del Checklist
                item {
                    Text(
                        text       = "📋 Respuestas del Checklist (${answers.size} ítems)",
                        style      = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color      = MaterialTheme.colorScheme.primary
                    )
                }

                if (answers.isEmpty()) {
                    item {
                        Text(
                            text  = if (record == null) "Esta inmersión está planificada; el checklist aún no ha sido completado." else "No se encontraron respuestas para este registro.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    items(answers) { ans ->
                        val (ansLabel, ansBg, ansFg) = when (ans.status) {
                            AnswerStatus.APROBADO    -> Triple("Aprobado", MaterialTheme.aquaColors.successContainer, MaterialTheme.aquaColors.onSuccessContainer)
                            AnswerStatus.RECHAZADO   -> Triple("Rechazado", MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.onErrorContainer)
                            AnswerStatus.OBSERVACION -> Triple("Observación", MaterialTheme.aquaColors.warningContainer, MaterialTheme.aquaColors.onWarningContainer)
                        }
                        OutlinedCard(
                            modifier = Modifier.fillMaxWidth(),
                            colors   = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border   = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier              = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment     = Alignment.Top
                                ) {
                                    Text(
                                        text       = ans.questionText,
                                        style      = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color      = MaterialTheme.colorScheme.onSurface,
                                        modifier   = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = ansBg),
                                        shape  = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text       = ansLabel,
                                            style      = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color      = ansFg,
                                            modifier   = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                if (!ans.evidenceOrObservation.isNullOrBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text  = "💬 ${ans.evidenceOrObservation}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                if (ans.hasPhoto) {
                                    Spacer(Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector        = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint               = MaterialTheme.aquaColors.success,
                                            modifier           = Modifier.size(14.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text       = "Evidencia fotográfica adjuntada",
                                            style      = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color      = MaterialTheme.aquaColors.success
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors  = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor   = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text("Cerrar", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            val ctx = androidx.compose.ui.platform.LocalContext.current
            OutlinedButton(
                onClick = {
                    com.example.aquacheck.utils.PdfReportGenerator.generateAndShareFaenaPdf(ctx, detail)
                }
            ) {
                Text("📄 Informe PDF", fontWeight = FontWeight.SemiBold)
            }
        }
    )
}

// ─── Helpers ─────────────────────────────────────────────────────────────────

/**
 * Convierte un timestamp Unix (milisegundos) a una cadena de texto legible.
 * Por ejemplo: "17/09/2026 14:30".
 */
fun formatTimestamp(timestampMs: Long): String {
    val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    return sdf.format(Date(timestampMs))
}
