package com.example.aquacheck.view.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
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
import com.example.aquacheck.ui.theme.AquaNavy
import com.example.aquacheck.ui.theme.AquaOrange
import com.example.aquacheck.viewmodel.PlanFormState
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
        onSavePlan            = { formState ->
            viewModel.saveNewPlan(formState)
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
    onSavePlan           : (PlanFormState) -> Unit,
    onNavigateToChecklist: (planId: Int, type: ChecklistType) -> Unit
) {
    // Estado del formulario de nueva inmersión encapsulado en PlanFormState (Patrón UI State)
    var formState by remember {
        mutableStateOf(PlanFormState(selectedDate = selectedDate, selectedTime = selectedTime))
    }

    // Sincronizar fecha y hora cuando cambian externamente desde el ViewModel
    LaunchedEffect(selectedDate, selectedTime) {
        formState = formState.copy(selectedDate = selectedDate, selectedTime = selectedTime)
    }

    // Preseleccionar automáticamente la primera plantilla disponible al cargar
    LaunchedEffect(templates) {
        if (formState.selectedTpl == null && templates.isNotEmpty()) {
            formState = formState.copy(selectedTpl = templates.first())
        }
    }

    Scaffold(
        modifier = Modifier.padding(paddingValues),
        floatingActionButton = {
            // El FAB solo es relevante en la pestaña del formulario (tab 1).
            if (selectedTab == 1) {
                ExtendedFloatingActionButton(
                    onClick           = { onSavePlan(formState) },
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
            SecondaryTabRow(
                selectedTabIndex = selectedTab,
                containerColor   = AquaNavy,
                indicator        = {
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(selectedTab),
                        color    = AquaOrange
                    )
                }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick  = { onTabChange(0) },
                    text     = { Text("Programadas") },
                    icon     = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) }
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
                        formState    = formState,
                        templates    = templates,
                        onFormChange = { updated ->
                            formState = updated
                            if (updated.selectedDate != selectedDate) onDateChange(updated.selectedDate)
                            if (updated.selectedTime != selectedTime) onTimeChange(updated.selectedTime)
                        }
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
            onSavePlan            = {},
            onNavigateToChecklist = { _, _ -> }
        )
    }
}
