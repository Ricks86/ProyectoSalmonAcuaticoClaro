package com.example.aquacheck.view.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aquacheck.model.local.entities.AnswerStatus
import com.example.aquacheck.model.local.entities.ChecklistType
import com.example.aquacheck.model.local.entities.ImmersionPlan
import com.example.aquacheck.model.local.entities.ImmersionStatus
import com.example.aquacheck.model.local.entities.TemplateItem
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
 * @param onNavigateBack Callback invocado al presionar el botón atrás en la barra superior.
 * @param onFinish Callback invocado tras confirmar el checklist. Navega al Dashboard.
 */
@Composable
fun ChecklistScreen(
    repository    : AquaCheckRepository,
    planId        : Int,
    checklistType : ChecklistType,
    supervisorId  : Int,
    diverId       : Int,
    onNavigateBack: () -> Unit = {},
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

    // Variable reactiva para recordar qué ítem disparó la captura o selección multimedia
    var currentMediaItemId by remember { mutableStateOf<Int?>(null) }

    // ── Recurso Nativo 2A: Selector de imágenes nativo de Android (Photo Picker) ──
    // Contrato PickVisualMedia: no requiere permisos de almacenamiento en el AndroidManifest.
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        val itemId = currentMediaItemId
        if (uri != null && itemId != null) {
            viewModel.setPhotoUri(itemId, uri.toString())
        }
    }

    // ── Recurso Nativo 2B: Captura rápida de cámara (TakePicturePreview) ──────────
    // Contrato TakePicturePreview: retorna un Bitmap en memoria sin requerir FileProvider.
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        val itemId = currentMediaItemId
        if (bitmap != null && itemId != null) {
            viewModel.setPhotoBitmap(itemId, bitmap)
        }
    }

    // Navegar al Dashboard cuando el checklist sea confirmado exitosamente.
    LaunchedEffect(confirmed) {
        if (confirmed) {
            viewModel.onConfirmHandled()
            onFinish()
        }
    }

    val currentPlan = plan
    if (currentPlan == null) {
        // Estado de carga: muestra un indicador reactivo mientras el Flow de Room resuelve el plan asíncronamente.
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = AquaOrange)
        }
        return
    }

    ChecklistContent(
        plan             = currentPlan,
        checklistType    = checklistType,
        items            = items,
        answers          = answers,
        onUpdateAnswer   = { itemId, status -> viewModel.updateAnswer(itemId, status) },
        onPickPhoto      = { itemId ->
            currentMediaItemId = itemId
            photoPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        },
        onTakePhoto      = { itemId ->
            currentMediaItemId = itemId
            cameraLauncher.launch(null)
        },
        onNavigateBack   = onNavigateBack,
        onConfirm        = { viewModel.confirmChecklist() }
    )
}

// ─── Contenido Visual (Stateless) ────────────────────────────────────────────

/**
 * Componente visual puro del Checklist Digital. Stateless.
 *
 * Renderiza la lista completa de ítems de la plantilla, permitiendo al Supervisor
 * evaluar cada uno y adjuntar evidencia fotográfica real mediante recursos nativos.
 *
 * @param plan El plan cuyo contexto se muestra en el encabezado.
 * @param checklistType Indica si es Pre o Post para el título del formulario.
 * @param items Lista de preguntas de seguridad cargadas desde la plantilla.
 * @param answers Mapa de borradores indexado por [TemplateItem.id].
 * @param onUpdateAnswer Callback al seleccionar un [AnswerStatus] para un ítem.
 * @param onPickPhoto Callback para abrir el Photo Picker nativo del sistema para un ítem.
 * @param onTakePhoto Callback para abrir la cámara nativa y capturar un Bitmap para un ítem.
 * @param onNavigateBack Callback para volver a la pantalla anterior.
 * @param onConfirm Callback al presionar "Firmar y Confirmar Checklist".
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChecklistContent(
    plan           : ImmersionPlan,
    checklistType  : ChecklistType,
    items          : List<TemplateItem>,
    answers        : Map<Int, DraftAnswer>,
    onUpdateAnswer : (Int, AnswerStatus) -> Unit,
    onPickPhoto    : (Int) -> Unit,
    onTakePhoto    : (Int) -> Unit,
    onNavigateBack : () -> Unit = {},
    onConfirm      : () -> Unit
) {
    val checklistTitle = when (checklistType) {
        ChecklistType.PRE  -> "Chequeo Pre-Inmersión"
        ChecklistType.POST -> "Chequeo Post-Inmersión"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text       = checklistTitle,
                        fontWeight = FontWeight.Bold,
                        color      = AquaOrange
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector        = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint               = AquaOrange
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AquaNavy
                )
            )
        },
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
            modifier       = Modifier
                .fillMaxSize()
                .padding(innerPadding),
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

            // ── Ítems del checklist con recursos nativos ───────────────────────
            itemsIndexed(items) { index, item ->
                val draft = answers[item.id]
                ChecklistItemCard(
                    index          = index + 1,
                    item           = item,
                    draft          = draft,
                    onStatusSelect = { status -> onUpdateAnswer(item.id, status) },
                    onPickPhoto    = { onPickPhoto(item.id) },
                    onTakePhoto    = { onTakePhoto(item.id) }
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
 * - Botones nativos para captura con cámara (`TakePicturePreview`) y selección de galería (`PickVisualMedia`).
 * - Indicador visual en verde (icono de check + URI real o miniatura de Bitmap capturado).
 *
 * @param index Número de orden del ítem en la lista (para mostrar "1.", "2.", etc.).
 * @param item La pregunta de seguridad a evaluar.
 * @param draft El borrador de la respuesta actual (o `null` si no se respondió).
 * @param onStatusSelect Callback al seleccionar un estado para este ítem.
 * @param onPickPhoto Callback al presionar el botón de selección de galería (Photo Picker nativo).
 * @param onTakePhoto Callback al presionar el botón de captura rápida con cámara (Bitmap nativo).
 */
@Composable
fun ChecklistItemCard(
    index         : Int,
    item          : TemplateItem,
    draft         : DraftAnswer?,
    onStatusSelect: (AnswerStatus) -> Unit,
    onPickPhoto   : () -> Unit,
    onTakePhoto   : () -> Unit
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
                            enabled             = true,
                            selected            = draft?.status == status,
                            borderColor         = AquaSurfaceVariant,
                            selectedBorderColor = color
                        )
                    )
                }
            }

            // ── Sección de evidencia fotográfica (Recurso Nativo) ─────────────
            val hasEvidence = draft?.photoBitmap != null || draft?.mockImageUri != null
            if (item.requiresPhoto || hasEvidence) {
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = AquaSurfaceVariant)
                Spacer(Modifier.height(8.dp))

                if (hasEvidence) {
                    // Indicador visual en verde: evidencia capturada y vinculada
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier          = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector        = Icons.Default.Check,
                                contentDescription = "Foto adjuntada",
                                tint               = AquaSuccess,
                                modifier           = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))

                            if (draft?.photoBitmap != null) {
                                // Miniatura renderizada nativamente en Compose con asImageBitmap()
                                Image(
                                    bitmap             = draft.photoBitmap.asImageBitmap(),
                                    contentDescription = "Miniatura evidencia cámara",
                                    modifier           = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(6.dp)),
                                    contentScale       = ContentScale.Crop
                                )
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text       = "Cámara Nativa (Bitmap)",
                                        style      = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color      = AquaSuccess
                                    )
                                    Text(
                                        text       = draft.mockImageUri ?: "captura_camara.jpg",
                                        style      = MaterialTheme.typography.bodySmall,
                                        color      = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines   = 1,
                                        overflow   = TextOverflow.Ellipsis
                                    )
                                }
                            } else {
                                // Evidencia seleccionada con Photo Picker (URI del sistema)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text       = "Photo Picker (Galería)",
                                        style      = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color      = AquaSuccess
                                    )
                                    Text(
                                        text       = draft?.mockImageUri ?: "",
                                        style      = MaterialTheme.typography.bodySmall,
                                        color      = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines   = 1,
                                        overflow   = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        // Opciones para cambiar o reintentar la evidencia
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(
                                onClick        = onTakePhoto,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("Reintentar Foto", style = MaterialTheme.typography.labelSmall, color = AquaOrange)
                            }
                            TextButton(
                                onClick        = onPickPhoto,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("Cambiar de Galería", style = MaterialTheme.typography.labelSmall, color = AquaOrange)
                            }
                        }
                    }
                } else {
                    // Botones interactivos para captura nativa de evidencia
                    Column {
                        if (item.requiresPhoto) {
                            Text(
                                text       = "⚠️ Este ítem requiere evidencia fotográfica obligatoria",
                                style      = MaterialTheme.typography.labelSmall,
                                color      = AquaOrange
                            )
                            Spacer(Modifier.height(6.dp))
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier              = Modifier.fillMaxWidth()
                        ) {
                            // Botón 1: Cámara rápida nativa (TakePicturePreview)
                            Button(
                                onClick        = onTakePhoto,
                                colors         = ButtonDefaults.buttonColors(containerColor = AquaNavy),
                                shape          = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier       = Modifier.weight(1f)
                            ) {
                                Text("📷  Tomar Foto", style = MaterialTheme.typography.labelSmall)
                            }

                            // Botón 2: Selector nativo de fotos (PickVisualMedia)
                            Button(
                                onClick        = onPickPhoto,
                                colors         = ButtonDefaults.buttonColors(containerColor = AquaSurfaceVariant),
                                shape          = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier       = Modifier.weight(1f)
                            ) {
                                Text("🖼️  Galería", style = MaterialTheme.typography.labelSmall)
                            }
                        }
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
                2 to DraftAnswer(2, null, "content://media/picker/0")
            ),
            onUpdateAnswer = { _, _ -> },
            onPickPhoto    = {},
            onTakePhoto    = {},
            onNavigateBack = {},
            onConfirm      = {}
        )
    }
}
