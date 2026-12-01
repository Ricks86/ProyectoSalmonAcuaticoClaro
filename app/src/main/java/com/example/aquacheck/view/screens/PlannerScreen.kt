package com.example.aquacheck.view.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.example.aquacheck.model.local.entities.User
import com.example.aquacheck.model.repository.AquaCheckRepository
import com.example.aquacheck.ui.theme.AquaCheckTheme
import com.example.aquacheck.viewmodel.PlanFormState
import com.example.aquacheck.viewmodel.PlannerViewModel
import kotlinx.coroutines.launch

// ─── Pantalla Planificador (Stateful) ─────────────────────────────────────────

/**
 * Pantalla del Planificador de Inmersiones.
 *
 * Crea el [PlannerViewModel] y conecta los callbacks de la UI con las acciones del ViewModel.
 * Cumple con el Principio de Desacoplamiento MVVM y retroalimentación visual (Sprint 8):
 * - Gestiona la navegación entre pestañas y la retroalimentación reactiva mediante [SnackbarHost].
 * - Observa [PlannerViewModel.planSaved] para notificar al usuario tras un guardado exitoso.
 * - Conecta la dotación de buceo asignada desde la base de datos a través de [allUsers].
 *
 * @param repository Repositorio de datos para el ViewModel.
 * @param onNavigateBack Callback para volver al Dashboard al presionar Atrás.
 * @param onNavigateToChecklist Callback para navegar al checklist de un plan específico.
 */
@Composable
fun PlannerScreen(
    repository           : AquaCheckRepository,
    onNavigateBack       : () -> Unit,
    onNavigateToChecklist: (planId: Int, type: ChecklistType) -> Unit,
    paddingValues        : PaddingValues = PaddingValues(),
    isPortClosed         : Boolean = false
) {
    val viewModel: PlannerViewModel = viewModel(factory = PlannerViewModel.Factory(repository))
    LaunchedEffect(isPortClosed) {
        viewModel.setPortClosed(isPortClosed)
    }
    val allPlans   by viewModel.allPlans.collectAsState()
    val templates  by viewModel.templates.collectAsState()
    val allUsers   by viewModel.allUsers.collectAsState()
    val planSaved  by viewModel.planSaved.collectAsState()
    val formState  by viewModel.formState.collectAsState()

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    // Cuando el plan se guarda exitosamente tras superar todas las validaciones
    LaunchedEffect(planSaved) {
        if (planSaved) {
            coroutineScope.launch {
                snackbarHostState.showSnackbar("✓ Plan de inmersión validado y registrado exitosamente")
            }
            selectedTab = 0
            viewModel.onPlanSaveHandled()
        }
    }

    PlannerContent(
        plans                 = allPlans,
        templates             = templates,
        users                 = allUsers,
        selectedTab           = selectedTab,
        formState             = formState,
        snackbarHostState     = snackbarHostState,
        paddingValues         = paddingValues,
        onTabChange           = { selectedTab = it },
        onFormChange          = { viewModel.updateFormState(it) },
        onAddDiver            = viewModel::addDiver,
        onRemoveDiver         = viewModel::removeDiver,
        onSavePlan            = {
            val valid = viewModel.saveNewPlan(formState)
            if (!valid) {
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("⚠️ Complete o corrija los campos marcados en rojo antes de guardar")
                }
            }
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
 * - **Nueva Inmersión**: formulario reactivo con validación visual inmediata y dotación de personal.
 */
@Composable
fun PlannerContent(
    plans                : List<ImmersionPlan>,
    templates            : List<Template>,
    users                : List<User> = emptyList(),
    selectedTab          : Int,
    formState            : PlanFormState,
    snackbarHostState    : SnackbarHostState = remember { SnackbarHostState() },
    paddingValues        : PaddingValues = PaddingValues(),
    onTabChange          : (Int) -> Unit,
    onFormChange         : (PlanFormState) -> Unit,
    onAddDiver           : (User) -> Unit = {},
    onRemoveDiver        : (Int) -> Unit = {},
    onSavePlan           : (PlanFormState) -> Unit,
    onNavigateToChecklist: (planId: Int, type: ChecklistType) -> Unit
) {
    Scaffold(
        modifier            = Modifier.padding(paddingValues),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost        = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            // El FAB solo es relevante en la pestaña del formulario (tab 1).
            if (selectedTab == 1) {
                ExtendedFloatingActionButton(
                    onClick           = { onSavePlan(formState) },
                    icon              = { Icon(Icons.Default.Check, contentDescription = null) },
                    text              = { Text("Guardar Plan", fontWeight = FontWeight.Bold) },
                    containerColor    = MaterialTheme.colorScheme.primary,
                    contentColor      = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {

            // ── Barra de pestañas integrada directamente bajo el TopAppBar (0.dp separación) ──
            SecondaryTabRow(
                selectedTabIndex = selectedTab,
                containerColor   = MaterialTheme.colorScheme.surface,
                contentColor     = MaterialTheme.colorScheme.primary,
                divider          = {
                    HorizontalDivider(
                        thickness = 1.dp,
                        color     = MaterialTheme.colorScheme.outlineVariant
                    )
                },
                indicator        = {
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(selectedTab),
                        color    = MaterialTheme.colorScheme.primary
                    )
                }
            ) {
                Tab(
                    selected               = selectedTab == 0,
                    onClick                = { onTabChange(0) },
                    text                   = { Text("Programadas", fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium) },
                    icon                   = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) },
                    selectedContentColor   = MaterialTheme.colorScheme.primary,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Tab(
                    selected               = selectedTab == 1,
                    onClick                = { onTabChange(1) },
                    text                   = { Text("Nueva Inmersión", fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium) },
                    icon                   = { Icon(Icons.Default.Add, contentDescription = null) },
                    selectedContentColor   = MaterialTheme.colorScheme.primary,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // ── Contenido de la pestaña activa ────────────────────────────────
            AnimatedContent(targetState = selectedTab, label = "planner_tab") { tab ->
                when (tab) {
                    0 -> PlanListTab(
                        plans                 = plans,
                        onNavigateToChecklist = onNavigateToChecklist
                    )
                    1 -> NewPlanFormTab(
                        formState     = formState,
                        templates     = templates,
                        users         = users,
                        onFormChange  = onFormChange,
                        onAddDiver    = onAddDiver,
                        onRemoveDiver = onRemoveDiver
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
                    "Usa la pestaña 'Nueva Inmersión' para crear el primero.",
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
            formState             = PlanFormState(selectedDate = "20/10/2026", selectedTime = "08:30"),
            onTabChange           = {},
            onFormChange          = {},
            onSavePlan            = {},
            onNavigateToChecklist = { _, _ -> }
        )
    }
}
