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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aquacheck.model.local.entities.ChecklistType
import com.example.aquacheck.model.local.entities.ImmersionLevel
import com.example.aquacheck.model.local.entities.ImmersionPlan
import com.example.aquacheck.model.local.entities.ImmersionStatus
import com.example.aquacheck.model.local.entities.User
import com.example.aquacheck.model.local.entities.UserRole
import com.example.aquacheck.model.repository.AquaCheckRepository
import com.example.aquacheck.ui.theme.AquaCheckTheme
import com.example.aquacheck.ui.theme.AquaDanger
import com.example.aquacheck.ui.theme.AquaNavy
import com.example.aquacheck.ui.theme.AquaOnDark
import com.example.aquacheck.ui.theme.AquaOnDarkSecondary
import com.example.aquacheck.ui.theme.AquaOrange
import com.example.aquacheck.ui.theme.AquaSuccess
import com.example.aquacheck.ui.theme.AquaSurface
import com.example.aquacheck.ui.theme.AquaSurfaceVariant
import com.example.aquacheck.ui.theme.AquaWarning
import com.example.aquacheck.view.components.AquaMetricCard
import com.example.aquacheck.viewmodel.DashboardViewModel

import com.example.aquacheck.model.local.entities.isDiver
import com.example.aquacheck.model.local.entities.displayName

// ─── Pantalla Principal (Stateful) ────────────────────────────────────────────

/**
 * Pantalla del Dashboard principal de AquaCheck.
 *
 * Actúa como contenedor Stateful: obtiene los datos del [DashboardViewModel],
 * resuelve los planes activos, programados y finalizados, y delega el dibujo
 * condicionalmente según el rol del usuario autenticado:
 * - Si el usuario es un Buzo (`BUZO`, `BUZO_DE_EMERGENCIA`), renderiza [BuzoDashboardContent].
 * - Si es personal Administrativo o de Supervisión (`SUPERVISOR`, `JEFE_DE_CENTRO`, `PREVENCIONISTA`),
 *   renderiza [AdminDashboardContent].
 *
 * La navegación global (Scaffold, TopAppBar, NavigationBar y ModalNavigationDrawer) vive en
 * [com.example.aquacheck.view.navigation.AppNavigation], permitiendo que esta pantalla se enfoque
 * exclusivamente en sus métricas y tarjetas operativas.
 *
 * @param repository Repositorio de datos para construir el ViewModel.
 * @param loggedInUser El usuario cuya sesión está activa.
 * @param paddingValues Insets entregados por el Scaffold contenedor en AppNavigation.
 * @param onNavigateToChecklist Callback para navegar al Checklist de un plan específico.
 */
@Composable
fun DashboardScreen(
    repository            : AquaCheckRepository,
    loggedInUser          : User,
    paddingValues         : PaddingValues = PaddingValues(),
    onNavigateToChecklist : (planId: Int, type: ChecklistType) -> Unit = { _, _ -> }
) {
    val viewModel: DashboardViewModel = viewModel(
        factory = DashboardViewModel.Factory(repository, loggedInUser)
    )

    val activePlans   by viewModel.activePlans.collectAsState()
    val plannedPlans  by viewModel.plannedPlans.collectAsState()
    val finishedPlans by viewModel.finishedPlans.collectAsState()

    if (viewModel.loggedInUser.role.isDiver()) {
        BuzoDashboardContent(
            user          = viewModel.loggedInUser,
            activeCount   = activePlans.size,
            plannedCount  = plannedPlans.size,
            finishedCount = finishedPlans.size,
            modifier      = Modifier.padding(paddingValues)
        )
    } else {
        AdminDashboardContent(
            user                  = viewModel.loggedInUser,
            activePlans           = activePlans,
            plannedPlans          = plannedPlans,
            finishedPlans         = finishedPlans,
            complianceRate        = viewModel.complianceRate,
            photoCount            = viewModel.photoEvidenceCount,
            envConditions         = viewModel.environmentalConditions,
            standbyDiver          = viewModel.standbyDiverStatus,
            onNavigateToChecklist = onNavigateToChecklist,
            modifier              = Modifier.padding(paddingValues)
        )
    }
}








// ─── Vista para Roles Operativos (Buzo / Buzo de Emergencia) ─────────────────

/**
 * Vista de Dashboard optimizada para personal operativo de inmersión.
 *
 * Características pedagógicas y de diseño:
 * - Saludo directo y rol destacado en acento naranja (#F5991D).
 * - Sección simple "Resumen de faenas".
 * - Grid visual 2x2 con las 4 tarjetas operativas directas: En Curso, Programadas,
 *   Completadas y Total.
 * - Tarjeta informativa con recordatorio del protocolo de inmersión sin omisiones.
 *
 * @param user Usuario autenticado con rol de Buzo.
 * @param activeCount Cantidad de faenas en curso actualmente.
 * @param plannedCount Cantidad de faenas programadas.
 * @param finishedCount Cantidad de faenas completadas en el historial.
 */
@Composable
fun BuzoDashboardContent(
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
            color      =    AquaOnDark
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text       = user.role.displayName(),
            style      = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color      = AquaOrange
        )

        Spacer(modifier = Modifier.height(24.dp))

        // 2. Título de Sección
        Text(
            text       = "Resumen de faenas",
            style      = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color      = AquaOnDark
        )

        Spacer(modifier = Modifier.height(14.dp))

        // 3. Grid 2x2 de 4 tarjetas
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                SummaryCard(
                    data = DashboardCardData(
                        title       = "En Curso",
                        count       = activeCount,
                        subtitle    = "Faenas activas ahora",
                        accentColor = AquaOrange
                    )
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                SummaryCard(
                    data = DashboardCardData(
                        title       = "Programadas",
                        count       = plannedCount,
                        subtitle    = "Próximas faenas",
                        accentColor = AquaWarning
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                SummaryCard(
                    data = DashboardCardData(
                        title       = "Completadas",
                        count       = finishedCount,
                        subtitle    = "En el historial",
                        accentColor = AquaSuccess
                    )
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                SummaryCard(
                    data = DashboardCardData(
                        title       = "Total",
                        count       = activeCount + plannedCount + finishedCount,
                        subtitle    = "Todos los planes",
                        accentColor = AquaNavy
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 4. Recordatorio Operativo de Seguridad
        OutlinedCard(
            modifier = Modifier.fillMaxWidth(),
            shape    = RoundedCornerShape(12.dp),
            border   = BorderStroke(1.dp, AquaNavy),
            colors   = CardDefaults.outlinedCardColors(containerColor = AquaSurface)
        ) {
            Row(
                modifier          = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(AquaOrange)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text       = "Protocolo Cero Omisiones",
                        style      = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color      = AquaOrange
                    )
                    Text(
                        text  = "Mantenga comunicación radial constante. No inicie el descenso sin autorización presencial del Supervisor.",
                        style = MaterialTheme.typography.labelSmall,
                        color = AquaOnDarkSecondary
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
            color  = AquaNavy,
            border = BorderStroke(1.dp, AquaNavy.copy(alpha = 0.8f))
        ) {
            Text(
                text          = user.role.displayName().uppercase(),
                style         = MaterialTheme.typography.labelSmall,
                fontWeight    = FontWeight.Bold,
                color         = AquaOnDark,
                modifier      = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                letterSpacing = 1.sp
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text       = "Hola, ${user.name}",
            style      = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color      = AquaOnDark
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
            border   = BorderStroke(1.dp, AquaNavy),
            colors   = CardDefaults.outlinedCardColors(containerColor = AquaSurface)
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
                        .background(AquaSuccess)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text       = "${standbyDiver.diverName} (${standbyDiver.status})",
                        style      = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color      = AquaOnDark
                    )
                    Text(
                        text  = standbyDiver.detail,
                        style = MaterialTheme.typography.labelSmall,
                        color = AquaOnDarkSecondary
                    )
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AquaSuccess.copy(alpha = 0.15f)
                ) {
                    Text(
                        text       = "Buzo de Emergencia",
                        style      = MaterialTheme.typography.labelSmall,
                        color      = AquaSuccess,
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
                valueColor = AquaOrange,
                modifier   = Modifier.weight(1f)
            )
            AquaMetricCard(
                title      = "Visibilidad",
                value      = envConditions.visibility,
                valueColor = AquaOrange,
                modifier   = Modifier.weight(1f)
            )
            AquaMetricCard(
                title      = "Corriente",
                value      = envConditions.current,
                valueColor = AquaOrange,
                modifier   = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 4. Grid de Métricas de Supervisión (2x2)
        val todayTotal = activePlans.size + plannedPlans.size
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                SummaryCard(
                    data = DashboardCardData(
                        title       = "Inmersiones Hoy",
                        count       = todayTotal,
                        subtitle    = "${activePlans.size} en chequeo / curso",
                        accentColor = AquaOrange
                    )
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                SummaryCard(
                    data = DashboardCardData(
                        title       = "Conformidad",
                        count       = 98,
                        subtitle    = "$complianceRate Cero omisiones",
                        accentColor = AquaSuccess
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                SummaryCard(
                    data = DashboardCardData(
                        title       = "Evidencias",
                        count       = photoCount,
                        subtitle    = "Capturas fotográficas",
                        accentColor = AquaOnDark
                    )
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                SummaryCard(
                    data = DashboardCardData(
                        title       = "Total Histórico",
                        count       = activePlans.size + plannedPlans.size + finishedPlans.size,
                        subtitle    = "Planes registrados",
                        accentColor = AquaNavy
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 5. Tarjeta Destacada de Acción (CTA)
        val targetPlan = activePlans.firstOrNull() ?: plannedPlans.firstOrNull()
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape    = RoundedCornerShape(16.dp),
            colors   = CardDefaults.cardColors(containerColor = AquaSurface),
            border   = BorderStroke(1.5.dp, AquaOrange.copy(alpha = 0.8f))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = AquaOrange.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text          = "EN CHEQUEO PREVIO",
                            style         = MaterialTheme.typography.labelSmall,
                            color         = AquaOrange,
                            fontWeight    = FontWeight.ExtraBold,
                            modifier      = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            letterSpacing = 1.sp
                        )
                    }

                    Text(
                        text       = "Prioridad Alta",
                        style      = MaterialTheme.typography.labelSmall,
                        color      = AquaDanger,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text       = targetPlan?.workType ?: "Inspección de Mallas Peceras",
                    style      = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color      = AquaOnDark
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
                    colors   = ButtonDefaults.buttonColors(containerColor = AquaOrange)
                ) {
                    Icon(
                        imageVector        = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint               = Color.Black,
                        modifier           = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text       = "Continuar Checklist Digital",
                        style      = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color      = Color.Black
                    )
                }
            }
        }
    }
}



/**
 * Datos necesarios para renderizar una tarjeta de resumen en el grid del Dashboard.
 *
 * @property title Título de la tarjeta (ej. "En Curso").
 * @property count Número a destacar visualmente (cantidad de planes en ese estado).
 * @property subtitle Texto secundario que contextualiza el contador.
 * @property accentColor Color del borde superior y del contador, según el estado semántico.
 */
data class DashboardCardData(
    val title      : String,
    val count      : Int,
    val subtitle   : String,
    val accentColor: androidx.compose.ui.graphics.Color
)

/**
 * Tarjeta individual del grid de resumen del Dashboard.
 * Muestra un contador prominente y una descripción del estado del plan.
 */
@Composable
fun SummaryCard(data: DashboardCardData) {
    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(12.dp),
        colors    = CardDefaults.cardColors(containerColor = AquaSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text       = data.count.toString(),
                style      = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.ExtraBold,
                color      = data.accentColor
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text       = data.title,
                style      = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text  = data.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}


// ─── Previews ─────────────────────────────────────────────────────────────────

@Preview(showBackground = true)
@Composable
fun DashboardContentAdminPreview() {
    AquaCheckTheme {
        AdminDashboardContent(
            user                  = User(1, "María González", UserRole.SUPERVISOR),
            activePlans           = listOf(
                ImmersionPlan(
                    id                   = 1,
                    date                 = "2026-09-18",
                    location             = "Jaula 104 — Sector B",
                    assignedEquipment    = "DESCO Modelo X + Compresor Honda GX200",
                    workType             = "Inspección de Mallas Peceras",
                    immersionLevel       = ImmersionLevel.COMERCIAL,
                    navyApproved         = true,
                    durationMinutes      = 60,
                    tableRecommendations = "Tabla US Navy Rev.7",
                    templateId           = 1,
                    status               = ImmersionStatus.EN_CURSO
                )
            ),
            plannedPlans          = emptyList(),
            finishedPlans         = emptyList(),
            complianceRate        = "98.4%",
            photoCount            = 14,
            envConditions         = DashboardViewModel.EnvironmentalConditions(),
            standbyDiver          = DashboardViewModel.StandbyDiverStatus(),
            onNavigateToChecklist = { _, _ -> }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DashboardContentDiverPreview() {
    AquaCheckTheme {
        BuzoDashboardContent(
            user          = User(2, "Carlos Mendoza", UserRole.BUZO),
            activeCount   = 1,
            plannedCount  = 2,
            finishedCount = 5
        )
    }
}

