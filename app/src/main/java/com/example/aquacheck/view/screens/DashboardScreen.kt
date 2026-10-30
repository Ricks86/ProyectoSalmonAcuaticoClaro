package com.example.aquacheck.view.screens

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
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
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
 */
@Composable
fun DashboardScreen(
    repository            : AquaCheckRepository,
    loggedInUser          : User,
    paddingValues         : PaddingValues,
    onNavigateToChecklist : (planId: Int, type: ChecklistType) -> Unit,
    modifier              : Modifier = Modifier
) {
    val dashboardViewModel: DashboardViewModel = viewModel(
        factory = DashboardViewModel.Factory(repository, loggedInUser)
    )

    // Estados observados desde el ViewModel
    val activePlans   by dashboardViewModel.activePlans.collectAsState()
    val plannedPlans  by dashboardViewModel.plannedPlans.collectAsState()
    val finishedPlans by dashboardViewModel.finishedPlans.collectAsState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(paddingValues)
    ) {
        if (loggedInUser.role.isDiver()) {
            DiverDashboardContent(
                user          = loggedInUser,
                activeCount   = activePlans.size,
                plannedCount  = plannedPlans.size,
                finishedCount = finishedPlans.size
            )
        } else {
            AdminDashboardContent(
                user                  = loggedInUser,
                activePlans           = activePlans,
                plannedPlans          = plannedPlans,
                finishedPlans         = finishedPlans,
                complianceRate        = dashboardViewModel.complianceRate,
                photoCount            = dashboardViewModel.photoEvidenceCount,
                envConditions         = dashboardViewModel.environmentalConditions,
                standbyDiver          = dashboardViewModel.standbyDiverStatus,
                onNavigateToChecklist = onNavigateToChecklist
            )
        }
    }
}


// ─── Vista para el Rol de Buzo (Panel Operativo) ──────────────────────────────

/**
 * Vista de Dashboard optimizada para el buzo operativo.
 *
 * Presenta información concisa sobre su turno:
 * - Saludo con nombre del buzo.
 * - Grid 2x2 de métricas con el recuento de faenas (En Curso, Programadas, Completadas y Total).
 * - Recordatorio de seguridad marítima (Cero Omisiones).
 */
@Composable
fun DiverDashboardContent(
    user         : User,
    activeCount  : Int,
    plannedCount : Int,
    finishedCount: Int,
    modifier     : Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 20.dp)
    ) {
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
    user                  : User,
    activePlans           : List<ImmersionPlan>,
    plannedPlans          : List<ImmersionPlan>,
    finishedPlans         : List<ImmersionPlan>,
    complianceRate        : String,
    photoCount            : Int,
    envConditions         : DashboardViewModel.EnvironmentalConditions,
    standbyDiver          : DashboardViewModel.StandbyDiverStatus,
    onNavigateToChecklist : (planId: Int, type: ChecklistType) -> Unit,
    modifier              : Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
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

        // 3. Datos Ambientales Simulados (3 indicadores)
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AquaMetricCard(
                title      = "Temp. Agua",
                value      = envConditions.waterTemp,
                valueColor = MaterialTheme.colorScheme.primary,
                modifier   = Modifier.weight(1f)
            )
            AquaMetricCard(
                title      = "Visibilidad",
                value      = envConditions.visibility,
                valueColor = MaterialTheme.colorScheme.primary,
                modifier   = Modifier.weight(1f)
            )
            AquaMetricCard(
                title      = "Corriente",
                value      = envConditions.current,
                valueColor = MaterialTheme.colorScheme.primary,
                modifier   = Modifier.weight(1f)
            )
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
