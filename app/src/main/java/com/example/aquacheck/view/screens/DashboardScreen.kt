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
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import com.example.aquacheck.viewmodel.DashboardViewModel
import kotlinx.coroutines.launch

import com.example.aquacheck.model.local.entities.isDiver
import com.example.aquacheck.model.local.entities.displayName

// ─── Modelos de navegación ────────────────────────────────────────────────────

/**
 * Ítem de la barra de navegación inferior (BottomNav).
 *
 * @property label Etiqueta visible bajo el ícono.
 * @property icon Ícono representativo de la sección.
 * @property isHome Indica si el destino corresponde a la pestaña de inicio del Dashboard.
 * @property onSelect Acción de navegación disparada al pulsar este ítem.
 */
data class BottomNavItem(
    val label   : String,
    val icon    : ImageVector,
    val isHome  : Boolean = false,
    val onSelect: () -> Unit = {}
)

/**
 * Ítem del menú lateral (NavigationDrawer).
 *
 * @property label Nombre descriptivo de la sección según el rol.
 * @property icon Ícono del menú lateral.
 * @property action Acción a ejecutar al seleccionar este ítem.
 */
data class DrawerItem(
    val label : String,
    val icon  : ImageVector,
    val action: () -> Unit = {}
)

// ─── Pantalla Principal (Stateful) ────────────────────────────────────────────

/**
 * Pantalla del Dashboard principal de AquaCheck.
 *
 * Actúa como contenedor Stateful: obtiene los datos del [DashboardViewModel],
 * resuelve el estado de sesión desde [AuthViewModel] y delega el dibujo
 * al componente Stateless [DashboardContent].
 *
 * @param repository Repositorio de datos para construir el ViewModel.
 * @param loggedInUser El usuario cuya sesión está activa.
 * @param onLogout Callback que dispara el cierre de sesión y la navegación al Login.
 * @param onNavigateToPlanner Callback para navegar al Planificador de Inmersiones.
 * @param onNavigateToHistory Callback para navegar al Historial.
 * @param onNavigateToReports Callback para navegar a Informes.
 * @param onNavigateToProfile Callback para navegar al Perfil del usuario.
 * @param onNavigateToChecklist Callback para navegar al Checklist de un plan específico.
 */
@Composable
fun DashboardScreen(
    repository             : AquaCheckRepository,
    loggedInUser           : User,
    paddingValues          : PaddingValues = PaddingValues(),
    onLogout               : () -> Unit = {},
    onNavigateToPlanner    : () -> Unit = {},
    onNavigateToHistory    : () -> Unit = {},
    onNavigateToReports    : () -> Unit = {},
    onNavigateToProfile    : () -> Unit = {},
    onNavigateToChecklist  : (planId: Int, type: ChecklistType) -> Unit = { _, _ -> }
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


// ─── Contenido visual (Stateless) ────────────────────────────────────────────

/**
 * Componente visual principal del Dashboard.
 *
 * Aplica Control de Acceso Basado en Roles (RBAC) tanto en su navegación (barra inferior
 * y Drawer) como en el contenido visual de la pantalla:
 * - Si el usuario es un Buzo (`BUZO`, `BUZO_DE_EMERGENCIA`), renderiza [BuzoDashboardContent].
 * - Si es personal Administrativo o de Supervisión (`SUPERVISOR`, `JEFE_DE_CENTRO`, `PREVENCIONISTA`),
 *   renderiza [AdminDashboardContent].
 *
 * @param complianceRate Porcentaje de conformidad simulado (ej. 98.4%).
 * @param photoCount Conteo de capturas fotográficas registradas en chequeos.
 * @param envConditions Lecturas meteorológicas y oceanográficas actuales.
 * @param standbyDiver Estado de disponibilidad del buzo de emergencia.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardContent(
    user                   : User,
    activePlans            : List<ImmersionPlan>,
    plannedPlans           : List<ImmersionPlan>,
    finishedPlans          : List<ImmersionPlan>,
    complianceRate         : String                                     = "98.4%",
    photoCount             : Int                                        = 14,
    envConditions          : DashboardViewModel.EnvironmentalConditions = DashboardViewModel.EnvironmentalConditions(),
    standbyDiver           : DashboardViewModel.StandbyDiverStatus      = DashboardViewModel.StandbyDiverStatus(),
    onLogout               : () -> Unit,
    onNavigateToPlanner    : () -> Unit,
    onNavigateToHistory    : () -> Unit,
    onNavigateToReports    : () -> Unit,
    onNavigateToProfile    : () -> Unit,
    onNavigateToChecklist  : (planId: Int, type: ChecklistType) -> Unit
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope       = rememberCoroutineScope()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    // ─── Filtrado de barra inferior según RBAC ────────────────────────────────
    val bottomNavItems = if (user.role.isDiver()) {
        listOf(
            BottomNavItem("Inicio",    Icons.Default.Home, isHome = true),
            BottomNavItem("Historial", Icons.Default.List, onSelect = onNavigateToHistory),
            BottomNavItem("Perfil",    Icons.Default.Person, onSelect = onNavigateToProfile)
        )
    } else {
        listOf(
            BottomNavItem("Inicio",       Icons.Default.Home, isHome = true),
            BottomNavItem("Planificador", Icons.Default.Edit, onSelect = onNavigateToPlanner),
            BottomNavItem("Historial",    Icons.Default.List, onSelect = onNavigateToHistory),
            BottomNavItem("Informes",     Icons.Default.Check, onSelect = onNavigateToReports),
            BottomNavItem("Perfil",       Icons.Default.Person, onSelect = onNavigateToProfile)
        )
    }

    // ─── Filtrado de menú lateral (Drawer) según RBAC ─────────────────────────
    val drawerItems = if (user.role.isDiver()) {
        listOf(
            DrawerItem("Dashboard / Mi Turno",   Icons.Default.Home, action = { selectedTab = 0 }),
            DrawerItem("Mi Historial Realizado", Icons.Default.List, action = onNavigateToHistory),
            DrawerItem("Mi Perfil de Buzo",       Icons.Default.Person, action = onNavigateToProfile)
        )
    } else {
        listOf(
            DrawerItem("Dashboard / Inicio",          Icons.Default.Home, action = { selectedTab = 0 }),
            DrawerItem("Planificador de Inmersiones", Icons.Default.Edit, action = onNavigateToPlanner),
            DrawerItem("Historial General",           Icons.Default.List, action = onNavigateToHistory),
            DrawerItem("Informes de Rendimiento",     Icons.Default.Check, action = onNavigateToReports),
            DrawerItem("Perfil y Configuración",       Icons.Default.Person, action = onNavigateToProfile)
        )
    }

    ModalNavigationDrawer(
        drawerState   = drawerState,
        drawerContent = {
            DashboardDrawer(
                user        = user,
                drawerItems = drawerItems,
                onItemClick = { item ->
                    scope.launch { drawerState.close() }
                    item.action()
                },
                onLogout    = {
                    scope.launch { drawerState.close() }
                    onLogout()
                }
            )
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text       = "AquaCheck",
                            fontWeight = FontWeight.ExtraBold,
                            color      = AquaOrange
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(
                                imageVector        = Icons.Default.Menu,
                                contentDescription = "Abrir menú",
                                tint               = AquaOrange
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = AquaNavy
                    )
                )
            },
            bottomBar = {
                NavigationBar(containerColor = AquaSurface) {
                    bottomNavItems.forEach { item ->
                        val isSelected = item.isHome && selectedTab == 0
                        NavigationBarItem(
                            selected = isSelected,
                            onClick  = {
                                if (item.isHome) {
                                    selectedTab = 0
                                } else {
                                    item.onSelect()
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector        = item.icon,
                                    contentDescription = item.label
                                )
                            },
                            label  = { Text(item.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor   = AquaOrange,
                                selectedTextColor   = AquaOrange,
                                indicatorColor      = AquaSurfaceVariant,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            // ─── Renderizado Condicional por Rol (Sprint 5.2) ────────────────────────
            if (user.role.isDiver()) {
                BuzoDashboardContent(
                    user          = user,
                    activeCount   = activePlans.size,
                    plannedCount  = plannedPlans.size,
                    finishedCount = finishedPlans.size,
                    modifier      = Modifier.padding(innerPadding)
                )
            } else {
                AdminDashboardContent(
                    user                  = user,
                    activePlans           = activePlans,
                    plannedPlans          = plannedPlans,
                    finishedPlans         = finishedPlans,
                    complianceRate        = complianceRate,
                    photoCount            = photoCount,
                    envConditions         = envConditions,
                    standbyDiver          = standbyDiver,
                    onNavigateToChecklist = onNavigateToChecklist,
                    modifier              = Modifier.padding(innerPadding)
                )
            }
        }
    }
}


// ─── Menú Lateral ────────────────────────────────────────────────────────────

/**
 * Contenido del NavigationDrawer lateral con filtrado dinámico RBAC.
 * Muestra el nombre y rol del usuario activo, los accesos a secciones autorizadas
 * y el botón para cerrar sesión.
 *
 * @param onItemClick Callback invocado al presionar un [DrawerItem]. Ejecuta la acción asignada.
 */
@Composable
fun DashboardDrawer(
    user        : User,
    drawerItems : List<DrawerItem>,
    onItemClick : (item: DrawerItem) -> Unit,
    onLogout    : () -> Unit
) {
    ModalDrawerSheet(drawerContainerColor = AquaSurface) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text       = "AquaCheck",
                style      = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color      = AquaOrange
            )
            Text(
                text  = "AquaChile",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        HorizontalDivider(color = AquaNavy)

        // Información del usuario activo
        Row(
            modifier          = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector        = Icons.Default.Person,
                contentDescription = null,
                tint               = AquaOrange,
                modifier           = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text       = user.name,
                    style      = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text  = user.role.displayName(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        HorizontalDivider(color = AquaNavy)
        Spacer(modifier = Modifier.height(8.dp))

        // Secciones del drawer filtradas según el rol
        drawerItems.forEach { item ->
            NavigationDrawerItem(
                icon   = { Icon(item.icon, contentDescription = item.label, tint = AquaOrange) },
                label  = { Text(item.label) },
                selected = false,
                onClick  = { onItemClick(item) },
                colors   = NavigationDrawerItemDefaults.colors(
                    unselectedContainerColor = AquaSurface
                )
            )
        }

        Spacer(modifier = Modifier.weight(1f))
        HorizontalDivider(color = AquaNavy)

        TextButton(
            onClick  = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Text("Cerrar sesión", color = AquaDanger)
        }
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
            EnvironmentalItem(
                label    = "Temp. Agua",
                value    = envConditions.waterTemp,
                modifier = Modifier.weight(1f)
            )
            EnvironmentalItem(
                label    = "Visibilidad",
                value    = envConditions.visibility,
                modifier = Modifier.weight(1f)
            )
            EnvironmentalItem(
                label    = "Corriente",
                value    = envConditions.current,
                modifier = Modifier.weight(1f)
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


// ─── Componentes Auxiliares ──────────────────────────────────────────────────

/**
 * Micro-tarjeta para visualizar una condición oceanográfica o climática simulada.
 *
 * @param label Título de la métrica (ej. "Temp. Agua").
 * @param value Valor actual formateado (ej. "9.5°C").
 */
@Composable
fun EnvironmentalItem(
    label   : String,
    value   : String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape    = RoundedCornerShape(10.dp),
        colors   = CardDefaults.cardColors(containerColor = AquaSurface),
        border   = BorderStroke(1.dp, AquaSurfaceVariant)
    ) {
        Column(
            modifier            = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text  = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text       = value,
                style      = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color      = AquaOrange,
                textAlign  = TextAlign.Center
            )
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
        DashboardContent(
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
            plannedPlans          = listOf(),
            finishedPlans         = listOf(),
            onLogout              = {},
            onNavigateToPlanner   = {},
            onNavigateToHistory   = {},
            onNavigateToReports   = {},
            onNavigateToProfile   = {},
            onNavigateToChecklist = { _, _ -> }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DashboardContentDiverPreview() {
    AquaCheckTheme {
        DashboardContent(
            user                  = User(2, "Carlos Mendoza", UserRole.BUZO),
            activePlans           = listOf(),
            plannedPlans          = listOf(),
            finishedPlans         = listOf(),
            onLogout              = {},
            onNavigateToPlanner   = {},
            onNavigateToHistory   = {},
            onNavigateToReports   = {},
            onNavigateToProfile   = {},
            onNavigateToChecklist = { _, _ -> }
        )
    }
}

