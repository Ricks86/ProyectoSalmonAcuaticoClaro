package com.example.aquacheck.view.screens

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.ui.graphics.Color
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aquacheck.model.local.entities.ChecklistType
import com.example.aquacheck.model.local.entities.ImmersionLevel
import com.example.aquacheck.model.local.entities.ImmersionPlan
import com.example.aquacheck.model.local.entities.ImmersionStatus
import com.example.aquacheck.model.local.entities.Template
import com.example.aquacheck.model.repository.AquaCheckRepository
import com.example.aquacheck.ui.theme.AquaCheckTheme
import com.example.aquacheck.ui.theme.AquaDanger
import com.example.aquacheck.ui.theme.AquaNavy
import com.example.aquacheck.ui.theme.AquaOrange
import com.example.aquacheck.ui.theme.AquaSuccess
import com.example.aquacheck.ui.theme.AquaSurface
import com.example.aquacheck.ui.theme.AquaSurfaceVariant
import com.example.aquacheck.ui.theme.AquaWarning
import com.example.aquacheck.viewmodel.PlannerViewModel

// ─── Pantalla Planificador (Stateful) ─────────────────────────────────────────

/**
 * Pantalla del Planificador de Inmersiones.
 *
 * Crea el [PlannerViewModel] y conecta los callbacks de la UI con las acciones del ViewModel.
 * Observa la señal [PlannerViewModel.planSaved] para volver automáticamente a la pestaña
 * de listado tras un guardado exitoso.
 *
 * @param repository Repositorio de datos para el ViewModel.
 * @param onNavigateBack Callback para volver al Dashboard al presionar Atrás.
 * @param onNavigateToChecklist Callback para navegar al checklist de un plan específico.
 *        Recibe el `planId` y el `checklistType` como parámetros.
 */
@Composable
fun PlannerScreen(
    repository           : AquaCheckRepository,
    onNavigateBack       : () -> Unit,
    onNavigateToChecklist: (planId: Int, type: ChecklistType) -> Unit,
    paddingValues        : PaddingValues = PaddingValues()
) {
    val viewModel: PlannerViewModel = viewModel(factory = PlannerViewModel.Factory(repository))
    val allPlans     by viewModel.allPlans.collectAsState()
    val templates    by viewModel.templates.collectAsState()
    val planSaved    by viewModel.planSaved.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val selectedTime by viewModel.selectedTime.collectAsState()

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    // Cuando el plan se guarda exitosamente, volver al listado y reiniciar la señal.
    LaunchedEffect(planSaved) {
        if (planSaved) {
            selectedTab = 0
            viewModel.onPlanSaveHandled()
        }
    }

    PlannerContent(
        plans                 = allPlans,
        templates             = templates,
        selectedTab           = selectedTab,
        selectedDate          = selectedDate,
        selectedTime          = selectedTime,
        paddingValues         = paddingValues,
        onTabChange           = { selectedTab = it },
        onDateChange          = { viewModel.setSelectedDate(it) },
        onTimeChange          = { viewModel.setSelectedTime(it) },
        onSavePlan            = { loc, work, level, dur, table, tplId, dateTime ->
            viewModel.saveNewPlan(loc, work, level, dur, table, tplId, dateTime)
        },
        onNavigateToChecklist = onNavigateToChecklist
    )
}

// ─── Contenido Visual (Stateless) ────────────────────────────────────────────

/**
 * Componente visual puro del Planificador. Stateless.
 *
 * Contiene dos pestañas:
 * - **Inmersiones Programadas**: listado de todos los [ImmersionPlan] existentes.
 * - **Nueva Inmersión**: formulario para crear un plan desde cero.
 */
@Composable
fun PlannerContent(
    plans                : List<ImmersionPlan>,
    templates            : List<Template>,
    selectedTab          : Int,
    selectedDate         : String = "",
    selectedTime         : String = "",
    paddingValues        : PaddingValues = PaddingValues(),
    onTabChange          : (Int) -> Unit,
    onDateChange         : (String) -> Unit = {},
    onTimeChange         : (String) -> Unit = {},
    onSavePlan           : (String, String, ImmersionLevel, Int, String, Int?, String) -> Unit,
    onNavigateToChecklist: (planId: Int, type: ChecklistType) -> Unit
) {
    // Estado del formulario de nueva inmersión
    var location    by rememberSaveable { mutableStateOf("") }
    var workType    by rememberSaveable { mutableStateOf("") }
    var duration    by rememberSaveable { mutableStateOf("60") }
    var tables      by rememberSaveable { mutableStateOf("") }
    var level       by rememberSaveable { mutableStateOf(ImmersionLevel.BASICO) }
    var selectedTpl by remember { mutableStateOf<Template?>(null) }

    // Preseleccionar automáticamente la primera plantilla disponible al cargar
    LaunchedEffect(templates) {
        if (selectedTpl == null && templates.isNotEmpty()) {
            selectedTpl = templates.first()
        }
    }

    Scaffold(
        modifier = Modifier.padding(paddingValues),
        floatingActionButton = {
            // El FAB solo es relevante en la pestaña del formulario (tab 1).
            if (selectedTab == 1) {
                ExtendedFloatingActionButton(
                    onClick           = {
                        onSavePlan(
                            location, workType, level,
                            duration.toIntOrNull() ?: 60,
                            tables, selectedTpl?.id ?: templates.firstOrNull()?.id ?: 1,
                            "$selectedDate $selectedTime"
                        )
                    },
                    icon              = { Icon(Icons.Default.Check, contentDescription = null) },
                    text              = { Text("Guardar Plan", fontWeight = FontWeight.Bold) },
                    containerColor    = AquaOrange,
                    contentColor      = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {

            // ── Barra de pestañas ─────────────────────────────────────────────
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor   = AquaNavy,
                indicator        = { tabPositions ->
                    SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color    = AquaOrange
                    )
                }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick  = { onTabChange(0) },
                    text     = { Text("Programadas") },
                    icon     = { Icon(Icons.Default.List, contentDescription = null) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick  = { onTabChange(1) },
                    text     = { Text("Nueva Inmersión") },
                    icon     = { Icon(Icons.Default.Add, contentDescription = null) }
                )
            }

            // ── Contenido de la pestaña activa ────────────────────────────────
            AnimatedContent(targetState = selectedTab, label = "planner_tab") { tab ->
                when (tab) {
                    0 -> PlanListTab(
                        plans                = plans,
                        onNavigateToChecklist = onNavigateToChecklist
                    )
                    1 -> NewPlanFormTab(
                        location         = location,
                        workType         = workType,
                        duration         = duration,
                        tables           = tables,
                        level            = level,
                        templates        = templates,
                        selectedTpl      = selectedTpl,
                        selectedDate     = selectedDate,
                        selectedTime     = selectedTime,
                        onLocationChange = { location = it },
                        onWorkTypeChange = { workType = it },
                        onDurationChange = { duration = it },
                        onTablesChange   = { tables = it },
                        onLevelChange    = { level = it },
                        onTemplateChange = { selectedTpl = it },
                        onDateChange     = onDateChange,
                        onTimeChange     = onTimeChange
                    )
                }
            }
        }
    }
}

// ─── Tab: Lista de planes ─────────────────────────────────────────────────────

/**
 * Pestaña que lista todos los [ImmersionPlan] existentes.
 * Cada tarjeta incluye un acceso directo para iniciar el checklist del plan.
 */
@Composable
fun PlanListTab(
    plans                : List<ImmersionPlan>,
    onNavigateToChecklist: (planId: Int, type: ChecklistType) -> Unit
) {
    if (plans.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Sin planes registrados", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Usa la pestaña 'Nueva  Inmersión' para crear el primero.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        return
    }

    LazyColumn(
        contentPadding      = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(plans) { plan ->
            val checkType = if (plan.status == ImmersionStatus.PLANIFICADA) ChecklistType.PRE else ChecklistType.POST
            PlanCard(plan = plan, onChecklistClick = { onNavigateToChecklist(plan.id, checkType) })
        }
    }
}

/**
 * Tarjeta que representa un [ImmersionPlan] en el listado.
 *
 * Muestra la ubicación, tipo de faena, nivel y estado del plan.
 * El estado se renderiza con un color semántico:
 * - PLANIFICADA → [AquaWarning] (amarillo)
 * - EN_CURSO    → [AquaDanger]  (rojo, indica urgencia)
 * - FINALIZADA  → [AquaSuccess] (verde)
 */
@Composable
fun PlanCard(
    plan            : ImmersionPlan,
    onChecklistClick: () -> Unit
) {
    val statusColor = when (plan.status) {
        ImmersionStatus.PLANIFICADA -> AquaWarning
        ImmersionStatus.EN_CURSO    -> AquaDanger
        ImmersionStatus.FINALIZADA  -> AquaSuccess
    }
    val statusLabel = when (plan.status) {
        ImmersionStatus.PLANIFICADA -> "Planificada"
        ImmersionStatus.EN_CURSO    -> "En Curso"
        ImmersionStatus.FINALIZADA  -> "Finalizada"
    }

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        border   = BorderStroke(1.dp, AquaSurfaceVariant),
        colors   = CardDefaults.outlinedCardColors(containerColor = AquaSurface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Text(
                    text       = plan.location,
                    style      = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier   = Modifier.weight(1f)
                )
                Badge(containerColor = statusColor) {
                    Text(
                        text  = statusLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            Text(
                text  = "${plan.workType}  ·  ${plan.immersionLevel.displayName()}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text  = "Duración estimada: ${plan.durationMinutes} min",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text  = "Fecha: ${plan.date}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (plan.status != ImmersionStatus.FINALIZADA) {
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = AquaSurfaceVariant)
                TextButton(
                    onClick = onChecklistClick,
                    colors  = ButtonDefaults.textButtonColors(contentColor = AquaOrange)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text  = if (plan.status == ImmersionStatus.PLANIFICADA) "Iniciar Checklist Pre" else "Ejecutar Checklist Post",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

// ─── Tab: Formulario nuevo plan ───────────────────────────────────────────────

/**
 * Formulario para crear un nuevo [ImmersionPlan].
 *
 * Sigue el patrón Stateless: todo el estado del formulario vive en [PlannerContent]
 * y se pasa hacia abajo como parámetros. Los cambios se comunican hacia arriba
 * mediante callbacks `on*Change`.
 *
 * @param onLocationChange Callback al modificar el campo de ubicación.
 * @param onWorkTypeChange Callback al modificar el tipo de faena.
 * @param onDurationChange Callback al modificar la duración estimada.
 * @param onTablesChange Callback al modificar las recomendaciones de tablas.
 * @param onLevelChange Callback al seleccionar el nivel de inmersión.
 * @param onTemplateChange Callback al seleccionar una plantilla de seguridad.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewPlanFormTab(
    location          : String,
    workType          : String,
    duration          : String,
    tables            : String,
    level             : ImmersionLevel,
    templates         : List<Template>,
    selectedTpl       : Template?,
    selectedDate      : String,
    selectedTime      : String,
    onLocationChange  : (String) -> Unit,
    onWorkTypeChange  : (String) -> Unit,
    onDurationChange  : (String) -> Unit,
    onTablesChange    : (String) -> Unit,
    onLevelChange     : (ImmersionLevel) -> Unit,
    onTemplateChange  : (Template?) -> Unit,
    onDateChange      : (String) -> Unit,
    onTimeChange      : (String) -> Unit
) {
    // ── Control de Diálogos Nativos de Material 3 ──────────────────────────────
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = System.currentTimeMillis()
    )

    val timePickerState = rememberTimePickerState(
        initialHour = 8,
        initialMinute = 30,
        is24Hour = true
    )

    // ── Diálogo Nativo: DatePickerDialog de Material 3 ────────────────────────
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    showDatePicker = false
                    datePickerState.selectedDateMillis?.let { millis ->
                        // Formatear epoch millis usando SimpleDateFormat con zona horaria UTC
                        // Compatible con Android API 24+ sin necesidad de librerías de desugaring
                        val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply {
                            timeZone = TimeZone.getTimeZone("UTC")
                        }
                        val formattedDate = formatter.format(Date(millis))
                        onDateChange(formattedDate)
                    }
                }) {
                    Text("Confirmar", color = AquaOrange, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancelar", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            colors = DatePickerDefaults.colors(
                containerColor = AquaNavy
            )
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    containerColor = AquaNavy,
                    titleContentColor = AquaOrange,
                    headlineContentColor = Color.White,
                    selectedDayContainerColor = AquaOrange,
                    selectedDayContentColor = Color.White,
                    todayDateBorderColor = AquaOrange,
                    todayContentColor = AquaOrange
                )
            )
        }
    }

    // ── Diálogo Nativo: TimePicker de Material 3 ──────────────────────────────
    if (showTimePicker) {
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    showTimePicker = false
                    val formattedHour = timePickerState.hour.toString().padStart(2, '0')
                    val formattedMinute = timePickerState.minute.toString().padStart(2, '0')
                    onTimeChange("$formattedHour:$formattedMinute")
                }) {
                    Text("Confirmar", color = AquaOrange, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("Cancelar", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            title = {
                Text(
                    text = "Hora de Inicio de la Faena",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = AquaOrange
                )
            },
            text = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    TimePicker(
                        state = timePickerState,
                        colors = TimePickerDefaults.colors(
                            clockDialColor = AquaSurface,
                            selectorColor = AquaOrange,
                            timeSelectorSelectedContainerColor = AquaOrange,
                            timeSelectorUnselectedContainerColor = AquaSurfaceVariant
                        )
                    )
                }
            },
            containerColor = AquaNavy
        )
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor   = AquaOrange,
        unfocusedBorderColor = AquaSurfaceVariant,
        focusedLabelColor    = AquaOrange,
        cursorColor          = AquaOrange
    )

    LazyColumn(
        contentPadding      = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text       = "Detalles del plan",
                style      = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }

        // ── Recurso Nativo 1: Selector de Fecha y Hora de la Faena ─────────────
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors   = CardDefaults.cardColors(containerColor = AquaNavy),
                shape    = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text       = "🗓️ Programación de Faena (Recurso Nativo)",
                        style      = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color      = AquaOrange
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text  = "Define fecha y hora de inicio requeridas para la bitácora DIRECTEMAR:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Tarjeta interactiva para Fecha (abre DatePickerDialog M3)
                        OutlinedCard(
                            onClick  = { showDatePicker = true },
                            modifier = Modifier.weight(1f),
                            border   = BorderStroke(1.dp, AquaOrange),
                            colors   = CardDefaults.outlinedCardColors(containerColor = AquaSurface)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text       = "📅 Fecha",
                                    style      = MaterialTheme.typography.labelSmall,
                                    color      = AquaOrange,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text       = selectedDate,
                                    style      = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Tarjeta interactiva para Hora (abre TimePicker M3)
                        OutlinedCard(
                            onClick  = { showTimePicker = true },
                            modifier = Modifier.weight(1f),
                            border   = BorderStroke(1.dp, AquaOrange),
                            colors   = CardDefaults.outlinedCardColors(containerColor = AquaSurface)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text       = "⏰ Hora Inicio",
                                    style      = MaterialTheme.typography.labelSmall,
                                    color      = AquaOrange,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text       = "$selectedTime hrs",
                                    style      = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text       = "✓ Programada para: $selectedDate a las $selectedTime hrs",
                        style      = MaterialTheme.typography.labelSmall,
                        color      = AquaSuccess,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Campo: Ubicación
        item {
            OutlinedTextField(
                value         = location,
                onValueChange = onLocationChange,
                label         = { Text("Ubicación (ej. Jaula 12 — Sector B)") },
                modifier      = Modifier.fillMaxWidth(),
                singleLine    = true,
                colors        = fieldColors
            )
        }

        // Campo: Tipo de faena
        item {
            OutlinedTextField(
                value         = workType,
                onValueChange = onWorkTypeChange,
                label         = { Text("Tipo de faena (ej. Cosecha, Mantención)") },
                modifier      = Modifier.fillMaxWidth(),
                singleLine    = true,
                colors        = fieldColors
            )
        }

        // Campo: Duración estimada
        item {
            OutlinedTextField(
                value         = duration,
                onValueChange = onDurationChange,
                label         = { Text("Duración estimada (minutos)") },
                modifier      = Modifier.fillMaxWidth(),
                singleLine    = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors        = fieldColors
            )
        }

        // Selector: Nivel de inmersión
        item {
            LevelDropdown(
                selected = level,
                onSelect = onLevelChange,
                fieldColors = fieldColors
            )
        }

        // Selector: Plantilla de seguridad
        item {
            TemplateDropdown(
                templates   = templates,
                selected    = selectedTpl,
                onSelect    = onTemplateChange,
                fieldColors = fieldColors
            )
        }

        // Campo: Tablas y recomendaciones
        item {
            OutlinedTextField(
                value         = tables,
                onValueChange = onTablesChange,
                label         = { Text("Tablas de descompresión / Recomendaciones") },
                modifier      = Modifier.fillMaxWidth(),
                minLines      = 3,
                colors        = fieldColors
            )
        }

        // Espacio para que el FAB no tape el último campo
        item { Spacer(Modifier.height(72.dp)) }
    }
}

/**
 * Dropdown para seleccionar el [ImmersionLevel] de la inmersión.
 * Usa [ExposedDropdownMenuBox] de Material3 para el comportamiento de apertura/cierre.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LevelDropdown(
    selected    : ImmersionLevel,
    onSelect    : (ImmersionLevel) -> Unit,
    fieldColors : androidx.compose.material3.TextFieldColors
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded         = expanded,
        onExpandedChange = { expanded = it }
    ) {
        OutlinedTextField(
            value         = selected.displayName(),
            onValueChange = {},
            readOnly      = true,
            label         = { Text("Nivel de inmersión") },
            trailingIcon  = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier      = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable),
            colors        = fieldColors
        )
        ExposedDropdownMenu(
            expanded         = expanded,
            onDismissRequest = { expanded = false },
            containerColor   = AquaSurface
        ) {
            ImmersionLevel.entries.forEach { lvl ->
                DropdownMenuItem(
                    text    = { Text(lvl.displayName()) },
                    onClick = { onSelect(lvl); expanded = false }
                )
            }
        }
    }
}

/**
 * Dropdown para seleccionar una [Template] de seguridad.
 * Muestra el título y tipo de faena de cada plantilla disponible.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplateDropdown(
    templates   : List<Template>,
    selected    : Template?,
    onSelect    : (Template?) -> Unit,
    fieldColors : androidx.compose.material3.TextFieldColors
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded         = expanded,
        onExpandedChange = { expanded = it }
    ) {
        OutlinedTextField(
            value         = selected?.title ?: "Sin plantilla seleccionada",
            onValueChange = {},
            readOnly      = true,
            label         = { Text("Plantilla de seguridad") },
            trailingIcon  = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier      = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable),
            colors        = fieldColors
        )
        ExposedDropdownMenu(
            expanded         = expanded,
            onDismissRequest = { expanded = false },
            containerColor   = AquaSurface
        ) {
            DropdownMenuItem(
                text    = { Text("Sin plantilla", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                onClick = { onSelect(null); expanded = false }
            )
            templates.forEach { tpl ->
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(tpl.title, fontWeight = FontWeight.SemiBold)
                            Text(
                                text  = tpl.workType,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    onClick = { onSelect(tpl); expanded = false }
                )
            }
        }
    }
}

// ─── Helpers de presentación ──────────────────────────────────────────────────

/**
 * Convierte el [ImmersionLevel] a su etiqueta legible en español para la UI.
 */
fun ImmersionLevel.displayName(): String = when (this) {
    ImmersionLevel.BASICO      -> "Básico"
    ImmersionLevel.INTERMEDIO  -> "Intermedio"
    ImmersionLevel.COMERCIAL   -> "Comercial"
    ImmersionLevel.ESPECIALISTA -> "Especialista"
}

// ─── Preview ─────────────────────────────────────────────────────────────────

@Preview(showBackground = true)
@Composable
fun PlannerContentPreview() {
    AquaCheckTheme {
        PlannerContent(
            plans     = listOf(
                ImmersionPlan(1, "2026-09-18 08:30", "Jaula 12 — Sector B", "Equipo X",
                    "Cosecha", ImmersionLevel.COMERCIAL, true, 90, "Tabla US Navy", 1,
                    ImmersionStatus.PLANIFICADA)
            ),
            templates             = emptyList(),
            selectedTab           = 0,
            selectedDate          = "20/10/2026",
            selectedTime          = "08:30",
            onTabChange           = {},
            onSavePlan            = { _, _, _, _, _, _, _ -> },
            onNavigateToChecklist = { _, _ -> }
        )
    }
}
