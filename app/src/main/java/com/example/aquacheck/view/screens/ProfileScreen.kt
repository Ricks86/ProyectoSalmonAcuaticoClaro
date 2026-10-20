package com.example.aquacheck.view.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aquacheck.model.local.entities.ProfileCategory
import com.example.aquacheck.model.local.entities.User
import com.example.aquacheck.model.local.entities.UserRole
import com.example.aquacheck.model.local.entities.displayName
import com.example.aquacheck.ui.theme.AquaCheckTheme
import com.example.aquacheck.ui.theme.AquaDanger
import com.example.aquacheck.ui.theme.AquaNavy
import com.example.aquacheck.ui.theme.AquaOnDark
import com.example.aquacheck.ui.theme.AquaOrange
import com.example.aquacheck.ui.theme.AquaSuccess
import com.example.aquacheck.ui.theme.AquaSurface
import com.example.aquacheck.ui.theme.AquaSurfaceVariant
import com.example.aquacheck.ui.theme.AquaWarning
import com.example.aquacheck.viewmodel.ProfileViewModel

// ─── Pantalla Perfil Principal (Stateful) ─────────────────────────────────────

/**
 * Pantalla de Perfil de Usuario con adaptación dinámica según rol (Sprint 6).
 *
 * Se monta directamente en el NavHost general y recibe los [paddingValues] provistos
 * por el Scaffold principal de la aplicación, garantizando que el contenido respete
 * tanto la barra superior (TopAppBar) como la barra inferior (NavigationBar) y el menú lateral.
 *
 * Agrupa la visualización en dos variantes:
 * - [OperativeProfileContent]: Para Buzo Profesional, Buzo de Emergencia y Supervisor de Buceo
 *   (acreditaciones DIRECTEMAR, bitácora de inmersiones, examen hiperbárico y estado físico).
 * - [AdminProfileContent]: Para Jefe de Centro y Prevencionista de Riesgos
 *   (datos de contacto, indicadores de auditoría en plataforma y acciones de administración).
 *
 * @param loggedInUser Usuario con sesión activa.
 * @param onLogout Callback que realiza el cierre de sesión y redirección.
 * @param paddingValues Insets entregados por el Scaffold contenedor en [AppNavigation].
 */
@Composable
fun ProfileScreen(
    loggedInUser : User,
    onLogout     : () -> Unit,
    paddingValues: PaddingValues = PaddingValues()
) {
    val viewModel: ProfileViewModel = viewModel(
        factory = ProfileViewModel.Factory(loggedInUser, onLogout)
    )

    val saveSuccess            by viewModel.saveSuccess.collectAsState()
    val selectedDiverLevel     by viewModel.selectedDiverLevel.collectAsState()
    val selectedPhysicalStatus by viewModel.selectedPhysicalStatus.collectAsState()
    val snackbarHostState      = remember { SnackbarHostState() }

    // Notificación flotante de confirmación tras registrar cambios
    LaunchedEffect(saveSuccess) {
        if (saveSuccess) {
            snackbarHostState.showSnackbar("Datos y declaraciones guardados correctamente")
            viewModel.onSaveHandled()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
    ) {
        when (viewModel.profileCategory) {
            ProfileCategory.OPERATIVE -> {
                OperativeProfileContent(
                    user                   = viewModel.loggedInUser,
                    simulatedEmail         = viewModel.simulatedEmail,
                    simulatedCenter        = viewModel.simulatedCenter,
                    maritimeRegistration   = viewModel.maritimeRegistration,
                    hyperbaricExamValidity = viewModel.hyperbaricExamValidity,
                    totalLoggedDives       = viewModel.totalLoggedDives,
                    diverLevels            = viewModel.diverLevels,
                    selectedDiverLevel     = selectedDiverLevel,
                    onSelectDiverLevel     = viewModel::selectDiverLevel,
                    contractStatus         = viewModel.contractStatus,
                    physicalStatusOptions  = viewModel.physicalStatusOptions,
                    selectedPhysicalStatus = selectedPhysicalStatus,
                    onSelectPhysicalStatus = viewModel::selectPhysicalStatus,
                    onSave                 = viewModel::saveProfile,
                    onLogout               = viewModel::logout
                )
            }
            ProfileCategory.ADMINISTRATIVE -> {
                AdminProfileContent(
                    user                     = viewModel.loggedInUser,
                    simulatedEmail           = viewModel.simulatedEmail,
                    simulatedCenter          = viewModel.simulatedCenter,
                    completedChecklistsCount = viewModel.completedChecklistsCount,
                    activePlansCount         = viewModel.activePlansCount,
                    approvalRate             = viewModel.approvalRate,
                    onSave                   = viewModel::saveProfile,
                    onLogout                 = viewModel::logout
                )
            }
        }

        // Host para mensajes de estado emergentes
        SnackbarHost(
            hostState = snackbarHostState,
            modifier  = Modifier.align(Alignment.BottomCenter)
        )
    }
}

// ─── Perfil Operativo: Buzos y Supervisores ───────────────────────────────────

/**
 * Vista de perfil para roles técnicos y de faena subacuática (Buzos y Supervisores).
 *
 * Muestra credenciales marítimas exigidas en faenas acuícolas bajo regulación DIRECTEMAR,
 * nivel técnico de inmersión, bitácora y auto-declaración de aptitud física previa.
 */
@Composable
fun OperativeProfileContent(
    user                  : User,
    simulatedEmail        : String,
    simulatedCenter       : String,
    maritimeRegistration  : String,
    hyperbaricExamValidity: String,
    totalLoggedDives      : Int,
    diverLevels           : List<String>,
    selectedDiverLevel    : String,
    onSelectDiverLevel    : (String) -> Unit,
    contractStatus        : String,
    physicalStatusOptions : List<String>,
    selectedPhysicalStatus: String,
    onSelectPhysicalStatus: (String) -> Unit,
    onSave                : () -> Unit,
    onLogout              : () -> Unit
) {
    LazyColumn(
        modifier       = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ── 1. Encabezado Operativo ───────────────────────────────────────────
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape    = RoundedCornerShape(14.dp),
                colors   = CardDefaults.cardColors(containerColor = AquaSurface),
                border   = BorderStroke(1.dp, AquaNavy)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier          = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Avatar circular con placeholder
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(AquaNavy)
                                .border(BorderStroke(2.dp, AquaOrange), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector        = Icons.Default.Person,
                                contentDescription = null,
                                tint               = AquaOrange,
                                modifier           = Modifier.size(34.dp)
                            )
                        }

                        Spacer(Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            // Badge superior de rol
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = AquaNavy,
                                border = BorderStroke(1.dp, AquaOrange)
                            ) {
                                Text(
                                    text     = user.role.displayName().uppercase(),
                                    color    = AquaOrange,
                                    style    = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }

                            Spacer(Modifier.height(4.dp))

                            Text(
                                text       = user.name,
                                style      = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color      = AquaOnDark
                            )

                            Text(
                                text  = simulatedEmail,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Text(
                                text  = simulatedCenter,
                                style = MaterialTheme.typography.bodySmall,
                                color = AquaOrange
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Botón Outlined rojo para cerrar sesión
                    OutlinedButton(
                        onClick  = onLogout,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp),
                        shape    = RoundedCornerShape(8.dp),
                        border   = BorderStroke(1.dp, AquaDanger),
                        colors   = ButtonDefaults.outlinedButtonColors(contentColor = AquaDanger)
                    ) {
                        Icon(
                            imageVector        = Icons.Default.Settings,
                            contentDescription = null,
                            modifier           = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text       = "Cerrar Sesión Operativa",
                            style      = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // ── 2. Métricas Rápidas (3 tarjetas en fila) ─────────────────────────
        item {
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OperativeMetricCard(
                    title    = "Matrícula Armada",
                    value    = maritimeRegistration,
                    subtitle = "DIRECTEMAR",
                    valueColor = AquaOrange,
                    modifier = Modifier.weight(1.1f)
                )
                OperativeMetricCard(
                    title    = "Examen Hiperbárico",
                    value    = "Vigente\n2027-01-20",
                    subtitle = "Apto Inmersión",
                    valueColor = AquaSuccess,
                    modifier = Modifier.weight(1f)
                )
                OperativeMetricCard(
                    title    = "Total Inmersiones",
                    value    = "$totalLoggedDives",
                    subtitle = "Registradas",
                    valueColor = AquaOnDark,
                    modifier = Modifier.weight(0.9f)
                )
            }
        }

        // ── 3. Sección Técnica: Nivel de Buzo Acreditado ──────────────────────
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape    = RoundedCornerShape(12.dp),
                colors   = CardDefaults.cardColors(containerColor = AquaSurface),
                border   = BorderStroke(1.dp, AquaNavy)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text       = "Nivel de Buzo Acreditado",
                        style      = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color      = AquaOrange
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
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onSelectDiverLevel(level) },
                                shape    = RoundedCornerShape(8.dp),
                                color    = if (isSelected) AquaOrange else AquaNavy,
                                border   = BorderStroke(1.dp, if (isSelected) AquaOrange else AquaSurfaceVariant)
                            ) {
                                Text(
                                    text       = level,
                                    style      = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                    color      = if (isSelected) Color.Black else AquaOnDark,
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
                colors   = CardDefaults.cardColors(containerColor = AquaSurface),
                border   = BorderStroke(1.dp, AquaNavy)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text       = "Estado de Contrato Laboral",
                        style      = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color      = AquaOnDark
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(AquaSuccess)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text       = contractStatus,
                            style      = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color      = AquaSuccess
                        )
                    }
                    Text(
                        text  = "Mutualidad de Seguridad al día • Cobertura hiperbárica activa",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp)
                    )

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text       = "Anotaciones del Día / Auto-Declaración de Estado Físico",
                        style      = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color      = AquaOrange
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
                            val (accentColor, labelText) = when (status) {
                                "Óptimo"  -> Pair(AquaSuccess, "Óptimo")
                                "Regular" -> Pair(AquaWarning, "Regular")
                                else      -> Pair(AquaDanger,  "Enfermo")
                            }

                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onSelectPhysicalStatus(status) },
                                shape    = RoundedCornerShape(8.dp),
                                color    = if (isSelected) accentColor else AquaNavy,
                                border   = BorderStroke(1.dp, accentColor)
                            ) {
                                Text(
                                    text       = labelText,
                                    style      = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color      = if (isSelected) Color.Black else AquaOnDark,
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
                        colors   = ButtonDefaults.buttonColors(containerColor = AquaOrange)
                    ) {
                        Icon(
                            imageVector        = Icons.Default.Check,
                            contentDescription = null,
                            tint               = Color.Black,
                            modifier           = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text       = "Guardar Declaración Diaria",
                            style      = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color      = Color.Black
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
 *
 * Presenta formulario corporativo en modo solo lectura, estadísticas de control
 * en la plataforma AquaCheck y botón destacado de cierre de sesión.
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
        modifier       = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // ── 1. Encabezado Centrado Corporativo ────────────────────────────────
        item {
            Column(
                modifier            = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(AquaNavy)
                        .border(BorderStroke(2.dp, AquaOrange), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector        = Icons.Default.Person,
                        contentDescription = null,
                        tint               = AquaOrange,
                        modifier           = Modifier.size(44.dp)
                    )
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    text       = user.name,
                    style      = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color      = AquaOnDark
                )

                Spacer(Modifier.height(6.dp))

                // Chip naranja centrado con el rol
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = AquaOrange
                ) {
                    Text(
                        text       = user.role.displayName(),
                        color      = Color.Black,
                        fontWeight = FontWeight.ExtraBold,
                        style      = MaterialTheme.typography.labelMedium,
                        modifier   = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }
            }
        }

        // ── 2. Sección Datos de Contacto (Solo Lectura) ───────────────────────
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape    = RoundedCornerShape(12.dp),
                colors   = CardDefaults.cardColors(containerColor = AquaSurface),
                border   = BorderStroke(1.dp, AquaNavy)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector        = Icons.Default.Person,
                            contentDescription = null,
                            tint               = AquaOrange,
                            modifier           = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text       = "Datos de Contacto y Operación",
                            style      = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color      = AquaOrange
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    AdminContactField(label = "Nombre Completo", value = user.name)
                    Spacer(Modifier.height(10.dp))
                    AdminContactField(label = "Correo Electrónico Corporativo", value = simulatedEmail)
                    Spacer(Modifier.height(10.dp))
                    AdminContactField(label = "Centro de Cultivo Asignado", value = simulatedCenter)
                }
            }
        }

        // ── 3. Sección Actividad en la App ────────────────────────────────────
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape    = RoundedCornerShape(12.dp),
                colors   = CardDefaults.cardColors(containerColor = AquaSurface),
                border   = BorderStroke(1.dp, AquaNavy)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text       = "Actividad en Plataforma AquaCheck",
                        style      = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color      = AquaOnDark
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
                            color    = AquaOrange,
                            modifier = Modifier.weight(1f)
                        )
                        AdminStatItem(
                            value    = "$activePlansCount",
                            label    = "Planes\nactivos",
                            color    = AquaOnDark,
                            modifier = Modifier.weight(1f)
                        )
                        AdminStatItem(
                            value    = approvalRate,
                            label    = "Tasa de\naprobación",
                            color    = AquaSuccess,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // ── 4. Acciones y Guardado ───────────────────────────────────────────
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Botón Guardar cambios
                Button(
                    onClick  = onSave,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape    = RoundedCornerShape(10.dp),
                    colors   = ButtonDefaults.buttonColors(containerColor = AquaOrange)
                ) {
                    Icon(
                        imageVector        = Icons.Default.Check,
                        contentDescription = null,
                        tint               = Color.Black,
                        modifier           = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text       = "Guardar Cambios de Perfil",
                        style      = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color      = Color.Black
                    )
                }

                // Botón grande de Cerrar Sesión en fondo rojo
                Button(
                    onClick  = onLogout,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape    = RoundedCornerShape(10.dp),
                    colors   = ButtonDefaults.buttonColors(containerColor = AquaDanger)
                ) {
                    Icon(
                        imageVector        = Icons.Default.Edit,
                        contentDescription = null,
                        tint               = Color.White,
                        modifier           = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text       = "Cerrar Sesión Corporativa",
                        style      = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color      = Color.White
                    )
                }
            }
        }
    }
}

// ─── Micro-Componentes Auxiliares ────────────────────────────────────────────

/**
 * Micro-tarjeta de métrica rápida para la vista operativa de buceo.
 */
@Composable
fun OperativeMetricCard(
    title     : String,
    value     : String,
    subtitle  : String,
    valueColor: Color,
    modifier  : Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape    = RoundedCornerShape(10.dp),
        colors   = CardDefaults.cardColors(containerColor = AquaSurface),
        border   = BorderStroke(1.dp, AquaNavy)
    ) {
        Column(
            modifier            = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text      = title,
                style     = MaterialTheme.typography.labelSmall,
                color     = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text       = value,
                style      = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color      = valueColor,
                textAlign  = TextAlign.Center
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text      = subtitle,
                style     = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color     = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Campo de texto estilizado en modo solo lectura para la vista administrativa.
 */
@Composable
fun AdminContactField(label: String, value: String) {
    OutlinedTextField(
        value         = value,
        onValueChange = {},
        label         = { Text(label) },
        readOnly      = true,
        enabled       = false,
        modifier      = Modifier.fillMaxWidth(),
        colors        = OutlinedTextFieldDefaults.colors(
            disabledTextColor   = AquaOnDark,
            disabledBorderColor  = AquaNavy,
            disabledLabelColor   = AquaOrange,
            disabledContainerColor = AquaSurface
        )
    )
}

/**
 * Indicador cuantitativo de actividad para el perfil administrativo.
 */
@Composable
fun AdminStatItem(
    value   : String,
    label   : String,
    color   : Color,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier            = modifier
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
            style     = MaterialTheme.typography.bodySmall,
            color     = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

// ─── Previews ─────────────────────────────────────────────────────────────────

@Preview(showBackground = true)
@Composable
fun OperativeProfilePreview() {
    AquaCheckTheme {
        ProfileScreen(
            loggedInUser = User(1, "Carlos Mendoza", UserRole.BUZO),
            onLogout     = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AdminProfilePreview() {
    AquaCheckTheme {
        ProfileScreen(
            loggedInUser = User(4, "Roberto Silva", UserRole.JEFE_DE_CENTRO),
            onLogout     = {}
        )
    }
}

