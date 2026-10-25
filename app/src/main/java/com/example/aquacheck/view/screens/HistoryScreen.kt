package com.example.aquacheck.view.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.aquacheck.model.local.entities.ChecklistRecord
import com.example.aquacheck.model.local.entities.ChecklistType
import com.example.aquacheck.model.local.entities.ImmersionLevel
import com.example.aquacheck.model.local.entities.ImmersionPlan
import com.example.aquacheck.model.local.entities.ImmersionStatus
import com.example.aquacheck.model.local.entities.User
import com.example.aquacheck.model.local.entities.UserRole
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
import com.example.aquacheck.viewmodel.HistoryEntry
import com.example.aquacheck.viewmodel.HistoryViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ─── Filtros rápidos ──────────────────────────────────────────────────────────

/**
 * Opciones de filtrado rápido del historial por tipo de faena.
 * El valor `null` en [label] "Todos" significa que no se aplica filtro de tipo.
 */
private val workTypeFilters = listOf(
    "Todos", "Cosecha", "Mantención de redes"
)

// ─── Pantalla Historial (Stateful) ────────────────────────────────────────────

/**
 * Pantalla del Historial de inmersiones pasadas.
 *
 * Crea el [HistoryViewModel] con el usuario logueado para que aplique el filtrado
 * de rol correcto, y delega el dibujo al componente Stateless [HistoryContent].
 *
 * @param repository Repositorio de datos para el ViewModel.
 * @param loggedInUser Usuario activo. Determina qué registros son visibles.
 */
@Composable
fun HistoryScreen(
    repository   : AquaCheckRepository,
    loggedInUser : User,
    paddingValues: PaddingValues = PaddingValues()
) {
    val viewModel: HistoryViewModel = viewModel(
        factory = HistoryViewModel.Factory(repository, loggedInUser)
    )
    val entries     by viewModel.entries.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    HistoryContent(
        entries       = entries,
        searchQuery   = searchQuery,
        loggedInUser  = loggedInUser,
        paddingValues = paddingValues,
        onQueryChange = viewModel::onSearchQueryChange
    )
}

// ─── Contenido Visual (Stateless) ────────────────────────────────────────────

/**
 * Componente visual puro del Historial. Stateless.
 *
 * Estructura:
 * 1. Barra de búsqueda de texto.
 * 2. Chips de filtrado rápido por tipo de faena.
 * 3. Lista desplazable de [HistoryCard].
 *
 * @param entries Lista de entradas ya combinadas y filtradas por el ViewModel.
 * @param searchQuery Texto actual de búsqueda.
 * @param loggedInUser Usado para personalizar el encabezado del historial.
 * @param paddingValues Insets entregados por el Scaffold contenedor en [AppNavigation].
 * @param onQueryChange Callback al modificar el texto de búsqueda.
 */
@Composable
fun HistoryContent(
    entries      : List<HistoryEntry>,
    searchQuery  : String,
    loggedInUser : User,
    paddingValues: PaddingValues = PaddingValues(),
    onQueryChange: (String) -> Unit
) {
    var selectedFilter by remember { mutableStateOf(workTypeFilters[0]) }

    // Filtrado local por tipo de faena (complementa al filtro por texto del ViewModel)
    val filteredEntries = if (selectedFilter == "Todos") {
        entries
    } else {
        entries.filter { it.plan.workType.contains(selectedFilter, ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(16.dp))

        // Encabezado
        Text(
            text       = "Historial de faenas",
            style      = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text  = when (loggedInUser.role) {
                UserRole.BUZO, UserRole.BUZO_DE_EMERGENCIA -> "Mostrando tus faenas realizadas"
                else -> "Vista completa del centro"
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(14.dp))

        // Barra de búsqueda de texto
        OutlinedTextField(
            value         = searchQuery,
            onValueChange = onQueryChange,
            label         = { Text("Buscar por ubicación o faena…") },
            modifier      = Modifier.fillMaxWidth(),
            singleLine    = true,
            leadingIcon   = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null, tint = AquaOrange) },
            colors        = OutlinedTextFieldDefaults.colors(
                focusedBorderColor   = AquaOrange,
                unfocusedBorderColor = AquaSurfaceVariant,
                focusedLabelColor    = AquaOrange,
                cursorColor          = AquaOrange
            )
        )

        Spacer(Modifier.height(10.dp))

        // Chips de filtrado rápido por tipo de faena
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(workTypeFilters) { filter ->
                FilterChip(
                    selected = selectedFilter == filter,
                    onClick  = { selectedFilter = filter },
                    label    = { Text(filter, style = MaterialTheme.typography.labelMedium) },
                    colors   = FilterChipDefaults.filterChipColors(
                        selectedContainerColor  = AquaOrange.copy(alpha = 0.2f),
                        selectedLabelColor      = AquaOrange
                    ),
                    border   = FilterChipDefaults.filterChipBorder(
                        enabled             = true,
                        selected            = selectedFilter == filter,
                        borderColor         = AquaSurfaceVariant,
                        selectedBorderColor = AquaOrange
                    )
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Lista de entradas o estado vacío
        if (filteredEntries.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.AutoMirrored.Filled.List, contentDescription = null,
                        tint = AquaSurfaceVariant, modifier = Modifier.size(48.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("Sin registros en el historial",
                        style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text  = "Las faenas aparecerán aquí una vez completadas.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding      = PaddingValues(bottom = 24.dp)
            ) {
                items(filteredEntries) { entry ->
                    HistoryCard(entry = entry)
                }
            }
        }
    }
}

// ─── Tarjeta de historial ─────────────────────────────────────────────────────

/**
 * Tarjeta que representa una [HistoryEntry] (plan finalizado + su registro de chequeo).
 *
 * **Indicador visual de estado**:
 * - Si el registro tiene `ChecklistType.POST` → el ciclo Pre+Post está completo
 *   → ícono verde de éxito total.
 * - Si solo tiene `ChecklistType.PRE` → solo se hizo el pre-chequeo
 *   → ícono naranja de completitud parcial / advertencia.
 *
 * @param entry La entrada combinada del historial con plan y registro.
 */
@Composable
fun HistoryCard(entry: HistoryEntry) {
    val isFullCycle = entry.record.type == ChecklistType.POST
    val statusColor = if (isFullCycle) AquaSuccess else AquaWarning
    val statusIcon  = if (isFullCycle) Icons.Default.Check else Icons.AutoMirrored.Filled.List
    val statusLabel = if (isFullCycle) "Ciclo completo" else "Solo Pre-chequeo"

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        border   = BorderStroke(1.dp, statusColor.copy(alpha = 0.5f)),
        colors   = CardDefaults.outlinedCardColors(containerColor = AquaSurface)
    ) {
        Row(
            modifier              = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                // Ubicación y faena
                Text(
                    text       = entry.plan.location,
                    style      = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text  = "${entry.plan.workType}  ·  ${entry.plan.immersionLevel.displayName()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(6.dp))

                // Fecha del registro de chequeo
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.DateRange, contentDescription = null,
                        tint = AquaOrange, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text  = "Fecha: ${entry.plan.date}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Timestamp del chequeo formateado
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Person, contentDescription = null,
                        tint = AquaOrange, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text  = "Chequeo: ${formatTimestamp(entry.record.timestamp)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Indicador visual de completitud del ciclo
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector        = statusIcon,
                    contentDescription = statusLabel,
                    tint               = statusColor,
                    modifier           = Modifier.size(28.dp)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text  = statusLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColor
                )
            }
        }
    }
}

// ─── Helpers ─────────────────────────────────────────────────────────────────

/**
 * Convierte un timestamp Unix (milisegundos) a una cadena de texto legible.
 * Por ejemplo: "17/09/2026 14:30".
 */
private fun formatTimestamp(timestampMs: Long): String {
    val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    return sdf.format(Date(timestampMs))
}

// ─── Preview ─────────────────────────────────────────────────────────────────

@Preview(showBackground = true)
@Composable
fun HistoryContentPreview() {
    AquaCheckTheme {
        val mockPlan = ImmersionPlan(
            id = 1, date = "2026-09-16", location = "Jaula 5 — Sector C",
            assignedEquipment = "DESCO X", workType = "Cosecha",
            immersionLevel = ImmersionLevel.COMERCIAL, navyApproved = true,
            durationMinutes = 75, tableRecommendations = "US Navy",
            templateId = 1, status = ImmersionStatus.FINALIZADA
        )
        val mockRecord = ChecklistRecord(
            id = 1, immersionPlanId = 1, diverId = 1, supervisorId = 3,
            type = ChecklistType.POST, timestamp = System.currentTimeMillis()
        )
        HistoryContent(
            entries       = listOf(HistoryEntry(mockPlan, mockRecord)),
            searchQuery   = "",
            loggedInUser  = User(3, "María González", UserRole.SUPERVISOR),
            onQueryChange = {}
        )
    }
}
