package com.example.aquacheck.view.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aquacheck.model.local.entities.User
import com.example.aquacheck.model.local.entities.UserRole
import com.example.aquacheck.model.local.entities.isDiver
import com.example.aquacheck.model.repository.AquaCheckRepository
import com.example.aquacheck.ui.theme.AquaCheckTheme
import com.example.aquacheck.ui.theme.aquaColors
import com.example.aquacheck.view.components.AquaMetricCard
import com.example.aquacheck.view.components.ProfileHeaderCard
import com.example.aquacheck.viewmodel.ProfileViewModel

/**
 * Pantalla de Perfil de Usuario de AquaCheck.
 *
 * Presenta dos variantes de interfaz según el rol del usuario (RBAC):
 * - Perfil Operativo (Buzo): Matrícula Armada, vigencia médica hiperbárica,
 *   nivel de buzo acreditado y auto-declaración diaria de estado físico.
 * - Perfil Administrativo (Jefe de Centro, Prevencionista, Supervisor):
 *   Resumen de actividad operativa y auditorías de seguridad.
 *
 * @param repository Repositorio de datos para instanciar [ProfileViewModel].
 * @param loggedInUser Usuario autenticado actualmente.
 * @param paddingValues Márgenes proporcionados por el Scaffold global.
 * @param onLogout Callback para cerrar la sesión y regresar a la pantalla de Login.
 */
@Composable
fun ProfileScreen(
    loggedInUser : User,
    onLogout     : () -> Unit,
    paddingValues: PaddingValues = PaddingValues()
) {
    val profileViewModel: ProfileViewModel = viewModel(
        factory = ProfileViewModel.Factory(loggedInUser, onLogout)
    )

    val saveSuccess            by profileViewModel.saveSuccess.collectAsState()
    val selectedDiverLevel     by profileViewModel.selectedDiverLevel.collectAsState()
    val selectedPhysicalStatus by profileViewModel.selectedPhysicalStatus.collectAsState()
    val snackbarHostState      = remember { SnackbarHostState() }

    LaunchedEffect(saveSuccess) {
        if (saveSuccess) {
            snackbarHostState.showSnackbar("Datos y declaraciones guardados correctamente")
            profileViewModel.onSaveHandled()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
    ) {
        if (loggedInUser.role.isDiver()) {
            DiverProfileContent(
                user                   = loggedInUser,
                simulatedEmail         = profileViewModel.simulatedEmail,
                simulatedCenter        = profileViewModel.simulatedCenter,
                maritimeRegistration   = profileViewModel.maritimeRegistration,
                contractStatus         = profileViewModel.contractStatus,
                totalLoggedDives       = profileViewModel.totalLoggedDives,
                diverLevels            = profileViewModel.diverLevels,
                selectedDiverLevel     = selectedDiverLevel,
                physicalStatusOptions  = profileViewModel.physicalStatusOptions,
                selectedPhysicalStatus = selectedPhysicalStatus,
                onSelectDiverLevel     = { profileViewModel.selectDiverLevel(it) },
                onSelectPhysicalStatus = { profileViewModel.selectPhysicalStatus(it) },
                onSave                 = { profileViewModel.saveProfile() },
                onLogout               = onLogout
            )
        } else {
            AdminProfileContent(
                user                     = loggedInUser,
                simulatedEmail           = profileViewModel.simulatedEmail,
                simulatedCenter          = profileViewModel.simulatedCenter,
                completedChecklistsCount = profileViewModel.completedChecklistsCount,
                activePlansCount         = profileViewModel.activePlansCount,
                approvalRate             = profileViewModel.approvalRate,
                onSave                   = { profileViewModel.saveProfile() },
                onLogout                 = onLogout
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier  = Modifier.align(Alignment.BottomCenter)
        )
    }
}

// ─── Perfil Operativo: Buzos Comerciales / Acuícolas ──────────────────────────

/**
 * Vista de perfil para el rol operativo de Buzo.
 */
@Composable
fun DiverProfileContent(
    user                  : User,
    simulatedEmail        : String,
    simulatedCenter       : String,
    maritimeRegistration  : String,
    contractStatus        : String,
    totalLoggedDives      : Int,
    diverLevels           : List<String>,
    selectedDiverLevel    : String,
    physicalStatusOptions : List<String>,
    selectedPhysicalStatus: String,
    onSelectDiverLevel    : (String) -> Unit,
    onSelectPhysicalStatus: (String) -> Unit,
    onSave                : () -> Unit,
    onLogout              : () -> Unit
) {
    LazyColumn(
        modifier            = Modifier.fillMaxSize(),
        contentPadding      = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ── 1. Encabezado de Identidad y Cierre de Sesión ────────────────────
        item {
            ProfileHeaderCard(
                user            = user,
                simulatedEmail  = simulatedEmail,
                simulatedCenter = simulatedCenter,
                onLogout        = onLogout
            )
        }

        // ── 2. Métricas Rápidas (3 tarjetas en fila) ─────────────────────────
        item {
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AquaMetricCard(
                    title      = "Matrícula Armada",
                    value      = maritimeRegistration,
                    subtitle   = "DIRECTEMAR",
                    valueColor = MaterialTheme.colorScheme.primary,
                    modifier   = Modifier.weight(1.1f)
                )
                AquaMetricCard(
                    title      = "Examen Hiperbárico",
                    value      = "Vigente\n2027-01-20",
                    subtitle   = "Apto Inmersión",
                    valueColor = MaterialTheme.aquaColors.success,
                    modifier   = Modifier.weight(1f)
                )
                AquaMetricCard(
                    title      = "Total Inmersiones",
                    value      = "$totalLoggedDives",
                    subtitle   = "Registradas",
                    valueColor = MaterialTheme.colorScheme.onSurface,
                    modifier   = Modifier.weight(0.9f)
                )
            }
        }

        // ── 3. Sección Técnica: Nivel de Buzo Acreditado ──────────────────────
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape    = RoundedCornerShape(12.dp),
                colors   = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border   = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text       = "Nivel de Buzo Acreditado",
                        style      = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color      = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text  = "Categoría técnica certificada ante la Autoridad Marítima (D.S. N° 752)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        diverLevels.forEach { level ->
                            val isSelected = selectedDiverLevel == level
                            val chipBg = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                            val chipBorder = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            val chipTextColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant

                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onSelectDiverLevel(level) },
                                shape    = RoundedCornerShape(8.dp),
                                color    = chipBg,
                                border   = BorderStroke(1.dp, chipBorder)
                            ) {
                                Text(
                                    text       = level,
                                    style      = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                    color      = chipTextColor,
                                    textAlign  = TextAlign.Center,
                                    modifier   = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // ── 4. Sección Legal / Médica y Declaración ──────────────────────────
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape    = RoundedCornerShape(12.dp),
                colors   = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border   = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text       = "Estado de Contrato Laboral",
                        style      = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color      = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.aquaColors.success)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text       = contractStatus,
                            style      = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color      = MaterialTheme.aquaColors.success
                        )
                    }
                    Text(
                        text     = "Mutualidad de Seguridad al día • Cobertura hiperbárica activa",
                        style    = MaterialTheme.typography.bodySmall,
                        color    = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp)
                    )

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text       = "Anotaciones del Día / Auto-Declaración de Estado Físico",
                        style      = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color      = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text  = "Verificación diaria de aptitud física previa al descenso",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        physicalStatusOptions.forEach { status ->
                            val isSelected = selectedPhysicalStatus == status
                            val (bg, fg, border) = when (status) {
                                "Óptimo"  -> if (isSelected) {
                                    Triple(MaterialTheme.aquaColors.successContainer, MaterialTheme.aquaColors.onSuccessContainer, MaterialTheme.aquaColors.success)
                                } else {
                                    Triple(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant, MaterialTheme.colorScheme.outline)
                                }
                                "Regular" -> if (isSelected) {
                                    Triple(MaterialTheme.aquaColors.warningContainer, MaterialTheme.aquaColors.onWarningContainer, MaterialTheme.aquaColors.warning)
                                } else {
                                    Triple(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant, MaterialTheme.colorScheme.outline)
                                }
                                else      -> if (isSelected) {
                                    Triple(MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.onErrorContainer, MaterialTheme.colorScheme.error)
                                } else {
                                    Triple(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant, MaterialTheme.colorScheme.outline)
                                }
                            }

                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onSelectPhysicalStatus(status) },
                                shape    = RoundedCornerShape(8.dp),
                                color    = bg,
                                border   = BorderStroke(1.dp, border)
                            ) {
                                Text(
                                    text       = status,
                                    style      = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color      = fg,
                                    textAlign  = TextAlign.Center,
                                    modifier   = Modifier.padding(vertical = 10.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Button(
                        onClick  = onSave,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        shape    = RoundedCornerShape(8.dp),
                        colors   = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor   = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(
                            imageVector        = Icons.Default.Check,
                            contentDescription = null,
                            tint               = MaterialTheme.colorScheme.onPrimary,
                            modifier           = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text       = "Guardar Declaración Diaria",
                            style      = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color      = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    }
}

// ─── Perfil Administrativo: Jefes de Centro y Prevencionistas ─────────────────

/**
 * Vista de perfil para roles de jefatura y prevención de riesgos.
 */
@Composable
fun AdminProfileContent(
    user                    : User,
    simulatedEmail          : String,
    simulatedCenter         : String,
    completedChecklistsCount: Int,
    activePlansCount        : Int,
    approvalRate            : String,
    onSave                  : () -> Unit,
    onLogout                : () -> Unit
) {
    LazyColumn(
        modifier            = Modifier.fillMaxSize(),
        contentPadding      = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ── 1. Encabezado de Identidad y Cierre de Sesión ────────────────────
        item {
            ProfileHeaderCard(
                user            = user,
                simulatedEmail  = simulatedEmail,
                simulatedCenter = simulatedCenter,
                onLogout        = onLogout
            )
        }

        // ── 2. Sección Actividad en la App ────────────────────────────────────
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape    = RoundedCornerShape(12.dp),
                colors   = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border   = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text       = "Actividad en Plataforma AquaCheck",
                        style      = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color      = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text  = "Resumen de gestión y supervisión en el centro",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(16.dp))

                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        AdminStatItem(
                            value    = "$completedChecklistsCount",
                            label    = "Chequeos\nrealizados",
                            color    = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        AdminStatItem(
                            value    = "$activePlansCount",
                            label    = "Planes\nactivos",
                            color    = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.weight(1f)
                        )
                        AdminStatItem(
                            value    = approvalRate,
                            label    = "Tasa de\naprobación",
                            color    = MaterialTheme.aquaColors.success,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // ── 3. Acciones y Guardado ───────────────────────────────────────────
        item {
            Button(
                onClick  = onSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape    = RoundedCornerShape(10.dp),
                colors   = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor   = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(
                    imageVector        = Icons.Default.Check,
                    contentDescription = null,
                    tint               = MaterialTheme.colorScheme.onPrimary,
                    modifier           = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text       = "Guardar Cambios de Perfil",
                    style      = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color      = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

// ─── Micro-Componentes Auxiliares ────────────────────────────────────────────

/**
 * Indicador cuantitativo de actividad para el perfil administrativo.
 */
@Composable
fun AdminStatItem(
    value   : String,
    label   : String,
    color   : androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier            = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text       = value,
            style      = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color      = color
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text      = label,
            style     = MaterialTheme.typography.labelSmall,
            color     = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

// ─── Previews ─────────────────────────────────────────────────────────────────

@Preview(showBackground = true)
@Composable
fun DiverProfilePreview() {
    AquaCheckTheme {
        DiverProfileContent(
            user                   = User(1, "Pedro Pablo Gómez", UserRole.BUZO),
            simulatedEmail         = "pedro.gomez@aquachile.cl",
            simulatedCenter        = "Centro Huito",
            maritimeRegistration   = "ARM-8942-B",
            contractStatus         = "Contrato Indefinido",
            totalLoggedDives       = 48,
            diverLevels            = listOf("Básico", "Intermedio", "Comercial"),
            selectedDiverLevel     = "Intermedio",
            physicalStatusOptions  = listOf("Óptimo", "Regular", "Enfermo"),
            selectedPhysicalStatus = "Óptimo",
            onSelectDiverLevel     = {},
            onSelectPhysicalStatus = {},
            onSave                 = {},
            onLogout               = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AdminProfilePreview() {
    AquaCheckTheme {
        AdminProfileContent(
            user                     = User(4, "Ignacio Silva", UserRole.JEFE_DE_CENTRO),
            simulatedEmail           = "ignacio.silva@aquachile.cl",
            simulatedCenter          = "Centro Huito",
            completedChecklistsCount = 28,
            activePlansCount         = 3,
            approvalRate             = "98.5%",
            onSave                   = {},
            onLogout                 = {}
        )
    }
}
