package com.example.aquacheck.view.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aquacheck.model.local.entities.CriticalEquipmentType
import com.example.aquacheck.model.local.entities.ImportanceLevel
import com.example.aquacheck.model.local.entities.Template
import com.example.aquacheck.model.local.entities.TemplateItem
import com.example.aquacheck.model.local.entities.User
import com.example.aquacheck.ui.theme.aquaColors
import com.example.aquacheck.ui.theme.aquaTextFieldColors
import com.example.aquacheck.viewmodel.HrViewModel

/**
 * Pantalla de Gestión de Recursos Humanos y Prevención de Riesgos de AquaCheck.
 *
 * Provee herramientas operativas para:
 * 1. Definir y parametrizar ítems de inspección dinámicos con niveles de criticidad ([ImportanceLevel]).
 * 2. Visualizar y editar en tiempo real los antecedentes de salud y certificaciones de buzos.
 *
 * @param hrViewModel ViewModel que administra la persistencia de parámetros y buzos.
 * @param onNavigateBack Callback para regresar al panel anterior.
 * @param isDarkTheme Estado del tema visual actual.
 * @param onToggleTheme Callback para alternar entre Modo Sol y Modo Bodega.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HrManagementScreen(
    hrViewModel: HrViewModel,
    onNavigateBack: () -> Unit,
    isDarkTheme: Boolean = true,
    onToggleTheme: () -> Unit = {}
) {
    val templates by hrViewModel.templates.collectAsState()
    val templateItems by hrViewModel.templateItems.collectAsState()
    val divers by hrViewModel.divers.collectAsState()
    val feedbackMessage by hrViewModel.actionFeedback.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showCreateTemplateDialog by remember { mutableStateOf(false) }
    var diverToEdit by remember { mutableStateOf<User?>(null) }

    LaunchedEffect(feedbackMessage) {
        feedbackMessage?.let {
            snackbarHostState.showSnackbar(it)
            hrViewModel.clearFeedback()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Gestión RRHH y Prevención",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Configuración de Seguridad y Fichas Médicas",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Regresar",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onToggleTheme) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = if (isDarkTheme) "Modo Sol" else "Modo Bodega",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            if (selectedTabIndex == 0 || selectedTabIndex == 2) {
                FloatingActionButton(
                    onClick = {
                        if (selectedTabIndex == 0) showCreateDialog = true
                        else showCreateTemplateDialog = true
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = if (selectedTabIndex == 0) "Nuevo Parámetro" else "Nueva Plantilla"
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Pestañas Superiores
            TabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            ) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Parámetros (${templateItems.size})",
                                fontWeight = if (selectedTabIndex == 0) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.HealthAndSafety,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Fichas (${divers.size})",
                                fontWeight = if (selectedTabIndex == 1) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                )
                Tab(
                    selected = selectedTabIndex == 2,
                    onClick = { selectedTabIndex = 2 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Description,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Plantillas (${templates.size})",
                                fontWeight = if (selectedTabIndex == 2) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                )
            }

            // Contenido de la pestaña activa
            when (selectedTabIndex) {
                0 -> TemplateItemsList(
                    items = templateItems,
                    onDeleteItem = { hrViewModel.deleteTemplateItem(it) }
                )
                1 -> DiverProfilesList(
                    divers = divers,
                    onEditDiver = { diverToEdit = it },
                    onToggleEffortTest = { diver ->
                        hrViewModel.updateDiverProfile(diver.copy(effortTestValid = !diver.effortTestValid))
                    },
                    onTogglePreOccupational = { diver ->
                        hrViewModel.updateDiverProfile(diver.copy(preOccupationalExamValid = !diver.preOccupationalExamValid))
                    },
                    onToggleSurvey = { diver ->
                        hrViewModel.updateDiverProfile(diver.copy(preventiveSurveyPassed = !diver.preventiveSurveyPassed))
                    }
                )
                else -> TemplatesList(
                    templates = templates,
                    allItems = templateItems
                )
            }
        }
    }

    // Diálogo para Crear Plantilla Pre/Post Inmersión
    if (showCreateTemplateDialog) {
        CreateTemplateDialog(
            availableItems = templateItems,
            onDismiss = { showCreateTemplateDialog = false },
            onConfirm = { title, difficulty, workType, selectedIds ->
                hrViewModel.createTemplate(title, difficulty, workType, selectedIds)
                showCreateTemplateDialog = false
            }
        )
    }

    // Diálogo para Crear Parámetro Dinámico
    if (showCreateDialog) {
        CreateTemplateItemDialog(
            templates = templates,
            onDismiss = { showCreateDialog = false },
            onConfirm = { templateId, desc, level, reqObs, reqPhoto, eqType ->
                hrViewModel.createTemplateItem(templateId, desc, level, reqObs, reqPhoto, eqType)
                showCreateDialog = false
            }
        )
    }

    // Diálogo para Editar Ficha Médica de Buzo
    diverToEdit?.let { diver ->
        EditDiverDialog(
            diver = diver,
            onDismiss = { diverToEdit = null },
            onSave = { updatedDiver ->
                hrViewModel.updateDiverProfile(updatedDiver)
                diverToEdit = null
            }
        )
    }
}

/**
 * Lista de parámetros de checklist configurados.
 */
@Composable
private fun TemplateItemsList(
    items: List<TemplateItem>,
    onDeleteItem: (TemplateItem) -> Unit
) {
    if (items.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No hay parámetros de chequeo configurados.\nPresione '+' para crear uno.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(items, key = { it.id }) { item ->
                TemplateItemCard(item = item, onDelete = { onDeleteItem(item) })
            }
        }
    }
}

/**
 * Tarjeta individual para un parámetro dinámico de inspección.
 */
@Composable
private fun TemplateItemCard(
    item: TemplateItem,
    onDelete: () -> Unit
) {
    val (badgeContainer, badgeContent, badgeLabel) = when (item.importanceLevel) {
        ImportanceLevel.CRITICO_BLOQUEANTE -> Triple(
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer,
            "CRÍTICO BLOQUEANTE"
        )
        ImportanceLevel.ALERTA_AMARILLA -> Triple(
            MaterialTheme.aquaColors.warningContainer,
            MaterialTheme.aquaColors.onWarningContainer,
            "ALERTA AMARILLA"
        )
        ImportanceLevel.INFORMATIVO -> Triple(
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant,
            "INFORMATIVO"
        )
    }

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = badgeContainer
                ) {
                    Text(
                        text = badgeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = badgeContent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Eliminar Parámetro",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = item.questionText,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Chips con requerimientos (Foto, Observación, Equipo)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (item.requiresPhoto) {
                    RequirementChip(
                        icon = Icons.Default.CameraAlt,
                        label = "Foto Obligatoria"
                    )
                }
                if (item.requiresObservation) {
                    RequirementChip(
                        icon = Icons.Default.Description,
                        label = "Obs. Obligatoria"
                    )
                }
                if (item.equipmentType != CriticalEquipmentType.NONE) {
                    RequirementChip(
                        icon = Icons.Default.Security,
                        label = item.equipmentType.name.replace("_", " ")
                    )
                }
            }
        }
    }
}

@Composable
private fun RequirementChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                fontSize = 10.sp
            )
        }
    }
}

/**
 * Lista de fichas médicas y antecedentes de la dotación de buzos.
 */
@Composable
private fun DiverProfilesList(
    divers: List<User>,
    onEditDiver: (User) -> Unit,
    onToggleEffortTest: (User) -> Unit,
    onTogglePreOccupational: (User) -> Unit,
    onToggleSurvey: (User) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(divers, key = { it.id }) { diver ->
            DiverProfileCard(
                diver = diver,
                onEdit = { onEditDiver(diver) },
                onToggleEffortTest = { onToggleEffortTest(diver) },
                onTogglePreOccupational = { onTogglePreOccupational(diver) },
                onToggleSurvey = { onToggleSurvey(diver) }
            )
        }
    }
}

/**
 * Tarjeta interactiva de perfil médico del buzo.
 */
@Composable
private fun DiverProfileCard(
    diver: User,
    onEdit: () -> Unit,
    onToggleEffortTest: () -> Unit,
    onTogglePreOccupational: () -> Unit,
    onToggleSurvey: () -> Unit
) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Encabezado del buzo
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = diver.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "RUT: ${diver.rut} • ${diver.email}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Editar Valores Médicos",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Datos Fisiológicos Rápidos
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                DiverMetricBadge(label = "Edad", value = "${diver.age} años", isAlert = diver.age > 45)
                DiverMetricBadge(label = "IMC", value = "${diver.bmi}", isAlert = diver.bmi > 28.0)
                DiverMetricBadge(label = "Calbuco", value = "${diver.calbucoSchoolScore}/100", isAlert = diver.calbucoSchoolScore < 70)
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(8.dp))

            // Conmutadores Interactivos de Documentación Médica
            MedicalSwitchRow(
                label = "Test de Esfuerzo Cardio (Crítico >45)",
                checked = diver.effortTestValid,
                onCheckedChange = { onToggleEffortTest() }
            )
            MedicalSwitchRow(
                label = "Examen Preocupacional Vigente",
                checked = diver.preOccupationalExamValid,
                onCheckedChange = { onTogglePreOccupational() }
            )
            MedicalSwitchRow(
                label = "Encuesta Preventiva Diaria Aprobada",
                checked = diver.preventiveSurveyPassed,
                onCheckedChange = { onToggleSurvey() }
            )
        }
    }
}

@Composable
private fun DiverMetricBadge(
    label: String,
    value: String,
    isAlert: Boolean
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = if (isAlert) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun MedicalSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.primary,
                checkedTrackColor = MaterialTheme.colorScheme.primaryContainer,
                uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        )
    }
}

/**
 * Diálogo modal para agregar un nuevo parámetro dinámico.
 */
@Composable
private fun CreateTemplateItemDialog(
    templates: List<Template>,
    onDismiss: () -> Unit,
    onConfirm: (Int, String, ImportanceLevel, Boolean, Boolean, CriticalEquipmentType) -> Unit
) {
    var description by remember { mutableStateOf("") }
    var selectedTemplateId by remember { mutableIntStateOf(templates.firstOrNull()?.id ?: 1) }
    var selectedLevel by remember { mutableStateOf(ImportanceLevel.CRITICO_BLOQUEANTE) }
    var requiresPhoto by remember { mutableStateOf(true) }
    var requiresObs by remember { mutableStateOf(false) }
    var selectedEquipment by remember { mutableStateOf(CriticalEquipmentType.NONE) }
    var showLevelMenu by remember { mutableStateOf(false) }
    var showEquipMenu by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Nuevo Parámetro Dinámico",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Descripción del Chequeo") },
                    placeholder = { Text("Ej: Estado de mangueras de aire de superficie") },
                    singleLine = false,
                    modifier = Modifier.fillMaxWidth(),
                    colors = aquaTextFieldColors()
                )

                // Selector de Criticidad
                Column {
                    Text(
                        text = "Nivel de Criticidad:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = { showLevelMenu = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(selectedLevel.name.replace("_", " "))
                        Spacer(modifier = Modifier.weight(1f))
                        Icon(imageVector = Icons.Default.KeyboardArrowDown, contentDescription = null)
                    }
                    DropdownMenu(
                        expanded = showLevelMenu,
                        onDismissRequest = { showLevelMenu = false }
                    ) {
                        ImportanceLevel.values().forEach { level ->
                            DropdownMenuItem(
                                text = { Text(level.name.replace("_", " ")) },
                                onClick = {
                                    selectedLevel = level
                                    showLevelMenu = false
                                }
                            )
                        }
                    }
                }

                // Selector de Tipo de Equipo
                Column {
                    Text(
                        text = "Asociar Equipo Crítico:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = { showEquipMenu = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(selectedEquipment.name.replace("_", " "))
                        Spacer(modifier = Modifier.weight(1f))
                        Icon(imageVector = Icons.Default.KeyboardArrowDown, contentDescription = null)
                    }
                    DropdownMenu(
                        expanded = showEquipMenu,
                        onDismissRequest = { showEquipMenu = false }
                    ) {
                        CriticalEquipmentType.values().forEach { eq ->
                            DropdownMenuItem(
                                text = { Text(eq.name.replace("_", " ")) },
                                onClick = {
                                    selectedEquipment = eq
                                    showEquipMenu = false
                                }
                            )
                        }
                    }
                }

                // Switches de Exigencia
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Exigir Fotografía Obligatoria", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = requiresPhoto, onCheckedChange = { requiresPhoto = it })
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Exigir Justificación Escrita", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = requiresObs, onCheckedChange = { requiresObs = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        selectedTemplateId,
                        description,
                        selectedLevel,
                        requiresObs,
                        requiresPhoto,
                        selectedEquipment
                    )
                },
                enabled = description.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Guardar Parámetro", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
private fun EditDiverDialog(
    diver: User,
    onDismiss: () -> Unit,
    onSave: (User) -> Unit
) {
    var ageText by remember { mutableStateOf(diver.age.toString()) }
    var bmiText by remember { mutableStateOf(diver.bmi.toString()) }
    var scoreText by remember { mutableStateOf(diver.calbucoSchoolScore.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Ficha Médica: ${diver.name}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = ageText,
                    onValueChange = { ageText = it },
                    label = { Text("Edad (Años)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    colors = aquaTextFieldColors()
                )

                OutlinedTextField(
                    value = bmiText,
                    onValueChange = { bmiText = it },
                    label = { Text("Índice de Masa Corporal (IMC)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    colors = aquaTextFieldColors()
                )

                OutlinedTextField(
                    value = scoreText,
                    onValueChange = { scoreText = it },
                    label = { Text("Puntaje Escuela Calbuco (0-100)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    colors = aquaTextFieldColors()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val age = ageText.toIntOrNull() ?: diver.age
                    val bmi = bmiText.toDoubleOrNull() ?: diver.bmi
                    val score = scoreText.toIntOrNull() ?: diver.calbucoSchoolScore
                    onSave(diver.copy(age = age, bmi = bmi, calbucoSchoolScore = score))
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Actualizar Ficha", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
private fun TemplatesList(
    templates: List<Template>,
    allItems: List<TemplateItem>
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(modifier = Modifier.height(8.dp)) }
        items(templates, key = { it.id }) { tpl ->
            val count = allItems.count { it.templateId == tpl.id }
            OutlinedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = tpl.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tipo: ${tpl.workType}  •  Nivel: ${tpl.difficultyLevel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "$count parámetro(s) asignado(s)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(72.dp)) }
    }
}

@Composable
private fun CreateTemplateDialog(
    availableItems: List<TemplateItem>,
    onDismiss: () -> Unit,
    onConfirm: (title: String, difficulty: String, workType: String, selectedIds: List<Int>) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var workType by remember { mutableStateOf("Pre-Inmersión") }
    var difficulty by remember { mutableStateOf("Comercial") }
    val uniqueItems = remember(availableItems) {
        availableItems.distinctBy { it.questionText }
    }
    val selectedIds = remember { mutableStateListOf<Int>() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nueva Plantilla de Seguridad", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Nombre de la Plantilla") },
                    placeholder = { Text("Ej. Protocolo Post-Buceo Profundo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = aquaTextFieldColors()
                )

                Text("Tipo de Chequeo", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Pre-Inmersión", "Post-Inmersión", "Pre y Post").forEach { option ->
                        FilterChip(
                            selected = workType == option,
                            onClick = { workType = option },
                            label = { Text(option, fontSize = 11.sp) }
                        )
                    }
                }

                Text("Nivel Operativo", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Básico", "Intermedio", "Comercial").forEach { lvl ->
                        FilterChip(
                            selected = difficulty == lvl,
                            onClick = { difficulty = lvl },
                            label = { Text(lvl, fontSize = 11.sp) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Parámetros (${selectedIds.size}/${uniqueItems.size})",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    TextButton(onClick = {
                        if (selectedIds.size == uniqueItems.size) selectedIds.clear()
                        else {
                            selectedIds.clear()
                            selectedIds.addAll(uniqueItems.map { it.id })
                        }
                    }) {
                        Text(if (selectedIds.size == uniqueItems.size) "Ninguno" else "Todos")
                    }
                }

                uniqueItems.forEach { item ->
                    val checked = item.id in selectedIds
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (checked) selectedIds.remove(item.id) else selectedIds.add(item.id)
                            }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { isChecked ->
                                if (isChecked) {
                                    if (!checked) selectedIds.add(item.id)
                                } else {
                                    selectedIds.remove(item.id)
                                }
                            }
                        )
                        Text(
                            text = item.questionText,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(title, difficulty, workType, selectedIds.toList()) },
                enabled = title.isNotBlank() && selectedIds.isNotEmpty()
            ) {
                Text("Crear Plantilla")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
