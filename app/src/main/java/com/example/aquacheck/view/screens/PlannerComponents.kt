package com.example.aquacheck.view.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.aquacheck.model.local.entities.ImmersionLevel
import com.example.aquacheck.model.local.entities.ImmersionPlan
import com.example.aquacheck.model.local.entities.ImmersionStatus
import com.example.aquacheck.model.local.entities.Template
import com.example.aquacheck.model.local.entities.User
import com.example.aquacheck.model.local.entities.UserRole
import com.example.aquacheck.model.local.entities.displayName
import com.example.aquacheck.ui.theme.aquaColors
import com.example.aquacheck.ui.theme.aquaTextFieldColors
import com.example.aquacheck.viewmodel.PlanFormState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// ─── Pestaña: Listado de Planes de Inmersión ──────────────────────────────────

/**
 * Pestaña que lista los [ImmersionPlan] registrados en el sistema.
 */
@Composable
fun PlanListTab(
    plans                 : List<ImmersionPlan>,
    onNavigateToChecklist : (planId: Int) -> Unit
) {
    if (plans.isEmpty()) {
        Box(
            modifier         = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text  = "No hay inmersiones programadas.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        LazyColumn(
            contentPadding      = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(plans, key = { it.id }) { plan ->
                PlanCard(
                    plan             = plan,
                    onChecklistClick = { onNavigateToChecklist(plan.id) }
                )
            }
        }
    }
}

/**
 * Tarjeta que representa un [ImmersionPlan] en el listado de inmersiones programadas.
 */
@Composable
fun PlanCard(
    plan            : ImmersionPlan,
    onChecklistClick: () -> Unit
) {
    val (statusBg, statusFg) = when (plan.status) {
        ImmersionStatus.PLANIFICADA -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        ImmersionStatus.EN_CURSO    -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        ImmersionStatus.FINALIZADA  -> MaterialTheme.aquaColors.successContainer to MaterialTheme.aquaColors.onSuccessContainer
    }
    val statusLabel = when (plan.status) {
        ImmersionStatus.PLANIFICADA -> "Planificada"
        ImmersionStatus.EN_CURSO    -> "En Curso"
        ImmersionStatus.FINALIZADA  -> "Finalizada"
    }

    OutlinedCard(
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
                Text(
                    text       = plan.location,
                    style      = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color      = MaterialTheme.colorScheme.onSurface,
                    modifier   = Modifier.weight(1f)
                )
                Badge(containerColor = statusBg) {
                    Text(
                        text     = statusLabel,
                        style    = MaterialTheme.typography.labelSmall,
                        color    = statusFg,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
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
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                TextButton(
                    onClick = onChecklistClick,
                    colors  = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text       = if (plan.status == ImmersionStatus.PLANIFICADA) "Iniciar Checklist Pre" else "Ejecutar Checklist Post",
                        style      = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

// ─── Pestaña: Formulario de Nueva Inmersión ───────────────────────────────────

/**
 * Formulario para crear un nuevo [ImmersionPlan] con validación visual reactiva
 * y asignación completa de la dotación de buceo (Supervisor, Buzos, Buzo de Emergencia).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewPlanFormTab(
    formState    : PlanFormState,
    templates    : List<Template>,
    users        : List<User> = emptyList(),
    onFormChange : (PlanFormState) -> Unit,
    onAddDiver   : (User) -> Unit = {},
    onRemoveDiver: (Int) -> Unit = {}
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = System.currentTimeMillis()
    )

    val timePickerState = rememberTimePickerState(
        initialHour   = 8,
        initialMinute = 30,
        is24Hour      = true
    )

    // ── Diálogo Nativo: DatePickerDialog ─────────────────────────────────────
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    showDatePicker = false
                    datePickerState.selectedDateMillis?.let { millis ->
                        val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply {
                            timeZone = TimeZone.getTimeZone("UTC")
                        }
                        val formattedDate = formatter.format(Date(millis))
                        onFormChange(formState.copy(selectedDate = formattedDate, dateTimeError = null))
                    }
                }) {
                    Text("Confirmar", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancelar", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            colors = DatePickerDefaults.colors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            DatePicker(
                state  = datePickerState,
                colors = DatePickerDefaults.colors(
                    containerColor            = MaterialTheme.colorScheme.surface,
                    titleContentColor         = MaterialTheme.colorScheme.primary,
                    headlineContentColor      = MaterialTheme.colorScheme.onSurface,
                    selectedDayContainerColor = MaterialTheme.colorScheme.primary,
                    selectedDayContentColor   = MaterialTheme.colorScheme.onPrimary,
                    todayDateBorderColor      = MaterialTheme.colorScheme.primary,
                    todayContentColor         = MaterialTheme.colorScheme.primary
                )
            )
        }
    }

    // ── Diálogo Nativo: TimePicker ───────────────────────────────────────────
    if (showTimePicker) {
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    showTimePicker = false
                    val formattedHour = timePickerState.hour.toString().padStart(2, '0')
                    val formattedMinute = timePickerState.minute.toString().padStart(2, '0')
                    onFormChange(formState.copy(selectedTime = "$formattedHour:$formattedMinute", dateTimeError = null))
                }) {
                    Text("Confirmar", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("Cancelar", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            title = {
                Text(
                    text       = "Hora de Inicio de la Faena",
                    style      = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color      = MaterialTheme.colorScheme.primary
                )
            },
            text = {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TimePicker(
                        state  = timePickerState,
                        colors = TimePickerDefaults.colors(
                            clockDialColor                       = MaterialTheme.colorScheme.surfaceVariant,
                            selectorColor                        = MaterialTheme.colorScheme.primary,
                            timeSelectorSelectedContainerColor   = MaterialTheme.colorScheme.primaryContainer,
                            timeSelectorSelectedContentColor     = MaterialTheme.colorScheme.onPrimaryContainer,
                            timeSelectorUnselectedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            timeSelectorUnselectedContentColor   = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }

    val fieldColors = aquaTextFieldColors()

    LazyColumn(
        contentPadding      = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text       = "Detalles de la Planificación",
                style      = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color      = MaterialTheme.colorScheme.onSurface
            )
        }

        if (formState.portClosedError != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors   = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    border   = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                ) {
                    Text(
                        text       = "⚓ ${formState.portClosedError}",
                        style      = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color      = MaterialTheme.colorScheme.onErrorContainer,
                        modifier   = Modifier.padding(12.dp)
                    )
                }
            }
        }

        // ── Centro Acuícola y Rango de Profundidad (Requerimiento EFT) ────────
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors   = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape    = RoundedCornerShape(12.dp),
                border   = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text       = "📍 Centro Acuícola",
                        style      = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color      = MaterialTheme.colorScheme.primary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement   = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Centro Melinka", "Centro Huito", "Centro Quellón", "Centro Calbuco").forEach { center ->
                            FilterChip(
                                selected = formState.centerName == center,
                                onClick  = { onFormChange(formState.copy(centerName = center)) },
                                label    = { Text(center, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Text(
                        text       = "📏 Rango de Profundidad",
                        style      = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color      = MaterialTheme.colorScheme.primary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement   = Arrangement.spacedBy(6.dp)
                    ) {
                        com.example.aquacheck.model.local.entities.DepthRange.entries.forEach { range ->
                            FilterChip(
                                selected = formState.depthRange == range,
                                onClick  = { onFormChange(formState.copy(depthRange = range)) },
                                label    = { Text(range.label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                    if (formState.depthRange.requiresEquipmentPhoto) {
                        Text(
                            text       = "⚠️ Sobre 20 m: fotografía de maleta/equipo obligatoria para cerrar la faena.",
                            style      = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color      = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }

        // ── Recurso Nativo 1: Selector de Fecha y Hora de la Faena ─────────────
        item {
            Card(
                modifier  = Modifier.fillMaxWidth(),
                colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape     = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                border    = BorderStroke(
                    1.dp,
                    if (formState.dateTimeError != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline
                )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text       = "🗓️ Programación de Faena (Recurso Nativo)",
                        style      = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color      = MaterialTheme.colorScheme.primary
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
                        OutlinedCard(
                            onClick   = { showDatePicker = true },
                            modifier  = Modifier.weight(1f),
                            elevation = CardDefaults.outlinedCardElevation(defaultElevation = 1.dp),
                            border    = BorderStroke(
                                1.dp,
                                if (formState.dateTimeError != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline
                            ),
                            colors    = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text       = "📅 Fecha",
                                    style      = MaterialTheme.typography.labelSmall,
                                    color      = if (formState.dateTimeError != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text       = formState.selectedDate,
                                    style      = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color      = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        OutlinedCard(
                            onClick   = { showTimePicker = true },
                            modifier  = Modifier.weight(1f),
                            elevation = CardDefaults.outlinedCardElevation(defaultElevation = 1.dp),
                            border    = BorderStroke(
                                1.dp,
                                if (formState.dateTimeError != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline
                            ),
                            colors    = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text       = "⏰ Hora Inicio",
                                    style      = MaterialTheme.typography.labelSmall,
                                    color      = if (formState.dateTimeError != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text       = "${formState.selectedTime} hrs",
                                    style      = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color      = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    if (formState.dateTimeError != null) {
                        Text(
                            text       = "⚠️ ${formState.dateTimeError}",
                            style      = MaterialTheme.typography.labelSmall,
                            color      = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Text(
                            text       = "✓ Programada para: ${formState.selectedDate} a las ${formState.selectedTime} hrs",
                            style      = MaterialTheme.typography.labelSmall,
                            color      = MaterialTheme.aquaColors.success,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // ── Sección: Dotación de Personal de Buceo (DIRECTEMAR) ────────────────
        item {
            Card(
                modifier  = Modifier.fillMaxWidth(),
                colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape     = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                border    = BorderStroke(
                    1.dp,
                    if (formState.supervisorError != null || formState.diversError != null || formState.standbyDiverError != null) {
                        MaterialTheme.colorScheme.error
                    } else MaterialTheme.colorScheme.outline
                )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text       = "👥 Dotación de Buceo (DIRECTEMAR)",
                        style      = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color      = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text  = "Asigna el Supervisor a cargo, buzo(s) ejecutores y buzo de emergencia:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))

                    // 1. Selector de Supervisor
                    val supervisors = users.filter { it.role == UserRole.SUPERVISOR }
                    UserDropdown(
                        label        = "Supervisor de Buceo a Cargo",
                        users        = supervisors,
                        selected     = formState.selectedSupervisor,
                        onSelect     = { onFormChange(formState.copy(selectedSupervisor = it, supervisorError = null)) },
                        fieldColors  = fieldColors,
                        isError      = formState.supervisorError != null,
                        errorMessage = formState.supervisorError
                    )

                    Spacer(Modifier.height(14.dp))

                    // 2. Selección de Buzos Principales con botón para añadir más
                    Text(
                        text       = "Buzo(s) de la Faena:",
                        style      = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color      = if (formState.diversError != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(6.dp))

                    // Lista de buzos seleccionados en Chips
                    if (formState.selectedDivers.isNotEmpty()) {
                        Row(
                            modifier              = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            formState.selectedDivers.forEach { diver ->
                                InputChip(
                                    selected = true,
                                    onClick  = {},
                                    label    = { Text(diver.name, style = MaterialTheme.typography.labelSmall) },
                                    trailingIcon = {
                                        IconButton(
                                            onClick  = { onRemoveDiver(diver.id) },
                                            modifier = Modifier.size(20.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.Close,
                                                contentDescription = "Remover buzo",
                                                modifier            = Modifier.size(14.dp),
                                                tint                = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        }
                                    },
                                    colors = InputChipDefaults.inputChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        selectedLabelColor     = MaterialTheme.colorScheme.onSecondaryContainer,
                                        trailingIconColor      = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }

                    // Selector para añadir nuevo buzo
                    val availableDivers = users.filter { it.role == UserRole.BUZO }
                    var candidateDiver by remember { mutableStateOf<User?>(null) }
                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        verticalAlignment     = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            UserDropdown(
                                label        = "Elegir buzo...",
                                users        = availableDivers,
                                selected     = candidateDiver,
                                onSelect     = { candidateDiver = it },
                                fieldColors  = fieldColors,
                                isError      = formState.diversError != null,
                                errorMessage = null
                            )
                        }
                        Button(
                            onClick = {
                                candidateDiver?.let { diver ->
                                    onAddDiver(diver)
                                    candidateDiver = null
                                }
                            },
                            enabled  = candidateDiver != null,
                            colors   = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor   = MaterialTheme.colorScheme.onPrimary
                            ),
                            shape    = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(52.dp)
                        ) {
                            Text("+ Añadir", fontWeight = FontWeight.Bold)
                        }
                    }
                    if (formState.diversError != null) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text  = formState.diversError,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    // 3. Selector de Buzo de Emergencia
                    val standbyDivers = users.filter { it.role == UserRole.BUZO_DE_EMERGENCIA || it.role == UserRole.BUZO }
                    UserDropdown(
                        label        = "Buzo de Emergencia en Superficie (Standby)",
                        users        = standbyDivers,
                        selected     = formState.selectedStandbyDiver,
                        onSelect     = { onFormChange(formState.copy(selectedStandbyDiver = it, standbyDiverError = null)) },
                        fieldColors  = fieldColors,
                        isError      = formState.standbyDiverError != null,
                        errorMessage = formState.standbyDiverError
                    )
                }
            }
        }

        // Campo: Ubicación
        item {
            OutlinedTextField(
                value          = formState.location,
                onValueChange  = { onFormChange(formState.copy(location = it)) },
                label          = { Text("Ubicación (ej. Jaula 12 — Sector B)") },
                modifier       = Modifier.fillMaxWidth(),
                singleLine     = true,
                colors         = fieldColors,
                isError        = formState.locationError != null,
                supportingText = {
                    formState.locationError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            )
        }

        // Campo: Tipo de faena
        item {
            OutlinedTextField(
                value          = formState.workType,
                onValueChange  = { onFormChange(formState.copy(workType = it)) },
                label          = { Text("Tipo de faena (ej. Cosecha, Mantención)") },
                modifier       = Modifier.fillMaxWidth(),
                singleLine     = true,
                colors         = fieldColors,
                isError        = formState.workTypeError != null,
                supportingText = {
                    formState.workTypeError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            )
        }

        // Campo: Duración estimada
        item {
            OutlinedTextField(
                value           = formState.duration,
                onValueChange   = { onFormChange(formState.copy(duration = it)) },
                label           = { Text("Duración estimada (minutos)") },
                modifier        = Modifier.fillMaxWidth(),
                singleLine      = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors          = fieldColors,
                isError         = formState.durationError != null,
                supportingText  = {
                    formState.durationError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            )
        }

        // Selector: Nivel de inmersión
        item {
            LevelDropdown(
                selected    = formState.level,
                onSelect    = { onFormChange(formState.copy(level = it)) },
                fieldColors = fieldColors
            )
        }

        // Selector: Plantilla de seguridad
        item {
            TemplateDropdown(
                templates    = templates,
                selected     = formState.selectedTpl,
                onSelect     = { onFormChange(formState.copy(selectedTpl = it)) },
                fieldColors  = fieldColors,
                isError      = formState.templateError != null,
                errorMessage = formState.templateError
            )
        }

        // Campo: Tablas y recomendaciones
        item {
            OutlinedTextField(
                value         = formState.tables,
                onValueChange = { onFormChange(formState.copy(tables = it)) },
                label         = { Text("Tablas de descompresión / Recomendaciones") },
                modifier      = Modifier.fillMaxWidth(),
                minLines      = 3,
                colors        = fieldColors
            )
        }

        item { Spacer(Modifier.height(72.dp)) }
    }
}

// ─── Selectores Dropdown de Personal y Configuración ─────────────────────────

/**
 * Dropdown reutilizable para seleccionar un [User] según su rol en la faena.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserDropdown(
    label        : String,
    users        : List<User>,
    selected     : User?,
    onSelect     : (User) -> Unit,
    fieldColors  : TextFieldColors,
    isError      : Boolean = false,
    errorMessage : String? = null
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded         = expanded,
        onExpandedChange = { expanded = it }
    ) {
        OutlinedTextField(
            value          = selected?.name ?: "Seleccione $label",
            onValueChange  = {},
            readOnly       = true,
            label          = { Text(label) },
            trailingIcon   = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier       = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
            colors         = fieldColors,
            isError        = isError,
            supportingText = {
                errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        )
        ExposedDropdownMenu(
            expanded         = expanded,
            onDismissRequest = { expanded = false },
            containerColor   = MaterialTheme.colorScheme.surface
        ) {
            users.forEach { user ->
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(user.name, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                text  = user.role.displayName(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    onClick = { onSelect(user); expanded = false }
                )
            }
        }
    }
}

/**
 * Dropdown para seleccionar el [ImmersionLevel] de la inmersión.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LevelDropdown(
    selected    : ImmersionLevel,
    onSelect    : (ImmersionLevel) -> Unit,
    fieldColors : TextFieldColors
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
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
            colors        = fieldColors
        )
        ExposedDropdownMenu(
            expanded         = expanded,
            onDismissRequest = { expanded = false },
            containerColor   = MaterialTheme.colorScheme.surface
        ) {
            ImmersionLevel.entries.forEach { lvl ->
                DropdownMenuItem(
                    text    = { Text(lvl.displayName(), color = MaterialTheme.colorScheme.onSurface) },
                    onClick = { onSelect(lvl); expanded = false }
                )
            }
        }
    }
}

/**
 * Dropdown para seleccionar una [Template] de seguridad.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplateDropdown(
    templates    : List<Template>,
    selected     : Template?,
    onSelect     : (Template?) -> Unit,
    fieldColors  : TextFieldColors,
    isError      : Boolean = false,
    errorMessage : String? = null
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded         = expanded,
        onExpandedChange = { expanded = it }
    ) {
        OutlinedTextField(
            value          = selected?.title ?: "Sin plantilla seleccionada",
            onValueChange  = {},
            readOnly       = true,
            label          = { Text("Plantilla de seguridad") },
            trailingIcon   = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier       = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
            colors         = fieldColors,
            isError        = isError,
            supportingText = {
                errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        )
        ExposedDropdownMenu(
            expanded         = expanded,
            onDismissRequest = { expanded = false },
            containerColor   = MaterialTheme.colorScheme.surface
        ) {
            DropdownMenuItem(
                text    = { Text("Sin plantilla", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                onClick = { onSelect(null); expanded = false }
            )
            templates.forEach { tpl ->
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(tpl.title, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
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
