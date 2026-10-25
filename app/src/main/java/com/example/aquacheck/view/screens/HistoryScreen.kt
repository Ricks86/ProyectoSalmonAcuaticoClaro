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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aquacheck.model.local.entities.AnswerStatus
import com.example.aquacheck.model.local.entities.ChecklistRecord
import com.example.aquacheck.model.local.entities.ChecklistType
import com.example.aquacheck.model.local.entities.ImmersionLevel
import com.example.aquacheck.model.local.entities.ImmersionPlan
import com.example.aquacheck.model.local.entities.ImmersionStatus
import com.example.aquacheck.model.local.entities.User
import com.example.aquacheck.model.local.entities.UserRole
import com.example.aquacheck.model.local.entities.displayName
import com.example.aquacheck.model.repository.AquaCheckRepository
import com.example.aquacheck.ui.theme.AquaCheckTheme
import com.example.aquacheck.ui.theme.AquaDanger
import com.example.aquacheck.ui.theme.AquaNavy
import com.example.aquacheck.ui.theme.AquaOrange
import com.example.aquacheck.ui.theme.AquaSuccess
import com.example.aquacheck.ui.theme.AquaSurface
import com.example.aquacheck.ui.theme.AquaSurfaceVariant
import com.example.aquacheck.ui.theme.AquaWarning
import com.example.aquacheck.viewmodel.HistoryAuditDetail
import com.example.aquacheck.viewmodel.HistoryEntry
import com.example.aquacheck.viewmodel.HistoryViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ─── Opciones de Filtro por Estado (Sprint 10: IE 2.2.2) ──────────────────────

private val statusFilterOptions = listOf(
    "Todas"        to null,
    "Planificadas" to ImmersionStatus.PLANIFICADA,
    "En Curso"     to ImmersionStatus.EN_CURSO,
    "Finalizadas"  to ImmersionStatus.FINALIZADA
)

// ─── Pantalla Historial (Stateful) ────────────────────────────────────────────

/**
 * Pantalla del Historial y Auditoría de Inmersiones.
 *
 * Cumple con el Principio de Desacoplamiento MVVM y el indicador IE 2.2.2:
 * - Toda la lógica de filtrado reactivo combinado reside en [HistoryViewModel].
 * - Observa [HistoryViewModel.entries] mediante `collectAsState()`.
 * - Permite abrir la visualización de detalle y auditoría en un diálogo modal ([HistoryDetailDialog]).
 *
 * @param repository Repositorio de datos para el ViewModel.
 * @param loggedInUser Usuario activo. Determina las reglas de visibilidad RBAC.
 * @param paddingValues Insets entregados por el Scaffold contenedor en [AppNavigation].
 */
@Composable
fun HistoryScreen(
    repository   : AquaCheckRepository,
    loggedInUser : User,
    paddingValues: PaddingValues = PaddingValues()
) {
    val viewModel: HistoryViewModel = viewModel(
        factory = HistoryViewModel.Factory(repository, loggedInUser)
    )
    val entries              by viewModel.entries.collectAsState()
    val searchQuery          by viewModel.searchQuery.collectAsState()
    val selectedStatusFilter by viewModel.selectedStatusFilter.collectAsState()
    val selectedDetail       by viewModel.selectedDetail.collectAsState()

    HistoryContent(
        entries              = entries,
        searchQuery          = searchQuery,
        selectedStatusFilter = selectedStatusFilter,
        selectedDetail       = selectedDetail,
        loggedInUser         = loggedInUser,
        paddingValues        = paddingValues,
        onQueryChange        = viewModel::onSearchQueryChange,
        onStatusFilterChange = viewModel::onStatusFilterChange,
        onSelectEntry        = viewModel::selectEntryForDetail,
        onDismissDetail      = viewModel::clearSelectedDetail
    )
}

// ─── Contenido Visual (Stateless) ────────────────────────────────────────────

/**
 * Componente visual puro del Historial. Stateless.
 *
 * Estructura:
 * 1. Encabezado con contextualización por rol (Buzo vs Supervisor/Admin).
 * 2. Barra de búsqueda con ícono de lupa y botón para limpiar texto (`Clear`).
 * 3. Fila de `FilterChip` de Material 3 para filtrado combinado por estado.
 * 4. Contador de resultados y estado vacío amigable (Empty State).
 * 5. Listado reactivo de tarjetas [HistoryCard] con acceso a detalle.
 * 6. Diálogo modal de auditoría [HistoryDetailDialog] al seleccionar una inmersión.
 */
@Composable
fun HistoryContent(
    entries             : List<HistoryEntry>,
    searchQuery         : String,
    selectedStatusFilter: ImmersionStatus?,
    selectedDetail      : HistoryAuditDetail?,
    loggedInUser        : User,
    paddingValues       : PaddingValues = PaddingValues(),
    onQueryChange       : (String) -> Unit,
    onStatusFilterChange: (ImmersionStatus?) -> Unit,
    onSelectEntry       : (HistoryEntry) -> Unit,
    onDismissDetail     : () -> Unit
) {
    // Si hay una inmersión seleccionada para auditoría, renderizar el diálogo modal
    if (selectedDetail != null) {
        HistoryDetailDialog(
            detail    = selectedDetail,
            onDismiss = onDismissDetail
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(16.dp))

        // Encabezado
        Text(
            text       = "Historial de faenas",
            style      = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text  = when (loggedInUser.role) {
                UserRole.BUZO, UserRole.BUZO_DE_EMERGENCIA -> "Mostrando tus faenas realizadas"
                else -> "Vista completa del centro acuícola"
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(14.dp))

        // ── Barra de búsqueda con lupa y botón para limpiar texto ─────────────
        OutlinedTextField(
            value         = searchQuery,
            onValueChange = onQueryChange,
            label         = { Text("Buscar por jaula, sector, faena o supervisor…") },
            modifier      = Modifier.fillMaxWidth(),
            singleLine    = true,
            leadingIcon   = {
                Icon(
                    imageVector        = Icons.Default.Search,
                    contentDescription = "Buscar",
                    tint               = AquaOrange
                )
            },
            trailingIcon  = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(
                            imageVector        = Icons.Default.Close,
                            contentDescription = "Limpiar texto",
                            tint               = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            colors        = OutlinedTextFieldDefaults.colors(
                focusedBorderColor   = AquaOrange,
                unfocusedBorderColor = AquaSurfaceVariant,
                focusedLabelColor    = AquaOrange,
                cursorColor          = AquaOrange
            )
        )

        Spacer(Modifier.height(10.dp))

        // ── Filtro combinado por Estado (FilterChips) ─────────────────────────
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(statusFilterOptions) { (label, status) ->
                val isSelected = selectedStatusFilter == status
                FilterChip(
                    selected = isSelected,
                    onClick  = { onStatusFilterChange(status) },
                    label    = { Text(label, style = MaterialTheme.typography.labelMedium) },
                    colors   = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AquaOrange.copy(alpha = 0.2f),
                        selectedLabelColor     = AquaOrange
                    ),
                    border   = FilterChipDefaults.filterChipBorder(
                        enabled             = true,
                        selected            = isSelected,
                        borderColor         = AquaSurfaceVariant,
                        selectedBorderColor = AquaOrange
                    )
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // ── Contador sutil de resultados y botón para restablecer filtros ─────
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Text(
                text  = "Mostrando ${entries.size} ${if (entries.size == 1) "inmersión" else "inmersiones"}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (searchQuery.isNotBlank() || selectedStatusFilter != null) {
                TextButton(
                    onClick        = {
                        onQueryChange("")
                        onStatusFilterChange(null)
                    },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text  = "Restablecer filtros",
                        style = MaterialTheme.typography.labelSmall,
                        color = AquaOrange
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // ── Lista de entradas o estado vacío ──────────────────────────────────
        if (entries.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector        = Icons.AutoMirrored.Filled.List,
                        contentDescription = null,
                        tint               = AquaSurfaceVariant,
                        modifier           = Modifier.size(48.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text  = "Sin coincidencias en el historial",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text  = if (searchQuery.isNotBlank() || selectedStatusFilter != null) {
                            "No se encontraron inmersiones con los criterios seleccionados."
                        } else {
                            "Las faenas aparecerán aquí una vez registradas."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding      = PaddingValues(bottom = 24.dp)
            ) {
                items(entries) { entry ->
                    HistoryCard(
                        entry   = entry,
                        onClick = { onSelectEntry(entry) }
                    )
                }
            }
        }
    }
}

// ─── Tarjeta de historial ─────────────────────────────────────────────────────

/**
 * Tarjeta que representa una [HistoryEntry].
 *
 * Al ser pulsada, abre el diálogo de auditoría completa de la inmersión.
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
    val statusColor = when (entry.plan.status) {
        ImmersionStatus.FINALIZADA  -> AquaSuccess
        ImmersionStatus.EN_CURSO    -> AquaWarning
        ImmersionStatus.PLANIFICADA -> AquaOrange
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
        onClick  = onClick,
        modifier = Modifier.fillMaxWidth(),
        border   = BorderStroke(1.dp, statusColor.copy(alpha = 0.5f)),
        colors   = CardDefaults.outlinedCardColors(containerColor = AquaSurface)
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
                        fontWeight = FontWeight.Bold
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
                            tint               = AquaOrange,
                            modifier           = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text  = "Fecha: ${entry.plan.date}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (entry.record != null) {
                        // Timestamp del chequeo formateado
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector        = Icons.Default.Person,
                                contentDescription = null,
                                tint               = AquaOrange,
                                modifier           = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text  = "Chequeo: ${formatTimestamp(entry.record.timestamp)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Autorización digital (DIRECTEMAR)
                        if (entry.record.supervisorSignature.isNotBlank()) {
                            Spacer(Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector        = Icons.Default.Check,
                                    contentDescription = null,
                                    tint               = AquaSuccess,
                                    modifier           = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text  = "Autorizado: ${entry.record.supervisorSignature}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        // Plan sin chequeo aún
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector        = Icons.Default.DateRange,
                                contentDescription = null,
                                tint               = AquaOrange,
                                modifier           = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text  = "Inmersión planificada (pendiente de chequeo)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Indicador visual de estado
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector        = statusIcon,
                        contentDescription = statusLabel,
                        tint               = statusColor,
                        modifier           = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text  = statusLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor
                    )
                }
            }

            // Botón interactivo de detalle
            Spacer(Modifier.height(8.dp))
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text       = "Ver auditoría y detalle →",
                    style      = MaterialTheme.typography.labelSmall,
                    color      = AquaOrange,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// ─── Diálogo de Detalle y Auditoría de Inmersión (Sprint 10: IE 2.2.2) ─────────

/**
 * Diálogo modal que despliega la auditoría completa de una inmersión seleccionada:
 * - Cabecera con ubicación, fecha, tipo de faena y estado.
 * - Dotación de buceo, firmas digitales certificadas y badge de Declaración Jurada.
 * - Lista de ítems del checklist evaluados con sus veredictos, observaciones y evidencias.
 *
 * @param detail Información combinada de la inmersión y respuestas del checklist.
 * @param onDismiss Callback para cerrar el diálogo.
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
        containerColor   = AquaNavy,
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
                        color      = AquaOrange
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
                        colors   = CardDefaults.outlinedCardColors(containerColor = AquaSurface),
                        border   = BorderStroke(1.dp, AquaSurfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text       = "📍 ${plan.location}",
                                style      = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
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
                                ImmersionStatus.FINALIZADA  -> Triple("FINALIZADA", AquaSuccess.copy(alpha = 0.2f), AquaSuccess)
                                ImmersionStatus.EN_CURSO    -> Triple("EN CURSO", AquaWarning.copy(alpha = 0.2f), AquaWarning)
                                ImmersionStatus.PLANIFICADA -> Triple("PLANIFICADA", AquaOrange.copy(alpha = 0.2f), AquaOrange)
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
                        colors   = CardDefaults.outlinedCardColors(containerColor = AquaSurface),
                        border   = BorderStroke(1.dp, AquaSurfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text       = "👥 Dotación y Certificación",
                                style      = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color      = AquaOrange
                            )
                            Spacer(Modifier.height(6.dp))

                            Text(
                                text  = "Supervisor a Cargo:",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text       = record?.supervisorSignature?.ifBlank { "Sin firma registrada" } ?: "Pendiente de ejecución",
                                style      = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )

                            Spacer(Modifier.height(4.dp))

                            Text(
                                text  = "Buzo(s) Evaluado(s):",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text       = record?.diverSignature?.ifBlank { "Sin buzos registrados" } ?: "Dotación del plan",
                                style      = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )

                            Spacer(Modifier.height(8.dp))

                            // Badge de Declaración Jurada
                            val accepted = record?.responsibilityAccepted == true
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector        = if (accepted) Icons.Default.CheckCircle else Icons.Default.Warning,
                                    contentDescription = null,
                                    tint               = if (accepted) AquaSuccess else AquaWarning,
                                    modifier           = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text       = if (accepted) "Declaración Jurada DIRECTEMAR Aceptada" else "Sin declaración jurada",
                                    style      = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color      = if (accepted) AquaSuccess else AquaWarning
                                )
                            }
                        }
                    }
                }

                // 3. Resumen del Checklist de Seguridad
                item {
                    Text(
                        text       = "📋 Respuestas del Checklist (${answers.size} ítems)",
                        style      = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color      = AquaOrange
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
                        val (ansLabel, ansColor) = when (ans.status) {
                            AnswerStatus.APROBADO    -> "Aprobado" to AquaSuccess
                            AnswerStatus.RECHAZADO   -> "Rechazado" to AquaDanger
                            AnswerStatus.OBSERVACION -> "Observación" to AquaWarning
                        }
                        OutlinedCard(
                            modifier = Modifier.fillMaxWidth(),
                            colors   = CardDefaults.outlinedCardColors(containerColor = AquaSurface),
                            border   = BorderStroke(1.dp, ansColor.copy(alpha = 0.35f))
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
                                        modifier   = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = ansColor.copy(alpha = 0.2f)),
                                        shape  = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text       = ansLabel,
                                            style      = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color      = ansColor,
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
                                            tint               = AquaSuccess,
                                            modifier           = Modifier.size(14.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text       = "Evidencia fotográfica adjuntada",
                                            style      = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color      = AquaSuccess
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
                colors  = ButtonDefaults.buttonColors(containerColor = AquaOrange)
            ) {
                Text("Cerrar", fontWeight = FontWeight.Bold)
            }
        }
    )
}

// ─── Helpers ─────────────────────────────────────────────────────────────────

/**
 * Convierte un timestamp Unix (milisegundos) a una cadena de texto legible.
 * Por ejemplo: "17/09/2026 14:30".
 */
private fun formatTimestamp(timestampMs: Long): String {
    val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    return sdf.format(Date(timestampMs))
}

// ─── Preview ─────────────────────────────────────────────────────────────────

@Preview(showBackground = true)
@Composable
fun HistoryContentPreview() {
    AquaCheckTheme {
        val mockPlan = ImmersionPlan(
            id = 1, date = "2026-09-16", location = "Jaula 5 — Sector C",
            assignedEquipment = "DESCO X", workType = "Cosecha",
            immersionLevel = ImmersionLevel.COMERCIAL, navyApproved = true,
            durationMinutes = 75, tableRecommendations = "US Navy",
            templateId = 1, status = ImmersionStatus.FINALIZADA
        )
        val mockRecord = ChecklistRecord(
            id = 1, immersionPlanId = 1, diverId = 1, supervisorId = 3,
            type = ChecklistType.POST, timestamp = System.currentTimeMillis(),
            supervisorSignature = "Juan Pérez (Supervisor)",
            diverSignature = "Pedro Soto (Buzo Comercial)",
            responsibilityAccepted = true
        )
        HistoryContent(
            entries              = listOf(HistoryEntry(mockPlan, mockRecord)),
            searchQuery          = "",
            selectedStatusFilter = null,
            selectedDetail       = null,
            loggedInUser         = User(3, "María González", UserRole.SUPERVISOR),
            onQueryChange        = {},
            onStatusFilterChange = {},
            onSelectEntry        = {},
            onDismissDetail      = {}
        )
    }
}

