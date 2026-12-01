package com.example.aquacheck.view.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aquacheck.model.local.entities.ChecklistType
import com.example.aquacheck.model.local.entities.ImmersionPlan
import com.example.aquacheck.model.local.entities.ImmersionStatus
import com.example.aquacheck.model.local.entities.User
import com.example.aquacheck.model.local.entities.UserRole
import com.example.aquacheck.model.local.entities.displayName
import com.example.aquacheck.model.local.entities.isDiver
import com.example.aquacheck.model.repository.AquaCheckRepository
import com.example.aquacheck.ui.theme.AquaCheckTheme
import com.example.aquacheck.ui.theme.aquaColors
import com.example.aquacheck.view.components.AquaMetricCard
import com.example.aquacheck.view.components.DashboardCardData
import com.example.aquacheck.view.components.DashboardMetricGrid
import com.example.aquacheck.viewmodel.DashboardViewModel

/**
 * Pantalla del Dashboard principal de AquaCheck.
 *
 * Implementa una arquitectura reactiva que adapta su interfaz según el rol del usuario (RBAC):
 * - Para el rol de BUZO: Muestra un panel operativo enfocado en su turno actual,
 *   las inmersiones asignadas y recordatorios de seguridad marítima.
 * - Para roles ADMINISTRATIVOS (Supervisor, Jefe de Centro, Prevencionista):
 *   Muestra un panel de control con métricas de supervisión general, condiciones
 *   ambientales simuladas, estado del buzo de emergencia y acceso rápido al checklist.
 *
 * @param repository Repositorio de datos inyectado desde la navegación.
 * @param loggedInUser Usuario autenticado actualmente.
 * @param paddingValues Márgenes proporcionados por el Scaffold global.
 * @param onNavigateToChecklist Callback para navegar al checklist de un plan.
 * @param onNavigateToPostDive Callback para navegar a la bitácora post-inmersión.
 * @param onNavigateToAlerts Callback para navegar al panel de alertas hiperbáricas.
 * @param isOfflineSimulated Bandera reactiva de simulación de modo sin conexión (Alta Mar).
 * @param pendingSyncCount Cantidad de registros locales pendientes de sincronizar con el servidor.
 * @param onToggleOfflineSimulation Acción para conmutar el estado offline simulado y disparar WorkManager.
 */
@Composable
fun DashboardScreen(
    repository            : AquaCheckRepository,
    loggedInUser          : User,
    paddingValues         : PaddingValues,
    onNavigateToChecklist : (planId: Int, type: ChecklistType) -> Unit,
    onNavigateToPostDive  : (planId: Int) -> Unit = {},
    onNavigateToAlerts    : () -> Unit = {},
    isOfflineSimulated    : Boolean = false,
    pendingSyncCount      : Int = 0,
    onToggleOfflineSimulation: () -> Unit = {},
    isPortClosedSimulated : Boolean = false,
    onTogglePortClosedSimulation: () -> Unit = {},
    modifier              : Modifier = Modifier
) {
    val dashboardViewModel: DashboardViewModel = viewModel(
        factory = DashboardViewModel.Factory(repository, loggedInUser)
    )

    // Estados observados desde el ViewModel
    val activePlans   by dashboardViewModel.activePlans.collectAsState()
    val plannedPlans  by dashboardViewModel.plannedPlans.collectAsState()
    val finishedPlans by dashboardViewModel.finishedPlans.collectAsState()
    val pendingAlertsCount by repository.safetyAlertDao.observePendingCount().collectAsState(initial = 0)
    val envConditions by dashboardViewModel.environmentalConditions.collectAsState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(paddingValues)
    ) {
        if (loggedInUser.role.isDiver()) {
            DiverDashboardContent(
                user                      = loggedInUser,
                activeCount               = activePlans.size,
                plannedCount              = plannedPlans.size,
                finishedCount             = finishedPlans.size,
                isOfflineSimulated        = isOfflineSimulated,
                pendingSyncCount          = pendingSyncCount,
                onToggleOfflineSimulation = onToggleOfflineSimulation,
                isPortClosedSimulated     = isPortClosedSimulated,
                onTogglePortClosedSimulation = onTogglePortClosedSimulation
            )
        } else {
            AdminDashboardContent(
                user                      = loggedInUser,
                activePlans               = activePlans,
                plannedPlans              = plannedPlans,
                finishedPlans             = finishedPlans,
                complianceRate            = dashboardViewModel.complianceRate,
                photoCount                = dashboardViewModel.photoEvidenceCount,
                pendingAlertsCount        = pendingAlertsCount,
                envConditions             = envConditions,
                standbyDiver              = dashboardViewModel.standbyDiverStatus,
                onNavigateToChecklist     = onNavigateToChecklist,
                onNavigateToPostDive      = onNavigateToPostDive,
                onNavigateToAlerts        = onNavigateToAlerts,
                isOfflineSimulated        = isOfflineSimulated,
                pendingSyncCount          = pendingSyncCount,
                onToggleOfflineSimulation = onToggleOfflineSimulation,
                isPortClosedSimulated     = isPortClosedSimulated,
                onTogglePortClosedSimulation = onTogglePortClosedSimulation
            )
        }
    }
}


// ─── Componente: Banner Modo Alta Mar / Sincronización Offline-First ──────────

/**
 * Banner informativo y conmutador interactivo del "Modo Alta Mar" (Sincronización Offline-First).
 *
 * Muestra el estado de la conexión de red (satelital/móvil) en centros acuícolas y el número
 * de entidades locales pendientes de replicar en la base de datos central de AquaChile.
 *
 * @param isOffline `true` si el modo sin conexión está activado (simulado o pérdida de cobertura).
 * @param pendingCount Cantidad de registros pendientes en la cola de subida.
 * @param onToggleOffline Callback para alternar el conmutador de simulación offline.
 */
@Composable
fun HighSeasBanner(
    isOffline: Boolean,
    pendingCount: Int,
    onToggleOffline: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isOffline) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (isOffline) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = if (isOffline) Icons.Default.CloudOff else Icons.Default.CloudDone,
                    contentDescription = "Estado de Sincronización",
                    tint = if (isOffline) MaterialTheme.colorScheme.primary else MaterialTheme.aquaColors.success,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = if (isOffline) "📡 Modo Alta Mar: Conexión perdida" else "🟢 Conectado con Base AquaChile",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isOffline) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isOffline) {
                            "Los cambios se guardarán localmente ($pendingCount pendientes)."
                        } else {
                            if (pendingCount > 0) "🔄 Transmitiendo $pendingCount registro(s) pendiente(s)..."
                            else "Cola de sincronización al día (0 pendientes)."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isOffline) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Switch(
                checked = isOffline,
                onCheckedChange = { onToggleOffline() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.primary,
                    checkedTrackColor = MaterialTheme.colorScheme.primaryContainer,
                    uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )
        }
    }
}

// ─── Vista para el Rol de Buzo (Panel Operativo) ──────────────────────────────

/**
 * Vista de Dashboard optimizada para el buzo operativo.
 *
 * Presenta información concisa sobre su turno:
 * - Banner reactivo de Modo Alta Mar / Sincronización.
 * - Saludo con nombre del buzo.
 * - Grid 2x2 de métricas con el recuento de faenas (En Curso, Programadas, Completadas y Total).
 * - Recordatorio de seguridad marítima (Cero Omisiones).
 */
@Composable
fun DiverDashboardContent(
    user                      : User,
    activeCount               : Int,
    plannedCount              : Int,
    finishedCount             : Int,
    isOfflineSimulated        : Boolean = false,
    pendingSyncCount          : Int = 0,
    onToggleOfflineSimulation : () -> Unit = {},
    isPortClosedSimulated     : Boolean = false,
    onTogglePortClosedSimulation: () -> Unit = {},
    modifier                  : Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 20.dp)
    ) {
        // Banner de Sincronización / Modo Alta Mar
        HighSeasBanner(
            isOffline = isOfflineSimulated,
            pendingCount = pendingSyncCount,
            onToggleOffline = onToggleOfflineSimulation
        )

        Spacer(modifier = Modifier.height(18.dp))

        // 1. Encabezado del Buzo
        Text(
            text  = "Bienvenido,",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text       = user.name,
            style      = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color      = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text       = user.role.displayName(),
            style      = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color      = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(24.dp))

        // 2. Título de Sección
        Text(
            text       = "Resumen de faenas",
            style      = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color      = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(14.dp))

        // 3. Grid 2x2 de 4 tarjetas operativas
        DashboardMetricGrid(
            item1 = DashboardCardData(
                title       = "En Curso",
                count       = activeCount,
                subtitle    = "Faenas activas ahora",
                accentColor = MaterialTheme.colorScheme.primary
            ),
            item2 = DashboardCardData(
                title       = "Programadas",
                count       = plannedCount,
                subtitle    = "Próximas faenas",
                accentColor = MaterialTheme.colorScheme.secondary
            ),
            item3 = DashboardCardData(
                title       = "Completadas",
                count       = finishedCount,
                subtitle    = "En el historial",
                accentColor = MaterialTheme.aquaColors.success
            ),
            item4 = DashboardCardData(
                title       = "Total",
                count       = activeCount + plannedCount + finishedCount,
                subtitle    = "Todos los planes",
                accentColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )

        Spacer(modifier = Modifier.height(20.dp))

        // 4. Recordatorio Operativo de Seguridad
        OutlinedCard(
            modifier = Modifier.fillMaxWidth(),
            shape    = RoundedCornerShape(12.dp),
            border   = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            colors   = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier          = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text       = "Protocolo Cero Omisiones",
                        style      = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color      = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text  = "Mantenga comunicación radial constante. No inicie el descenso sin autorización presencial del Supervisor.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}


// ─── Vista para Roles Administrativos (Jefe de Centro / Supervisor / Prevencionista) ──

/**
 * Vista de Dashboard optimizada para mandos medios y supervisores acuícolas.
 *
 * Componentes de supervisión:
 * - Encabezado corporativo: Etiqueta azul con el rol, saludo formal y directriz de cero omisiones.
 * - Estado del Personal: Tarjeta horizontal delgada que indica el estado del Buzo de Emergencia.
 * - Datos Ambientales Simulados: Temperatura del agua, visibilidad submarina y corriente.
 * - Grid de Métricas 2x2: Inmersiones de hoy, conformidad de seguridad (%), evidencias fotográficas y total.
 * - Tarjeta Destacada de Acción (CTA): Tarjeta de faena "EN CHEQUEO PREVIO" con botón naranja
 *   para continuar de inmediato con el Checklist Digital.
 */
@Composable
fun AdminDashboardContent(
    user                      : User,
    activePlans               : List<ImmersionPlan>,
    plannedPlans              : List<ImmersionPlan>,
    finishedPlans             : List<ImmersionPlan>,
    complianceRate            : String,
    photoCount                : Int,
    pendingAlertsCount        : Int = 0,
    envConditions             : DashboardViewModel.EnvironmentalConditions,
    standbyDiver              : DashboardViewModel.StandbyDiverStatus,
    onNavigateToChecklist     : (planId: Int, type: ChecklistType) -> Unit,
    onNavigateToPostDive      : (planId: Int) -> Unit = {},
    onNavigateToAlerts        : () -> Unit = {},
    isOfflineSimulated        : Boolean = false,
    pendingSyncCount          : Int = 0,
    onToggleOfflineSimulation : () -> Unit = {},
    isPortClosedSimulated     : Boolean = false,
    onTogglePortClosedSimulation: () -> Unit = {},
    modifier                  : Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        // Banner de Sincronización / Modo Alta Mar
        HighSeasBanner(
            isOffline = isOfflineSimulated,
            pendingCount = pendingSyncCount,
            onToggleOffline = onToggleOfflineSimulation
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Banner Estado Capitanía de Puerto (Abierto / Cerrado por mal clima)
        OutlinedCard(
            modifier = Modifier.fillMaxWidth(),
            shape    = RoundedCornerShape(12.dp),
            colors   = CardDefaults.outlinedCardColors(
                containerColor = if (isPortClosedSimulated) MaterialTheme.colorScheme.errorContainer else MaterialTheme.aquaColors.successContainer
            ),
            border   = BorderStroke(
                width = 1.dp,
                color = if (isPortClosedSimulated) MaterialTheme.colorScheme.error else MaterialTheme.aquaColors.success
            )
        ) {
            Row(
                modifier          = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text       = if (isPortClosedSimulated) "⚓ Capitanía de Puerto: CERRADO (Mal Clima)" else "⚓ Capitanía de Puerto: ABIERTO",
                        style      = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color      = if (isPortClosedSimulated) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.aquaColors.onSuccessContainer
                    )
                    Text(
                        text  = if (isPortClosedSimulated) {
                            "Faenas bloqueadas para inicio o cierre por restricción marítima."
                        } else {
                            "Zarpe habilitado. Fuente: Open-Meteo + Simulación Capitanía."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isPortClosedSimulated) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.aquaColors.onSuccessContainer
                    )
                }
                Switch(
                    checked         = isPortClosedSimulated,
                    onCheckedChange = { onTogglePortClosedSimulation() }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 1. Encabezado Administrativo
        Surface(
            shape  = RoundedCornerShape(6.dp),
            color  = MaterialTheme.colorScheme.primaryContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
        ) {
            Text(
                text          = user.role.displayName().uppercase(),
                style         = MaterialTheme.typography.labelSmall,
                fontWeight    = FontWeight.Bold,
                color         = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier      = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                letterSpacing = 1.sp
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text       = "Hola, ${user.name}",
            style      = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color      = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text  = "Panel de control y trazabilidad submarina. Asegure la verificación pre y post inmersión sin omisiones antes del descenso al agua.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(18.dp))

        // 2. Estado del Personal: Buzo de Emergencia en Stand-by
        OutlinedCard(
            modifier = Modifier.fillMaxWidth(),
            shape    = RoundedCornerShape(12.dp),
            border   = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            colors   = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier          = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.aquaColors.success)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text       = "${standbyDiver.diverName} (${standbyDiver.status})",
                        style      = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color      = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text  = standbyDiver.detail,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.aquaColors.successContainer
                ) {
                    Text(
                        text       = "Buzo de Emergencia",
                        style      = MaterialTheme.typography.labelSmall,
                        color      = MaterialTheme.aquaColors.onSuccessContainer,
                        fontWeight = FontWeight.SemiBold,
                        modifier   = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 3. Contexto Meteorológico y Marítimo Real (Open-Meteo API Externa)
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AquaMetricCard(
                title      = "Temp. Aire",
                value      = envConditions.waterTemp,
                valueColor = MaterialTheme.colorScheme.primary,
                modifier   = Modifier.weight(1f)
            )
            AquaMetricCard(
                title      = "Viento Superf.",
                value      = envConditions.windSpeed,
                valueColor = MaterialTheme.colorScheme.primary,
                modifier   = Modifier.weight(1f)
            )
            AquaMetricCard(
                title      = "Oleaje Mar",
                value      = envConditions.waveHeight,
                valueColor = MaterialTheme.colorScheme.primary,
                modifier   = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Etiqueta explícita de fuente externa (Cumplimiento Obligatorio Anexo Técnico D)
        Surface(
            shape    = RoundedCornerShape(8.dp),
            color    = MaterialTheme.colorScheme.surfaceVariant,
            border   = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier          = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector        = Icons.Default.Sensors,
                    contentDescription = "Fuente Externa",
                    tint               = MaterialTheme.colorScheme.primary,
                    modifier           = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text  = "🌐 Fuente Externa: Open-Meteo Marine API (Contexto Oceanográfico — No constituye autorización automática de zarpe)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 4. Grid de Métricas de Supervisión (2x2)
        val todayTotal = activePlans.size + plannedPlans.size
        DashboardMetricGrid(
            item1 = DashboardCardData(
                title       = "Inmersiones Hoy",
                count       = todayTotal,
                subtitle    = "${activePlans.size} en chequeo / curso",
                accentColor = MaterialTheme.colorScheme.primary
            ),
            item2 = DashboardCardData(
                title       = "Conformidad",
                count       = 98,
                subtitle    = "$complianceRate Cero omisiones",
                accentColor = MaterialTheme.aquaColors.success
            ),
            item3 = DashboardCardData(
                title       = "Evidencias",
                count       = photoCount,
                subtitle    = "Capturas fotográficas",
                accentColor = MaterialTheme.colorScheme.secondary
            ),
            item4 = DashboardCardData(
                title       = "Total Histórico",
                count       = activePlans.size + plannedPlans.size + finishedPlans.size,
                subtitle    = "Planes registrados",
                accentColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )

        // Banner de Alertas Hiperbáricas Pendientes para el Jefe de Centro
        if (pendingAlertsCount > 0) {
            Spacer(modifier = Modifier.height(16.dp))
            Surface(
                onClick = onNavigateToAlerts,
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.errorContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = "Alertas Pendientes",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "⚠️ $pendingAlertsCount Alerta(s) Hiperbárica(s) Inborrable(s)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Text(
                            text = "Exceso de velocidad registrado por Dispositivo Census. Toque para auditar.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 5. Tarjeta Destacada de Acción (CTA)
        val targetPlan = activePlans.firstOrNull() ?: plannedPlans.firstOrNull()
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape    = RoundedCornerShape(16.dp),
            colors   = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border   = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text          = "EN CHEQUEO PREVIO",
                            style         = MaterialTheme.typography.labelSmall,
                            color         = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight    = FontWeight.ExtraBold,
                            modifier      = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            letterSpacing = 1.sp
                        )
                    }

                    Text(
                        text       = "Prioridad Alta",
                        style      = MaterialTheme.typography.labelSmall,
                        color      = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text       = targetPlan?.workType ?: "Inspección de Mallas Peceras",
                    style      = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color      = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text  = "Ubicación: ${targetPlan?.location ?: "Jaula 104"} • Duración: ${targetPlan?.durationMinutes ?: 60} min",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick  = {
                        val planId = targetPlan?.id ?: 1
                        val checkType = if (targetPlan?.status == ImmersionStatus.PLANIFICADA) ChecklistType.PRE else ChecklistType.POST
                        onNavigateToChecklist(planId, checkType)
                    },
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
                        imageVector        = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint               = MaterialTheme.colorScheme.onPrimary,
                        modifier           = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text       = "Continuar Checklist Digital",
                        style      = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color      = MaterialTheme.colorScheme.onPrimary
                    )
                }

                // Opción para registrar Bitácora Post-Inmersión y telemetría si la faena está en curso
                if (targetPlan?.status == ImmersionStatus.EN_CURSO) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { onNavigateToPostDive(targetPlan.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Sensors,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Bitácora Post-Inmersión (Census)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

// ─── Previews ─────────────────────────────────────────────────────────────────

@Preview(showBackground = true)
@Composable
fun DiverDashboardPreview() {
    AquaCheckTheme {
        DiverDashboardContent(
            user          = User(1, "Pedro Pablo Gómez", UserRole.BUZO),
            activeCount   = 1,
            plannedCount  = 2,
            finishedCount = 5
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AdminDashboardPreview() {
    AquaCheckTheme {
        AdminDashboardContent(
            user                  = User(2, "Carlos Mendoza", UserRole.SUPERVISOR),
            activePlans           = emptyList(),
            plannedPlans          = emptyList(),
            finishedPlans         = emptyList(),
            complianceRate        = "100%",
            photoCount            = 12,
            envConditions         = DashboardViewModel.EnvironmentalConditions("9.5 °C", "12 m", "0.4 nudos"),
            standbyDiver          = DashboardViewModel.StandbyDiverStatus("Juan Pérez", "En puente", "Listo"),
            onNavigateToChecklist = { _, _ -> }
        )
    }
}
