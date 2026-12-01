package com.example.aquacheck.view.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.example.aquacheck.model.local.entities.User
import com.example.aquacheck.model.local.entities.UserRole
import com.example.aquacheck.model.local.entities.isDiver
import com.example.aquacheck.model.repository.AquaCheckRepository
import com.example.aquacheck.ui.theme.AquaCheckTheme
import com.example.aquacheck.ui.theme.aquaTextFieldColors
import com.example.aquacheck.viewmodel.HistoryAuditDetail
import com.example.aquacheck.viewmodel.HistoryEntry
import com.example.aquacheck.viewmodel.HistoryViewModel

/**
 * Pantalla del Historial de Inmersiones y Auditoría de Seguridad (Componente Stateful).
 *
 * Muestra el registro histórico de inmersiones y permite inspeccionar los checklists firmados,
 * filtrando reactivamente por rol del usuario, texto de búsqueda y estado operativo.
 *
 * @param repository Repositorio central de datos.
 * @param loggedInUser Usuario autenticado actualmente.
 * @param paddingValues Márgenes proporcionados por el Scaffold global.
 */
@Composable
fun HistoryScreen(
    repository   : AquaCheckRepository,
    loggedInUser : User,
    paddingValues: PaddingValues = PaddingValues(),
    modifier     : Modifier = Modifier
) {
    val viewModel: HistoryViewModel = viewModel(
        factory = HistoryViewModel.Factory(repository, loggedInUser)
    )

    val historyEntries       by viewModel.entries.collectAsState()
    val searchQuery          by viewModel.searchQuery.collectAsState()
    val selectedStatusFilter by viewModel.selectedStatusFilter.collectAsState()
    val selectedCenterFilter by viewModel.selectedCenterFilter.collectAsState()
    val selectedAuditDetail  by viewModel.selectedDetail.collectAsState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(paddingValues)
    ) {
        HistoryContent(
            entries              = historyEntries,
            searchQuery          = searchQuery,
            selectedStatusFilter = selectedStatusFilter,
            selectedCenterFilter = selectedCenterFilter,
            availableCenters     = viewModel.availableCenters,
            userRole             = loggedInUser.role,
            onQueryChange        = { viewModel.onSearchQueryChange(it) },
            onStatusFilterChange = { viewModel.onStatusFilterChange(it) },
            onCenterFilterChange = { viewModel.onCenterFilterChange(it) },
            onEntryClick         = { entry -> viewModel.selectEntryForDetail(entry) }
        )

        // Modal de Auditoría Oficial DIRECTEMAR
        selectedAuditDetail?.let { detail ->
            HistoryDetailDialog(
                detail    = detail,
                onDismiss = { viewModel.clearSelectedDetail() }
            )
        }
    }
}

/**
 * Componente visual puro (Stateless) de la pantalla de Historial.
 */
@Composable
fun HistoryContent(
    entries             : List<HistoryEntry>,
    searchQuery         : String,
    selectedStatusFilter: ImmersionStatus?,
    selectedCenterFilter: String? = null,
    availableCenters    : List<String> = emptyList(),
    userRole            : UserRole,
    onQueryChange       : (String) -> Unit,
    onStatusFilterChange: (ImmersionStatus?) -> Unit,
    onCenterFilterChange: (String?) -> Unit = {},
    onEntryClick        : (entry: HistoryEntry) -> Unit,
    modifier            : Modifier = Modifier
) {
    val statusFilterOptions = listOf(
        "Todas"        to null,
        "Finalizadas"  to ImmersionStatus.FINALIZADA,
        "En Curso"     to ImmersionStatus.EN_CURSO,
        "Planificadas" to ImmersionStatus.PLANIFICADA
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // ── Título del historial y descripción según rol ───────────────────────
        Text(
            text       = "Historial de Inmersiones",
            style      = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color      = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text  = when {
                userRole.isDiver() -> "Registro de inmersiones en las que participas como buzo"
                else -> "Vista completa del centro acuícola"
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(14.dp))

        // ── Barra de búsqueda con lupa y botón para limpiar texto ─────────────
        OutlinedTextField(
            value         = searchQuery,
            onValueChange = onQueryChange,
            label         = { Text("Buscar por jaula, sector, faena o supervisor…") },
            modifier      = Modifier.fillMaxWidth(),
            singleLine    = true,
            shape         = RoundedCornerShape(14.dp),
            leadingIcon   = {
                Icon(
                    imageVector        = Icons.Default.Search,
                    contentDescription = "Buscar",
                    tint               = MaterialTheme.colorScheme.primary
                )
            },
            trailingIcon  = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(
                            imageVector        = Icons.Default.Close,
                            contentDescription = "Limpiar texto",
                            tint               = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            colors        = aquaTextFieldColors(
                focusedContainerColor   = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            )
        )

        Spacer(Modifier.height(10.dp))

        // ── Filtro combinado por Estado (FilterChips con primaryContainer) ────
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(statusFilterOptions) { (label, status) ->
                val isSelected = selectedStatusFilter == status
                FilterChip(
                    selected = isSelected,
                    onClick  = { onStatusFilterChange(status) },
                    label    = { Text(label, style = MaterialTheme.typography.labelMedium) },
                    colors   = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor     = MaterialTheme.colorScheme.onPrimaryContainer,
                        containerColor         = MaterialTheme.colorScheme.surfaceVariant,
                        labelColor             = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    border   = FilterChipDefaults.filterChipBorder(
                        enabled             = true,
                        selected            = isSelected,
                        borderColor         = MaterialTheme.colorScheme.outline,
                        selectedBorderColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
        }

        // ── Filtro combinado por Centro Acuícola (EFT) ───────────────────────
        if (availableCenters.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCenterFilter == null,
                        onClick  = { onCenterFilterChange(null) },
                        label    = { Text("Todos los centros", style = MaterialTheme.typography.labelSmall) }
                    )
                }
                items(availableCenters) { center ->
                    FilterChip(
                        selected = selectedCenterFilter == center,
                        onClick  = { onCenterFilterChange(center) },
                        label    = { Text(center, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // ── Contador de resultados y botón para restablecer filtros ──────────
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Text(
                text  = "Mostrando ${entries.size} ${if (entries.size == 1) "inmersión" else "inmersiones"}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (searchQuery.isNotBlank() || selectedStatusFilter != null) {
                TextButton(
                    onClick        = {
                        onQueryChange("")
                        onStatusFilterChange(null)
                    },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text       = "Restablecer filtros",
                        style      = MaterialTheme.typography.labelSmall,
                        color      = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // ── Lista de entradas o estado vacío ──────────────────────────────────
        if (entries.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector        = Icons.AutoMirrored.Filled.List,
                        contentDescription = null,
                        tint               = MaterialTheme.colorScheme.outline,
                        modifier           = Modifier.size(48.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text  = "Sin coincidencias en el historial",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text  = if (searchQuery.isNotBlank() || selectedStatusFilter != null) {
                            "Prueba ajustando el texto de búsqueda o el filtro de estado."
                        } else {
                            "No hay registros de inmersiones en este momento."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier            = Modifier.fillMaxSize()
            ) {
                items(entries, key = { it.plan.id }) { entry ->
                    HistoryCard(
                        entry   = entry,
                        onClick = { onEntryClick(entry) }
                    )
                }
            }
        }
    }
}

// ─── Previews ─────────────────────────────────────────────────────────────────

@Preview(showBackground = true)
@Composable
fun HistoryContentPreview() {
    val samplePlan = ImmersionPlan(
        id                   = 1,
        date                 = "26/10/2026",
        location             = "Jaula 104 — Centro Huito",
        assignedEquipment    = "DESCO X",
        workType             = "Inspección de Mallas Peceras",
        immersionLevel       = ImmersionLevel.INTERMEDIO,
        navyApproved         = true,
        durationMinutes      = 45,
        tableRecommendations = "US Navy",
        templateId           = 1,
        status               = ImmersionStatus.FINALIZADA,
        supervisorId         = 2,
        diverIds             = "1,2",
        standbyDiverId       = 1
    )

    AquaCheckTheme {
        HistoryContent(
            entries              = listOf(HistoryEntry(samplePlan, null)),
            searchQuery          = "",
            selectedStatusFilter = null,
            userRole             = UserRole.SUPERVISOR,
            onQueryChange        = {},
            onStatusFilterChange = {},
            onEntryClick         = {}
        )
    }
}
