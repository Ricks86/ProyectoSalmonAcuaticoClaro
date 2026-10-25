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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.example.aquacheck.model.local.entities.User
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
 * Pantalla del Checklist Digital de Seguridad.
 *
 * Cumple con el Principio de Desacoplamiento MVVM y los indicadores IE 2.1.2 e IE 2.2.1:
 * - Toda la lógica de validación reside en [ChecklistViewModel].
 * - Firma digital automática conectada a la cuenta activa autenticada ([loggedInUser]).
 * - Resuelve dinámicamente la dotación de buzos asignada al plan desde la base de datos.
 * - Validación obligatoria de la Declaración Jurada de Responsabilidad del Supervisor (DIRECTEMAR).
 * - Registra evidencias multimedia nativas (`TakePicturePreview` y `PickVisualMedia`).
 *
 * @param repository Repositorio de datos para el ViewModel.
 * @param planId Id del [ImmersionPlan] cuyo checklist se ejecutará.
 * @param checklistType Tipo de chequeo: [ChecklistType.PRE] o [ChecklistType.POST].
 * @param loggedInUser Usuario autenticado actualmente en la app (Supervisor a cargo).
 * @param defaultDiverId Id por defecto de respaldo si no hay dotación asignada.
 * @param onNavigateBack Callback invocado al presionar el botón atrás en la barra superior.
 * @param onFinish Callback invocado tras confirmar el checklist. Navega al Dashboard.
 */
@Composable
fun ChecklistScreen(
    repository    : AquaCheckRepository,
    planId        : Int,
    checklistType : ChecklistType,
    loggedInUser  : User,
    defaultDiverId: Int = 1,
    onNavigateBack: () -> Unit = {},
    onFinish      : () -> Unit
) {
    val viewModel: ChecklistViewModel = viewModel(
        factory = ChecklistViewModel.Factory(
            repository, planId, checklistType, loggedInUser, defaultDiverId
        )
    )

    val plan                   by viewModel.plan.collectAsState()
    val items                  by viewModel.items.collectAsState()
    val answers                by viewModel.answers.collectAsState()
    val confirmed              by viewModel.checklistConfirmed.collectAsState()
    val supervisorSignature    by viewModel.supervisorSignature.collectAsState()
    val diverSignature         by viewModel.diverSignature.collectAsState()
    val supervisorSigError     by viewModel.supervisorSignatureError.collectAsState()
    val diverSigError          by viewModel.diverSignatureError.collectAsState()
    val responsibilityAccepted by viewModel.responsibilityAccepted.collectAsState()
    val responsibilityError    by viewModel.responsibilityError.collectAsState()
    val validationError        by viewModel.validationErrorMessage.collectAsState()

    var currentMediaItemId by remember { mutableStateOf<Int?>(null) }

    // ── Recurso Nativo 2A: Selector de imágenes nativo de Android (Photo Picker) ──
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        val itemId = currentMediaItemId
        if (uri != null && itemId != null) {
            viewModel.setPhotoUri(itemId, uri.toString())
        }
    }

    // ── Recurso Nativo 2B: Captura rápida de cámara (TakePicturePreview) ──────────
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        val itemId = currentMediaItemId
        if (bitmap != null && itemId != null) {
            viewModel.setPhotoBitmap(itemId, bitmap)
        }
    }

    // Navegar al Dashboard cuando el checklist sea confirmado exitosamente
    LaunchedEffect(confirmed) {
        if (confirmed) {
            viewModel.onConfirmHandled()
            onFinish()
        }
    }

    // ── Diálogo de Alerta de Validación (Sprint 8: IE 2.1.2) ───────────────────
    if (validationError != null) {
        AlertDialog(
            onDismissRequest = { viewModel.clearValidationErrorMessage() },
            title = {
                Text(
                    text       = "⚠️ Validación Requerida",
                    fontWeight = FontWeight.Bold,
                    color      = AquaOrange
                )
            },
            text = {
                Text(
                    text  = validationError ?: "",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(onClick = { viewModel.clearValidationErrorMessage() }) {
                    Text("Entendido", color = AquaOrange, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = AquaNavy
        )
    }

    val currentPlan = plan
    if (currentPlan == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = AquaOrange)
        }
        return
    }

    ChecklistContent(
        plan                        = currentPlan,
        checklistType               = checklistType,
        items                       = items,
        answers                     = answers,
        supervisorSignature         = supervisorSignature,
        diverSignature              = diverSignature,
        supervisorSigError          = supervisorSigError,
        diverSigError               = diverSigError,
        responsibilityAccepted      = responsibilityAccepted,
        responsibilityError         = responsibilityError,
        onUpdateAnswer              = { itemId, status -> viewModel.updateAnswer(itemId, status) },
        onObservationChange         = { itemId, text -> viewModel.setObservation(itemId, text) },
        onSupervisorSignatureChange = { viewModel.setSupervisorSignature(it) },
        onDiverSignatureChange      = { viewModel.setDiverSignature(it) },
        onResponsibilityChange      = { viewModel.setResponsibilityAccepted(it) },
        onPickPhoto                 = { itemId ->
            currentMediaItemId = itemId
            photoPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        },
        onTakePhoto                 = { itemId ->
            currentMediaItemId = itemId
            cameraLauncher.launch(null)
        },
        onNavigateBack              = onNavigateBack,
        onConfirm                   = { viewModel.confirmChecklist() }
    )
}

// ─── Contenido Visual (Stateless) ────────────────────────────────────────────

/**
 * Componente visual puro del Checklist Digital. Stateless.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChecklistContent(
    plan                       : ImmersionPlan,
    checklistType              : ChecklistType,
    items                      : List<TemplateItem>,
    answers                    : Map<Int, DraftAnswer>,
    supervisorSignature        : String = "",
    diverSignature             : String = "",
    supervisorSigError         : String? = null,
    diverSigError              : String? = null,
    responsibilityAccepted     : Boolean = false,
    responsibilityError        : String? = null,
    onUpdateAnswer             : (Int, AnswerStatus) -> Unit,
    onObservationChange        : (Int, String) -> Unit = { _, _ -> },
    onSupervisorSignatureChange: (String) -> Unit = {},
    onDiverSignatureChange     : (String) -> Unit = {},
    onResponsibilityChange     : (Boolean) -> Unit = {},
    onPickPhoto                : (Int) -> Unit,
    onTakePhoto                : (Int) -> Unit,
    onNavigateBack             : () -> Unit = {},
    onConfirm                  : () -> Unit
) {
    val checklistTitle = when (checklistType) {
        ChecklistType.PRE  -> "Chequeo Pre-Inmersión"
        ChecklistType.POST -> "Chequeo Post-Inmersión"
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor   = AquaOrange,
        unfocusedBorderColor = AquaSurfaceVariant,
        focusedLabelColor    = AquaOrange,
        cursorColor          = AquaOrange
    )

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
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

            // ── Ítems del checklist con recursos nativos y validación ─────────
            itemsIndexed(items) { index, item ->
                val draft = answers[item.id]
                ChecklistItemCard(
                    index               = index + 1,
                    item                = item,
                    draft               = draft,
                    fieldColors         = fieldColors,
                    onStatusSelect      = { status -> onUpdateAnswer(item.id, status) },
                    onObservationChange = { text -> onObservationChange(item.id, text) },
                    onPickPhoto         = { onPickPhoto(item.id) },
                    onTakePhoto         = { onTakePhoto(item.id) }
                )
            }

            // ── Sección de Certificación, Dotación y Firma Digital Automática ──
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape    = RoundedCornerShape(12.dp),
                    colors   = CardDefaults.cardColors(containerColor = AquaNavy),
                    border   = if (supervisorSigError != null || diverSigError != null || responsibilityError != null) {
                        BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                    } else BorderStroke(1.dp, AquaSurfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text       = "✍️ Certificación y Autorización de Faena (DIRECTEMAR)",
                            style      = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color      = AquaOrange
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text  = "Firma digital automática vinculada a la sesión activa y dotación de buceo asignada:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(14.dp))

                        // Credencial digital del Supervisor a cargo
                        OutlinedCard(
                            modifier = Modifier.fillMaxWidth(),
                            colors   = CardDefaults.outlinedCardColors(containerColor = AquaSurface),
                            border   = BorderStroke(1.dp, AquaSurfaceVariant)
                        ) {
                            Row(
                                modifier          = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector        = Icons.Default.CheckCircle,
                                    contentDescription = "Firma digital",
                                    tint               = AquaSuccess,
                                    modifier           = Modifier.size(24.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text       = "Supervisor a Cargo (Firma Digital Automática)",
                                        style      = MaterialTheme.typography.labelSmall,
                                        color      = AquaOrange,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text       = supervisorSignature.ifBlank { "Sesión no autenticada" },
                                        style      = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text       = "Identidad certificada mediante cuenta activa en el sistema",
                                        style      = MaterialTheme.typography.bodySmall,
                                        color      = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        // Credencial digital de la Dotación de Buzo(s) Asignada
                        OutlinedCard(
                            modifier = Modifier.fillMaxWidth(),
                            colors   = CardDefaults.outlinedCardColors(containerColor = AquaSurface),
                            border   = BorderStroke(1.dp, AquaSurfaceVariant)
                        ) {
                            Row(
                                modifier          = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector        = Icons.Default.Person,
                                    contentDescription = "Dotación de buzos",
                                    tint               = AquaOrange,
                                    modifier           = Modifier.size(24.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text       = "Dotación de Buzo(s) Evaluado(s)",
                                        style      = MaterialTheme.typography.labelSmall,
                                        color      = AquaOrange,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text       = diverSignature.ifBlank { "Sin buzos asignados" },
                                        style      = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text       = "Personal asignado registrado en la base de datos de la inmersión",
                                        style      = MaterialTheme.typography.bodySmall,
                                        color      = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(14.dp))
                        HorizontalDivider(color = AquaSurfaceVariant)
                        Spacer(Modifier.height(12.dp))

                        // Declaración jurada de responsabilidad del Supervisor
                        Row(
                            verticalAlignment = Alignment.Top,
                            modifier          = Modifier.fillMaxWidth()
                        ) {
                            Checkbox(
                                checked         = responsibilityAccepted,
                                onCheckedChange = onResponsibilityChange,
                                colors          = CheckboxDefaults.colors(
                                    checkedColor   = AquaOrange,
                                    uncheckedColor = if (responsibilityError != null) MaterialTheme.colorScheme.error else AquaSurfaceVariant
                                )
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Como Supervisor a cargo acreditado por DIRECTEMAR, declaro bajo fe de juramento que he verificado personalmente cada ítem de seguridad, el equipamiento y las condiciones de acuerdo al Manual de Buceo Seguro, autorizando formalmente la faena.",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (responsibilityError != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                            )
                        }

                        if (responsibilityError != null) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text     = "⚠️ $responsibilityError",
                                style    = MaterialTheme.typography.labelSmall,
                                color    = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(start = 44.dp)
                            )
                        }
                    }
                }
            }

            // Espacio para que el FAB no tape el último elemento
            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}

// ─── Encabezado del checklist ─────────────────────────────────────────────────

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

@Composable
fun ChecklistItemCard(
    index              : Int,
    item               : TemplateItem,
    draft              : DraftAnswer?,
    fieldColors        : androidx.compose.material3.TextFieldColors,
    onStatusSelect     : (AnswerStatus) -> Unit,
    onObservationChange: (String) -> Unit,
    onPickPhoto        : () -> Unit,
    onTakePhoto        : () -> Unit
) {
    val isEvaluated = draft?.status != null
    val hasError = draft?.observationError != null

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        border   = BorderStroke(
            width = 1.dp,
            color = when {
                hasError                         -> MaterialTheme.colorScheme.error
                draft?.status == AnswerStatus.APROBADO    -> AquaSuccess
                draft?.status == AnswerStatus.RECHAZADO   -> AquaDanger
                draft?.status == AnswerStatus.OBSERVACION -> AquaWarning
                else                             -> AquaSurfaceVariant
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
                            selectedContainerColor   = color.copy(alpha = 0.2f),
                            selectedLabelColor       = color,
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

            // ── Campo de Observación / Justificación (Sprint 8: Regla 2) ─────────
            val requiresJustification = draft?.status == AnswerStatus.RECHAZADO ||
                    draft?.status == AnswerStatus.OBSERVACION ||
                    item.requiresPhoto

            if (requiresJustification || !draft?.observation.isNullOrBlank()) {
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value          = draft?.observation ?: "",
                    onValueChange  = onObservationChange,
                    label          = { Text("Observación o Justificación Técnica") },
                    placeholder    = { Text("Describa el motivo o detalle de la condición observada...") },
                    modifier       = Modifier.fillMaxWidth(),
                    singleLine     = false,
                    maxLines       = 3,
                    isError        = draft?.observationError != null,
                    supportingText = {
                        draft?.observationError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    },
                    colors         = fieldColors
                )
            }

            // ── Sección de evidencia fotográfica (Recursos Nativos) ───────────
            val hasEvidence = draft?.photoBitmap != null || !draft?.mockImageUri.isNullOrBlank()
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
                            Button(
                                onClick        = onTakePhoto,
                                colors         = ButtonDefaults.buttonColors(containerColor = AquaNavy),
                                shape          = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier       = Modifier.weight(1f)
                            ) {
                                Text("📷  Tomar Foto", style = MaterialTheme.typography.labelSmall)
                            }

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
            plan                        = mockPlan,
            checklistType               = ChecklistType.PRE,
            items                       = mockItems,
            answers                     = mapOf(
                1 to DraftAnswer(1, AnswerStatus.APROBADO),
                2 to DraftAnswer(2, null, "content://media/picker/0")
            ),
            supervisorSignature         = "Juan Perez",
            diverSignature              = "Pedro Soto",
            onUpdateAnswer              = { _, _ -> },
            onPickPhoto                 = {},
            onTakePhoto                 = {},
            onNavigateBack              = {},
            onConfirm                   = {}
        )
    }
}
