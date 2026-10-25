package com.example.aquacheck.view.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.example.aquacheck.model.local.entities.displayName
import com.example.aquacheck.ui.theme.AquaDanger
import com.example.aquacheck.ui.theme.AquaNavy
import com.example.aquacheck.ui.theme.AquaOrange
import com.example.aquacheck.ui.theme.AquaSuccess
import com.example.aquacheck.ui.theme.AquaSurface
import com.example.aquacheck.ui.theme.AquaSurfaceVariant
import com.example.aquacheck.ui.theme.AquaWarning
import com.example.aquacheck.viewmodel.PlanFormState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Componentes secundarios y formularios de soporte para la pantalla de Planificador.
 *
 * Desacoplados de [PlannerScreen.kt] para cumplir con el Principio de Responsabilidad Única (SRP),
 * manteniendo la pantalla principal enfocada en la orquestación del flujo y el listado de planes.
 */

// ─── Tarjeta de Inmersión Programada ──────────────────────────────────────────

/**
 * Tarjeta que representa un [ImmersionPlan] en el listado de inmersiones programadas.
 *
 * Muestra la ubicación, tipo de faena, nivel y estado del plan.
 * El estado se renderiza con un color semántico:
 * - PLANIFICADA → [AquaWarning] (amarillo)
 * - EN_CURSO    → [AquaDanger]  (rojo, indica faena activa)
 * - FINALIZADA  → [AquaSuccess] (verde)
 *
 * @param plan Instancia del plan de inmersión a representar.
 * @param onChecklistClick Acción para iniciar o ejecutar el checklist correspondiente.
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
                        text     = statusLabel,
                        style    = MaterialTheme.typography.labelSmall,
                        color    = MaterialTheme.colorScheme.onPrimary,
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
 * Formulario para crear un nuevo [ImmersionPlan].
 *
 * Sigue el patrón Stateless mediante [PlanFormState]: todo el estado del formulario está encapsulado
 * en un único objeto inmutable, reduciendo el acoplamiento y evitando la explosión de parámetros
 * (Prop Drilling). Cada modificación emite un nuevo estado inmutable a través de [onFormChange].
 *
 * @param formState Estado inmutable con todos los valores actuales del formulario.
 * @param templates Lista de plantillas de checklist disponibles.
 * @param onFormChange Callback invocado cada vez que un campo cambia su valor.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewPlanFormTab(
    formState   : PlanFormState,
    templates   : List<Template>,
    onFormChange: (PlanFormState) -> Unit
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
                        onFormChange(formState.copy(selectedDate = formattedDate))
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
                    onFormChange(formState.copy(selectedTime = "$formattedHour:$formattedMinute"))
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
                                    text       = formState.selectedDate,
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
                                    text       = "${formState.selectedTime} hrs",
                                    style      = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text       = "✓ Programada para: ${formState.selectedDate} a las ${formState.selectedTime} hrs",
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
                value         = formState.location,
                onValueChange = { onFormChange(formState.copy(location = it)) },
                label         = { Text("Ubicación (ej. Jaula 12 — Sector B)") },
                modifier      = Modifier.fillMaxWidth(),
                singleLine    = true,
                colors        = fieldColors
            )
        }

        // Campo: Tipo de faena
        item {
            OutlinedTextField(
                value         = formState.workType,
                onValueChange = { onFormChange(formState.copy(workType = it)) },
                label         = { Text("Tipo de faena (ej. Cosecha, Mantención)") },
                modifier      = Modifier.fillMaxWidth(),
                singleLine    = true,
                colors        = fieldColors
            )
        }

        // Campo: Duración estimada
        item {
            OutlinedTextField(
                value         = formState.duration,
                onValueChange = { onFormChange(formState.copy(duration = it)) },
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
                selected = formState.level,
                onSelect = { onFormChange(formState.copy(level = it)) },
                fieldColors = fieldColors
            )
        }

        // Selector: Plantilla de seguridad
        item {
            TemplateDropdown(
                templates   = templates,
                selected    = formState.selectedTpl,
                onSelect    = { onFormChange(formState.copy(selectedTpl = it)) },
                fieldColors = fieldColors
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

        // Espacio para que el FAB no tape el último campo
        item { Spacer(Modifier.height(72.dp)) }
    }
}

// ─── Selectores Dropdown ──────────────────────────────────────────────────────

/**
 * Dropdown para seleccionar el [ImmersionLevel] de la inmersión.
 * Usa [ExposedDropdownMenuBox] de Material3 para el comportamiento de apertura/cierre.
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
    fieldColors : TextFieldColors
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
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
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
