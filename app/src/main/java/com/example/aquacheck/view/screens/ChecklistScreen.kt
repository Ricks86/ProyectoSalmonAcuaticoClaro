package com.example.aquacheck.view.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material.icons.filled.Close
import androidx.compose.ui.platform.LocalContext
import com.example.aquacheck.model.domain.TrafficLightEvaluation
import com.example.aquacheck.ui.theme.aquaColors
import com.example.aquacheck.utils.EvidenceFileManager
import com.example.aquacheck.model.local.entities.AnswerStatus
import com.example.aquacheck.model.local.entities.ChecklistType
import com.example.aquacheck.model.local.entities.ImmersionPlan
import com.example.aquacheck.model.local.entities.ImmersionStatus
import com.example.aquacheck.model.local.entities.TemplateItem
import com.example.aquacheck.model.local.entities.User
import com.example.aquacheck.model.repository.AquaCheckRepository
import com.example.aquacheck.ui.theme.AquaCheckTheme
import com.example.aquacheck.ui.theme.aquaTextFieldColors
import com.example.aquacheck.viewmodel.ChecklistViewModel
import com.example.aquacheck.viewmodel.DraftAnswer

/**
 * Pantalla de ejecución del Checklist Digital de Seguridad (Componente Stateful).
 *
 * Integra la captura de fotos nativas (Camera y PhotoPicker), validación reactiva
 * del formulario y persistencia inmutable en la base de datos Room mediante [ChecklistViewModel].
 *
 * @param repository Repositorio central de datos de AquaCheck.
 * @param planId Identificador numérico de la inmersión a auditar.
 * @param checklistType Modalidad del chequeo ("PRE" o "POST").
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
    isPortClosed  : Boolean = false,
    onNavigateBack: () -> Unit = {},
    onFinish      : () -> Unit
) {
    val viewModel: ChecklistViewModel = viewModel(
        factory = ChecklistViewModel.Factory(
            repository, planId, checklistType, loggedInUser, defaultDiverId
        )
    )
    LaunchedEffect(isPortClosed) {
        viewModel.setPortClosed(isPortClosed)
    }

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
    val trafficLightEvaluation by viewModel.trafficLightEvaluation.collectAsState()

    val context = LocalContext.current
    var currentMediaItemId by remember { mutableStateOf<Int?>(null) }

    // ── Recurso Nativo 2A: Selector de imágenes nativo de Android (Photo Picker) con persistencia física ──
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        val itemId = currentMediaItemId
        if (uri != null && itemId != null) {
            val eqCode = items.find { it.id == itemId }?.equipmentType?.name ?: "EQUIPO"
            val savedPath = EvidenceFileManager.saveUriEvidence(context, uri, planId, eqCode)
            viewModel.setPhotoUri(itemId, savedPath ?: uri.toString())
        }
    }

    // ── Recurso Nativo 2B: Captura rápida de cámara (TakePicturePreview) con persistencia en disco ──
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        val itemId = currentMediaItemId
        if (bitmap != null && itemId != null) {
            val eqCode = items.find { it.id == itemId }?.equipmentType?.name ?: "EQUIPO"
            val savedPath = EvidenceFileManager.saveBitmapEvidence(context, bitmap, planId, eqCode)
            viewModel.setPhotoBitmap(itemId, bitmap, savedPath)
        }
    }

    // Navegar al Dashboard cuando el checklist sea confirmado exitosamente
    LaunchedEffect(confirmed) {
        if (confirmed) {
            onFinish()
        }
    }

    // Diálogo Nativo de Alerta cuando falta completar el checklist
    if (validationError != null) {
        AlertDialog(
            onDismissRequest = { viewModel.clearValidationErrorMessage() },
            title = {
                Text(
                    text       = "⚠️ Validación Requerida",
                    fontWeight = FontWeight.Bold,
                    color      = MaterialTheme.colorScheme.primary
                )
            },
            text = {
                Text(
                    text  = validationError ?: "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            confirmButton = {
                TextButton(onClick = { viewModel.clearValidationErrorMessage() }) {
                    Text("Entendido", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }

    val currentPlan = plan
    if (currentPlan == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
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
        trafficLightEvaluation      = trafficLightEvaluation,
        onUpdateAnswer              = { itemId, status -> viewModel.updateAnswer(itemId, status) },
        onObservationChange         = { itemId, text -> viewModel.setObservation(itemId, text) },
        onBaselineNotesChange       = { itemId, text -> viewModel.setBaselineComparisonNotes(itemId, text) },
        onResponsibilityChange      = { accepted -> viewModel.setResponsibilityAccepted(accepted) },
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

/**
 * Componente visual puro (Stateless) de la pantalla de Checklist.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChecklistContent(
    plan                   : ImmersionPlan,
    checklistType          : ChecklistType,
    items                  : List<TemplateItem>,
    answers                : Map<Int, DraftAnswer>,
    supervisorSignature    : String,
    diverSignature         : String,
    supervisorSigError     : String? = null,
    diverSigError          : String? = null,
    responsibilityAccepted : Boolean = false,
    responsibilityError    : String? = null,
    trafficLightEvaluation : TrafficLightEvaluation? = null,
    onUpdateAnswer         : (itemId: Int, status: AnswerStatus) -> Unit,
    onObservationChange    : (itemId: Int, text: String) -> Unit = { _, _ -> },
    onBaselineNotesChange  : (itemId: Int, text: String) -> Unit = { _, _ -> },
    onResponsibilityChange : (Boolean) -> Unit = {},
    onPickPhoto            : (itemId: Int) -> Unit,
    onTakePhoto            : (itemId: Int) -> Unit,
    onNavigateBack         : () -> Unit,
    onConfirm              : () -> Unit
) {
    val checklistTitle = when (checklistType) {
        ChecklistType.PRE  -> "Chequeo Pre-Inmersión"
        ChecklistType.POST -> "Chequeo Post-Inmersión"
    }

    val fieldColors = aquaTextFieldColors()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text       = checklistTitle,
                        fontWeight = FontWeight.Bold,
                        color      = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector        = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint               = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            )
        },
        floatingActionButton = {
            val isBlocked = trafficLightEvaluation?.isApprovalBlocked == true
            ExtendedFloatingActionButton(
                onClick        = onConfirm,
                icon           = {
                    Icon(
                        imageVector        = if (isBlocked) Icons.Default.Close else Icons.Default.Check,
                        contentDescription = null
                    )
                },
                text           = {
                    Text(
                        text       = if (isBlocked) "Inmersión Bloqueada (Rojo)" else "Firmar y Confirmar",
                        fontWeight = FontWeight.Bold
                    )
                },
                containerColor = if (isBlocked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                contentColor   = if (isBlocked) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onPrimary
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier            = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding      = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // ── Encabezado del chequeo ────────────────────────────────────────
            item {
                ChecklistHeader(plan = plan, title = checklistTitle)
            }

            // ── Semáforo de Seguridad en Vivo (Sprint 11) + Resultado Visible EFT ──
            trafficLightEvaluation?.let { evaluation ->
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = when (evaluation.toFaenaResult()) {
                                com.example.aquacheck.model.local.entities.FaenaResult.APROBADA_PARA_REVISION -> MaterialTheme.aquaColors.successContainer
                                com.example.aquacheck.model.local.entities.FaenaResult.OBSERVADA -> MaterialTheme.aquaColors.warningContainer
                                else -> MaterialTheme.colorScheme.errorContainer
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Resultado Faena (${plan.centerName} • ${plan.depthRange.label}): ${evaluation.toFaenaResult().displayLabel.uppercase()}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = when (evaluation.toFaenaResult()) {
                                    com.example.aquacheck.model.local.entities.FaenaResult.APROBADA_PARA_REVISION -> MaterialTheme.aquaColors.onSuccessContainer
                                    com.example.aquacheck.model.local.entities.FaenaResult.OBSERVADA -> MaterialTheme.aquaColors.onWarningContainer
                                    else -> MaterialTheme.colorScheme.onErrorContainer
                                },
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                        SafetyTrafficLightCard(evaluation = evaluation)
                    }
                }
            }

            item { HorizontalDivider(color = MaterialTheme.colorScheme.outline) }

            if (items.isEmpty()) {
                item {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text      = "Este plan no tiene plantilla asociada.\nNo hay ítems que revisar.",
                            style     = MaterialTheme.typography.bodyMedium,
                            color     = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // ── Ítems del checklist con recursos nativos y validación ─────────
            itemsIndexed(items) { index, item ->
                val draft = answers[item.id]
                ChecklistItemCard(
                    index                 = index + 1,
                    item                  = item,
                    draft                 = draft,
                    fieldColors           = fieldColors,
                    planId                = plan.id,
                    supervisorName        = supervisorSignature,
                    onStatusSelect        = { status -> onUpdateAnswer(item.id, status) },
                    onObservationChange   = { text -> onObservationChange(item.id, text) },
                    onBaselineNotesChange = { text -> onBaselineNotesChange(item.id, text) },
                    onPickPhoto           = { onPickPhoto(item.id) },
                    onTakePhoto           = { onTakePhoto(item.id) }
                )
            }

            // ── Sección de Certificación, Dotación y Firma Digital Automática ──
            item {
                val isBlocked = trafficLightEvaluation?.isApprovalBlocked == true
                ChecklistCertificationCard(
                    supervisorSignature    = supervisorSignature,
                    diverSignature         = diverSignature,
                    responsibilityAccepted = responsibilityAccepted,
                    responsibilityError    = responsibilityError,
                    supervisorSigError     = supervisorSigError,
                    diverSigError          = diverSigError,
                    onResponsibilityChange = onResponsibilityChange,
                    isBlocked              = isBlocked,
                    onConfirm              = onConfirm
                )
            }

            // Espacio para que el FAB no tape el último elemento
            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}

// ─── Preview ─────────────────────────────────────────────────────────────────

@Preview(showBackground = true)
@Composable
fun ChecklistContentPreview() {
    AquaCheckTheme {
        val mockPlan = ImmersionPlan(
            id                   = 1,
            date                 = "2026-09-18",
            location             = "Jaula 12 — Sector B",
            assignedEquipment    = "DESCO X",
            workType             = "Cosecha",
            immersionLevel       = com.example.aquacheck.model.local.entities.ImmersionLevel.COMERCIAL,
            navyApproved         = true,
            durationMinutes      = 90,
            tableRecommendations = "Tabla US Navy",
            templateId           = 1,
            status               = ImmersionStatus.PLANIFICADA
        )
        val mockItems = listOf(
            TemplateItem(1, 1, "¿El equipo de respiración está cargado?", false),
            TemplateItem(2, 1, "¿El sistema umbilical funciona?", true)
        )
        ChecklistContent(
            plan                   = mockPlan,
            checklistType          = ChecklistType.PRE,
            items                  = mockItems,
            answers                = mapOf(
                1 to DraftAnswer(1, AnswerStatus.APROBADO),
                2 to DraftAnswer(2, null, "content://media/picker/0")
            ),
            supervisorSignature    = "Juan Perez",
            diverSignature         = "Pedro Soto",
            onUpdateAnswer         = { _, _ -> },
            onPickPhoto            = {},
            onTakePhoto            = {},
            onNavigateBack         = {},
            onConfirm              = {}
        )
    }
}
