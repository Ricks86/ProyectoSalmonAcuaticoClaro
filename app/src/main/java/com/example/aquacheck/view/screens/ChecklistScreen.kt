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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aquacheck.model.local.entities.AnswerStatus
import com.example.aquacheck.model.local.entities.ChecklistType
import com.example.aquacheck.model.local.entities.ImmersionPlan
import com.example.aquacheck.model.local.entities.ImmersionStatus
import com.example.aquacheck.model.local.entities.TemplateItem
import com.example.aquacheck.model.repository.AquaCheckRepository
import com.example.aquacheck.ui.theme.AquaCheckTheme
import com.example.aquacheck.ui.theme.AquaDanger
import com.example.aquacheck.ui.theme.AquaNavy
import com.example.aquacheck.ui.theme.AquaOrange
import com.example.aquacheck.ui.theme.AquaSuccess
import com.example.aquacheck.ui.theme.AquaSurface
import com.example.aquacheck.ui.theme.AquaSurfaceVariant
import com.example.aquacheck.ui.theme.AquaWarning
import com.example.aquacheck.viewmodel.ChecklistViewModel
import com.example.aquacheck.viewmodel.DraftAnswer

// ─── Pantalla Checklist (Stateful) ────────────────────────────────────────────

/**
 * Pantalla del Checklist Digital.
 *
 * Recibe los identificadores del contexto de ejecución y construye el [ChecklistViewModel]
 * con la fábrica correspondiente. Observa [ChecklistViewModel.checklistConfirmed] para
 * navegar al Dashboard automáticamente tras confirmar el chequeo.
 *
 * @param repository Repositorio de datos para el ViewModel.
 * @param planId Id del [ImmersionPlan] cuyo checklist se ejecutará.
 * @param checklistType Tipo de chequeo: [ChecklistType.PRE] o [ChecklistType.POST].
 * @param supervisorId Id del Supervisor que firma el chequeo.
 * @param diverId Id del Buzo inspeccionado.
 * @param onFinish Callback invocado tras confirmar el checklist. Navega al Dashboard.
 */
@Composable
fun ChecklistScreen(
    repository    : AquaCheckRepository,
    planId        : Int,
    checklistType : ChecklistType,
    supervisorId  : Int,
    diverId       : Int,
    onFinish      : () -> Unit
) {
    val viewModel: ChecklistViewModel = viewModel(
        factory = ChecklistViewModel.Factory(
            repository, planId, checklistType, supervisorId, diverId
        )
    )

    val plan      by viewModel.plan.collectAsState()
    val items     by viewModel.items.collectAsState()
    val answers   by viewModel.answers.collectAsState()
    val confirmed by viewModel.checklistConfirmed.collectAsState()

    // Navegar al Dashboard cuando el checklist sea confirmado exitosamente.
    LaunchedEffect(confirmed) {
        if (confirmed) {
            viewModel.onConfirmHandled()
            onFinish()
        }
    }

    if (plan == null) {
        // Estado de carga: muestra un indicador mientras Room resuelve el plan.
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = AquaOrange)
        }
        return
    }

    ChecklistContent(
        plan             = plan!!,
        checklistType    = checklistType,
        items            = items,
        answers          = answers,
        onUpdateAnswer   = { itemId, status -> viewModel.updateAnswer(itemId, status) },
        onAttachPhoto    = { itemId -> viewModel.attachMockPhoto(itemId) },
        onConfirm        = { viewModel.confirmChecklist() }
    )
}

// ─── Contenido Visual (Stateless) ────────────────────────────────────────────

/**
 * Componente visual puro del Checklist Digital. Stateless.
 *
 * Renderiza la lista completa de ítems de la plantilla, permitiendo al Supervisor
 * evaluar cada uno y adjuntar evidencia fotográfica simulada. El FAB de confirmación
 * queda visible mientras el Supervisor navega por la lista.
 *
 * @param plan El plan cuyo contexto se muestra en el encabezado.
 * @param checklistType Indica si es Pre o Post para el título del formulario.
 * @param items Lista de preguntas de seguridad cargadas desde la plantilla.
 * @param answers Mapa de borradores indexado por [TemplateItem.id].
 * @param onUpdateAnswer Callback al seleccionar un [AnswerStatus] para un ítem.
 * @param onAttachPhoto Callback al presionar el botón de evidencia fotográfica simulada.
 * @param onConfirm Callback al presionar "Firmar y Confirmar Checklist".
 */
@Composable
fun ChecklistContent(
    plan           : ImmersionPlan,
    checklistType  : ChecklistType,
    items          : List<TemplateItem>,
    answers        : Map<Int, DraftAnswer>,
    onUpdateAnswer : (Int, AnswerStatus) -> Unit,
    onAttachPhoto  : (Int) -> Unit,
    onConfirm      : () -> Unit
) {
    val checklistTitle = when (checklistType) {
        ChecklistType.PRE  -> "Chequeo Pre-Inmersión"
        ChecklistType.POST -> "Chequeo Post-Inmersión"
    }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick        = onConfirm,
                icon           = { Icon(Icons.Default.Check, contentDescription = null) },
                text           = { Text("Firmar y Confirmar", fontWeight = FontWeight.Bold) },
                containerColor = AquaOrange,
                contentColor   = MaterialTheme.colorScheme.onPrimary
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier       = Modifier.padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ── Encabezado del chequeo ────────────────────────────────────────
            item {
                ChecklistHeader(plan = plan, title = checklistTitle)
            }

            item { HorizontalDivider(color = AquaNavy) }

            if (items.isEmpty()) {
                item {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text  = "Este plan no tiene plantilla asociada.\nNo hay ítems que revisar.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // ── Ítems del checklist ───────────────────────────────────────────
            itemsIndexed(items) { index, item ->
                val draft = answers[item.id]
                ChecklistItemCard(
                    index          = index + 1,
                    item           = item,
                    draft          = draft,
                    onStatusSelect = { status -> onUpdateAnswer(item.id, status) },
                    onAttachPhoto  = { onAttachPhoto(item.id) }
                )
            }

            // Espacio para que el FAB no tape el último ítem
            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}

// ─── Encabezado del checklist ─────────────────────────────────────────────────

/**
 * Tarjeta de encabezado que contextualiza el chequeo en curso.
 * Muestra la ubicación, tipo de faena y estado actual del plan.
 */
@Composable
fun ChecklistHeader(plan: ImmersionPlan, title: String) {
    Card(
        modifier  = Modifier.fillMaxWidth(),
        colors    = CardDefaults.cardColors(containerColor = AquaNavy),
        shape     = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text       = title,
                style      = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color      = AquaOrange
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text  = "📍 ${plan.location}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text  = "⚙️ ${plan.workType}  ·  ${plan.immersionLevel.displayName()}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text  = "⏱ Duración estimada: ${plan.durationMinutes} min",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ─── Ítem individual del checklist ────────────────────────────────────────────

/**
 * Tarjeta de evaluación para un único [TemplateItem].
 *
 * Contiene:
 * - El enunciado de la pregunta numerado.
 * - Tres [FilterChip] de selección exclusiva para el estado ([AnswerStatus]).
 * - Un botón de cámara simulada si el ítem requiere foto o si el Supervisor desea agregarla.
 * - Un indicador visual de la foto adjuntada (nombre del archivo).
 *
 * @param index Número de orden del ítem en la lista (para mostrar "1.", "2.", etc.).
 * @param item La pregunta de seguridad a evaluar.
 * @param draft El borrador de la respuesta actual (o `null` si no se respondió).
 * @param onStatusSelect Callback al seleccionar un estado para este ítem.
 * @param onAttachPhoto Callback al presionar el botón de evidencia fotográfica simulada.
 */
@Composable
fun ChecklistItemCard(
    index         : Int,
    item          : TemplateItem,
    draft         : DraftAnswer?,
    onStatusSelect: (AnswerStatus) -> Unit,
    onAttachPhoto : () -> Unit
) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        border   = BorderStroke(
            width = 1.dp,
            color = when (draft?.status) {
                AnswerStatus.APROBADO   -> AquaSuccess
                AnswerStatus.RECHAZADO  -> AquaDanger
                AnswerStatus.OBSERVACION -> AquaWarning
                null                    -> AquaSurfaceVariant
            }
        ),
        colors = CardDefaults.outlinedCardColors(containerColor = AquaSurface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {

            // Enunciado de la pregunta
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    text       = "$index.",
                    style      = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color      = AquaOrange,
                    modifier   = Modifier.width(24.dp)
                )
                Text(
                    text  = item.questionText,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(Modifier.height(10.dp))

            // Chips de estado (selección exclusiva)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AnswerStatus.entries.forEach { status ->
                    val (label, color) = when (status) {
                        AnswerStatus.APROBADO    -> "Aprobado"   to AquaSuccess
                        AnswerStatus.RECHAZADO   -> "Rechazado"  to AquaDanger
                        AnswerStatus.OBSERVACION -> "Observación" to AquaWarning
                    }
                    FilterChip(
                        selected = draft?.status == status,
                        onClick  = { onStatusSelect(status) },
                        label    = {
                            Text(
                                text  = label,
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        colors   = FilterChipDefaults.filterChipColors(
                            selectedContainerColor  = color.copy(alpha = 0.2f),
                            selectedLabelColor      = color,
                            selectedLeadingIconColor = color
                        ),
                        border   = FilterChipDefaults.filterChipBorder(
                            enabled          = true,
                            selected         = draft?.status == status,
                            borderColor      = AquaSurfaceVariant,
                            selectedBorderColor = color
                        )
                    )
                }
            }

            // Sección de evidencia fotográfica
            if (item.requiresPhoto || draft?.mockImageUri != null) {
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = AquaSurfaceVariant)
                Spacer(Modifier.height(8.dp))

                if (draft?.mockImageUri != null) {
                    // Indicador visual: foto ya adjuntada
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector        = Icons.Default.Check,
                            contentDescription = "Foto adjuntada",
                            tint               = AquaSuccess,
                            modifier           = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text  = draft.mockImageUri,
                            style = MaterialTheme.typography.labelSmall,
                            color = AquaSuccess
                        )
                    }
                } else {
                    // Botón para simular la adjunción de foto
                    Button(
                        onClick  = onAttachPhoto,
                        colors   = ButtonDefaults.buttonColors(
                            containerColor = AquaSurfaceVariant
                        ),
                        shape    = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text  = "📷  Adjuntar evidencia",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }
    }
}

// ─── Preview ─────────────────────────────────────────────────────────────────

@Preview(showBackground = true)
@Composable
fun ChecklistContentPreview() {
    AquaCheckTheme {
        val mockPlan = ImmersionPlan(
            id = 1, date = "2026-09-18", location = "Jaula 12 — Sector B",
            assignedEquipment = "DESCO X", workType = "Cosecha",
            immersionLevel = com.example.aquacheck.model.local.entities.ImmersionLevel.COMERCIAL,
            navyApproved = true, durationMinutes = 90,
            tableRecommendations = "Tabla US Navy", templateId = 1,
            status = ImmersionStatus.PLANIFICADA
        )
        val mockItems = listOf(
            TemplateItem(1, 1, "¿El equipo de respiración está cargado?", false),
            TemplateItem(2, 1, "¿El sistema umbilical funciona?", true)
        )
        ChecklistContent(
            plan           = mockPlan,
            checklistType  = ChecklistType.PRE,
            items          = mockItems,
            answers        = mapOf(
                1 to DraftAnswer(1, AnswerStatus.APROBADO),
                2 to DraftAnswer(2, null, "evidencia_umbilical.png")
            ),
            onUpdateAnswer = { _, _ -> },
            onAttachPhoto  = {},
            onConfirm      = {}
        )
    }
}
