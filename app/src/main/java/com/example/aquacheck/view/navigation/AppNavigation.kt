package com.example.aquacheck.view.navigation

import android.app.Activity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Check
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.aquacheck.data.preferences.SessionPreferences
import com.example.aquacheck.data.sync.SyncManager
import com.example.aquacheck.model.local.entities.ChecklistType
import com.example.aquacheck.model.local.entities.User
import com.example.aquacheck.model.local.entities.displayName
import com.example.aquacheck.model.local.entities.isDiver
import com.example.aquacheck.model.local.entities.canManageHr
import com.example.aquacheck.model.repository.AquaCheckRepository
import com.example.aquacheck.ui.theme.aquaColors
import com.example.aquacheck.view.screens.AlertsPanelScreen
import com.example.aquacheck.view.screens.ChecklistScreen
import com.example.aquacheck.view.screens.DashboardScreen
import com.example.aquacheck.view.screens.HistoryScreen
import com.example.aquacheck.view.screens.HrManagementScreen
import com.example.aquacheck.view.screens.LoginScreen
import com.example.aquacheck.view.screens.PlannerScreen
import com.example.aquacheck.view.screens.PostDiveScreen
import com.example.aquacheck.view.screens.ProfileScreen
import com.example.aquacheck.view.screens.ReportsScreen
import com.example.aquacheck.viewmodel.AlertsPanelViewModel
import com.example.aquacheck.viewmodel.AuthViewModel
import com.example.aquacheck.viewmodel.HrViewModel
import com.example.aquacheck.viewmodel.PostDiveViewModel
import kotlinx.coroutines.launch

/**
 * Rutas de navegación de la app, definidas como constantes para evitar errores de tipeo.
 *
 * Las rutas con parámetros usan el formato estándar de Navigation Compose:
 * `"ruta/{argumento}"`. Los argumentos se declaran en [navArgument] y se leen
 * desde el [androidx.navigation.NavBackStackEntry] en el lambda del composable.
 */
object Routes {
    /** Pantalla inicial: selector de usuario. */
    const val LOGIN       = "login"

    /** Pantalla principal tras iniciar sesión. */
    const val DASHBOARD   = "dashboard"

    /** Módulo Planificador de Inmersiones. */
    const val PLANNER     = "planner"

    /** Historial de inmersiones finalizadas con filtrado por rol. */
    const val HISTORY     = "history"

    /** Informes de rendimiento de seguridad (métricas y Top 3 fallas). */
    const val REPORTS     = "reports"

    /** Gestión de Recursos Humanos, Parámetros Dinámicos y Fichas Médicas. */
    const val HR_MANAGEMENT = "hr_management"

    /** Bitácora Post-Inmersión y auditoría de velocidades de descompresión (Sprint 12). */
    const val POST_DIVE   = "post_dive/{planId}"
    fun postDiveRoute(planId: Int) = "post_dive/$planId"

    /** Panel de Alertas Hiperbáricas Inborrables para el Jefe de Centro y Prevención. */
    const val ALERTS_PANEL = "alerts_panel"

    /**
     * Perfil del usuario activo: datos de contacto, rol y acción de cerrar sesión.
     * No requiere argumentos porque el usuario ya está disponible en [AppNavigation].
     */
    const val PROFILE     = "profile"

    /**
     * Checklist digital. Recibe parámetros del plan:
     * - `planId`: Id del plan a chequear.
     * - `type`: Tipo de chequeo ("PRE" o "POST").
     */
    const val CHECKLIST   = "checklist/{planId}/{type}"

    /**
     * Construye la ruta de Checklist con sus argumentos resueltos.
     * Se usa en los llamados a [androidx.navigation.NavController.navigate].
     */
    fun checklistRoute(planId: Int, type: ChecklistType) =
        "checklist/$planId/${type.name}"
}

/**
 * Grafo de navegación principal de AquaCheck.
 *
 * Gestiona el [Scaffold] principal y el [ModalNavigationDrawer] global de la aplicación.
 * El [NavHost] vive dentro de este Scaffold, permitiendo que pantallas como [DashboardScreen],
 * [ProfileScreen], [HistoryScreen], [PlannerScreen] y [ReportsScreen] compartan la barra superior
 * (TopAppBar), la barra inferior (NavigationBar) y el menú lateral sin desaparecer al transicionar.
 *
 * Cada pantalla autenticada recibe los `PaddingValues` del Scaffold para no solaparse con las barras.
 *
 * @param repository La instancia del repositorio creada en [MainActivity].
 * @param isDarkTheme Estado booleano del tema (`true` para Modo Bodega / oscuro, `false` para Modo Sol / claro).
 * @param onToggleTheme Callback invocado al pulsar el botón conmutador de tema en la barra superior.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(
    repository: AquaCheckRepository,
    isDarkTheme: Boolean = true,
    onToggleTheme: () -> Unit = {}
) {
    val context = LocalContext.current
    val sessionPreferences = remember { SessionPreferences(context) }
    val syncManager = remember { SyncManager(context, repository, sessionPreferences) }

    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModel.Factory(repository, sessionPreferences)
    )
    val loggedInUser by authViewModel.loggedInUser.collectAsState()
    val isSessionRestored by authViewModel.isSessionRestored.collectAsState()

    val isOfflineSimulated by sessionPreferences.isOfflineSimulation.collectAsState(initial = false)
    val pendingSyncCount by syncManager.pendingSyncCount.collectAsState(initial = 0)

    // Redirección automática si hay sesión persistida en DataStore y estamos en pantalla de Login
    LaunchedEffect(isSessionRestored, loggedInUser) {
        if (isSessionRestored && loggedInUser != null) {
            val destination = navController.currentDestination?.route
            if (destination == null || destination == Routes.LOGIN) {
                navController.navigate(Routes.DASHBOARD) {
                    popUpTo(Routes.LOGIN) { inclusive = true }
                }
            }
        }
    }

    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope       = rememberCoroutineScope()

    /** Lambda de logout: limpia sesión, cierra drawer y regresa al Login limpiando el back stack. */
    val doLogout: () -> Unit = {
        scope.launch { drawerState.close() }
        authViewModel.logout()
        navController.navigate(Routes.LOGIN) {
            popUpTo(0) { inclusive = true }
        }
    }

    // El Scaffold principal solo se visualiza cuando el usuario está autenticado y no está en el login, ni en hr_management, ni en alerts_panel, ni en post_dive ni en checklist
    val isMainScaffoldActive = loggedInUser != null &&
            currentRoute != null &&
            currentRoute != Routes.LOGIN &&
            currentRoute != Routes.HR_MANAGEMENT &&
            currentRoute != Routes.ALERTS_PANEL &&
            currentRoute?.startsWith("post_dive") != true &&
            currentRoute?.startsWith("checklist") != true

    val activeUser = loggedInUser

    val isDiver = activeUser?.role?.isDiver() == true

    /**
     * Helper de navegación para la barra inferior y el menú lateral.
     * Mantiene una sola instancia de cada destino en el back stack y preserva el estado.
     */
    fun navigateTo(route: String) {
        navController.navigate(route) {
            popUpTo(Routes.DASHBOARD) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    // ─── Ítems de la barra de navegación inferior (BottomNav) filtrados por RBAC ────
    val bottomNavItems = buildList {
        add(BottomNavItem("Inicio", Icons.Default.Home, isHome = true, onSelect = { navigateTo(Routes.DASHBOARD) }))
        if (!isDiver) {
            add(BottomNavItem("Planificador", Icons.Default.Edit, onSelect = { navigateTo(Routes.PLANNER) }))
        }
        add(BottomNavItem("Historial", Icons.AutoMirrored.Filled.List, onSelect = { navigateTo(Routes.HISTORY) }))
        if (!isDiver) {
            add(BottomNavItem("Informes", Icons.Default.Check, onSelect = { navigateTo(Routes.REPORTS) }))
        }
        add(BottomNavItem("Perfil", Icons.Default.Person, onSelect = { navigateTo(Routes.PROFILE) }))
    }

    // ─── Ítems del menú lateral (NavigationDrawer) filtrados por RBAC ────────
    val drawerItems = buildList {
        add(DrawerItem(if (isDiver) "Dashboard / Mi Turno" else "Dashboard / Inicio", Icons.Default.Home, action = { navigateTo(Routes.DASHBOARD) }))
        if (!isDiver) {
            add(DrawerItem("Planificador de Inmersiones", Icons.Default.Edit, action = { navigateTo(Routes.PLANNER) }))
        }
        add(DrawerItem(if (isDiver) "Mi Historial Realizado" else "Historial General", Icons.AutoMirrored.Filled.List, action = { navigateTo(Routes.HISTORY) }))
        if (!isDiver) {
            add(DrawerItem("Informes de Rendimiento", Icons.Default.Check, action = { navigateTo(Routes.REPORTS) }))
            add(DrawerItem("Alertas Hiperbáricas", Icons.Default.NotificationsActive, action = { navigateTo(Routes.ALERTS_PANEL) }))
        }
        if (activeUser?.role?.canManageHr() == true) {
            add(DrawerItem("Gestión RRHH y Prevención", Icons.Default.HealthAndSafety, action = { navigateTo(Routes.HR_MANAGEMENT) }))
        }
        add(DrawerItem(if (isDiver) "Mi Perfil de Buzo" else "Perfil y Configuración", Icons.Default.Person, action = { navigateTo(Routes.PROFILE) }))
    }

    // Asegurar que el drawer se cierre inmediatamente si se navega a una pantalla sin Scaffold principal (Login o Checklist)
    LaunchedEffect(isMainScaffoldActive) {
        if (!isMainScaffoldActive && drawerState.isOpen) {
            drawerState.close()
        }
    }

    ModalNavigationDrawer(
        drawerState     = drawerState,
        gesturesEnabled = isMainScaffoldActive,
        drawerContent   = {
            if (activeUser != null) {
                DashboardDrawer(
                    user               = activeUser,
                    drawerItems        = drawerItems,
                    isOfflineSimulated = isOfflineSimulated,
                    pendingSyncCount   = pendingSyncCount,
                    onItemClick        = { item ->
                        scope.launch { drawerState.close() }
                        item.action()
                    },
                    onLogout           = {
                        scope.launch { drawerState.close() }
                        doLogout()
                    }
                )
            }
        }
    ) {
        val view = LocalView.current
        if (!view.isInEditMode && isMainScaffoldActive) {
            SideEffect {
                val window = (view.context as? Activity)?.window ?: return@SideEffect
                // Dado que el TopAppBar institucional es azul marino oscuro tanto en modo claro (#0F3C78)
                // como en modo oscuro (#1E4685), los íconos de la barra de estado deben ser siempre blancos.
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
            }
        }

        Scaffold(
            topBar = {
                if (isMainScaffoldActive) {
                    val topBarBg = if (isDarkTheme) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.secondary
                    val topBarFg = if (isDarkTheme) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSecondary

                    TopAppBar(
                        title = {
                            Text(
                                text       = "AquaCheck",
                                fontWeight = FontWeight.ExtraBold,
                                color      = topBarFg
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(
                                    imageVector        = Icons.Default.Menu,
                                    contentDescription = "Abrir menú",
                                    tint               = topBarFg
                                )
                            }
                        },
                        actions = {
                            IconButton(onClick = onToggleTheme) {
                                Icon(
                                    imageVector        = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                    contentDescription = if (isDarkTheme) "Cambiar a Modo Sol" else "Cambiar a Modo Bodega",
                                    tint               = topBarFg
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor             = topBarBg,
                            titleContentColor          = topBarFg,
                            navigationIconContentColor = topBarFg,
                            actionIconContentColor     = topBarFg
                        )
                    )
                }
            },
            bottomBar = {
                if (isMainScaffoldActive) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        bottomNavItems.forEach { item ->
                            val isSelected = when (item.label) {
                                "Inicio"       -> currentRoute == Routes.DASHBOARD
                                "Planificador" -> currentRoute == Routes.PLANNER
                                "Historial"    -> currentRoute == Routes.HISTORY
                                "Informes"     -> currentRoute == Routes.REPORTS
                                "Perfil"       -> currentRoute == Routes.PROFILE
                                else           -> false
                            }

                            NavigationBarItem(
                                selected = isSelected,
                                onClick  = {
                                    if (!isSelected) {
                                        item.onSelect()
                                    }
                                },
                                icon     = {
                                    Icon(
                                        imageVector        = item.icon,
                                        contentDescription = item.label
                                    )
                                },
                                label    = { Text(item.label) },
                                colors   = NavigationBarItemDefaults.colors(
                                    selectedIconColor   = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor   = MaterialTheme.colorScheme.primary,
                                    indicatorColor      = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController    = navController,
                startDestination = Routes.LOGIN
            ) {
                // ── Login ────────────────────────────────────────────────────────────
                composable(Routes.LOGIN) {
                    LoginScreen(
                        authViewModel  = authViewModel,
                        onLoginSuccess = {
                            navController.navigate(Routes.DASHBOARD) {
                                popUpTo(Routes.LOGIN) { inclusive = true }
                            }
                        },
                        isDarkTheme    = isDarkTheme,
                        onToggleTheme  = onToggleTheme
                    )
                }

                // ── Dashboard ────────────────────────────────────────────────────────
                composable(Routes.DASHBOARD) {
                    val user = loggedInUser ?: return@composable
                    DashboardScreen(
                        repository                = repository,
                        loggedInUser              = user,
                        paddingValues             = innerPadding,
                        onNavigateToChecklist     = { planId, type ->
                            scope.launch { drawerState.close() }
                            navController.navigate(
                                Routes.checklistRoute(planId, type)
                            )
                        },
                        onNavigateToPostDive      = { planId ->
                            scope.launch { drawerState.close() }
                            navController.navigate(Routes.postDiveRoute(planId))
                        },
                        onNavigateToAlerts        = {
                            scope.launch { drawerState.close() }
                            navController.navigate(Routes.ALERTS_PANEL)
                        },
                        isOfflineSimulated        = isOfflineSimulated,
                        pendingSyncCount          = pendingSyncCount,
                        onToggleOfflineSimulation = {
                            scope.launch { syncManager.toggleOfflineSimulation() }
                        }
                    )
                }

                // ── Planificador (Ruta Protegida por RBAC) ───────────────────────────
                composable(Routes.PLANNER) {
                    val user = loggedInUser ?: return@composable
                    if (user.role.isDiver()) {
                        LaunchedEffect(Unit) {
                            navController.navigate(Routes.DASHBOARD) {
                                popUpTo(Routes.DASHBOARD) { inclusive = true }
                            }
                        }
                        return@composable
                    }

                    PlannerScreen(
                        repository            = repository,
                        paddingValues         = innerPadding,
                        onNavigateBack        = { navController.popBackStack() },
                        onNavigateToChecklist = { planId, type ->
                            scope.launch { drawerState.close() }
                            navController.navigate(
                                Routes.checklistRoute(planId, type)
                            )
                        }
                    )
                }

                // ── Historial (Acceso universal) ──────────────────────────────────────
                composable(Routes.HISTORY) {
                    val user = loggedInUser ?: return@composable
                    HistoryScreen(
                        repository    = repository,
                        loggedInUser  = user,
                        paddingValues = innerPadding
                    )
                }

                // ── Informes (Ruta Protegida por RBAC) ─────────────────────────────────
                composable(Routes.REPORTS) {
                    val user = loggedInUser ?: return@composable
                    if (user.role.isDiver()) {
                        LaunchedEffect(Unit) {
                            navController.navigate(Routes.DASHBOARD) {
                                popUpTo(Routes.DASHBOARD) { inclusive = true }
                            }
                        }
                        return@composable
                    }

                    ReportsScreen(
                        repository    = repository,
                        paddingValues = innerPadding
                    )
                }

                // ── Gestión RRHH y Prevención (Ruta Protegida por RBAC) ────────────────
                composable(Routes.HR_MANAGEMENT) {
                    val user = loggedInUser ?: return@composable
                    if (!user.role.canManageHr()) {
                        LaunchedEffect(Unit) {
                            navController.navigate(Routes.DASHBOARD) {
                                popUpTo(Routes.DASHBOARD) { inclusive = true }
                            }
                        }
                        return@composable
                    }

                    val hrViewModel: HrViewModel = viewModel(
                        factory = HrViewModel.Factory(repository)
                    )

                    HrManagementScreen(
                        hrViewModel    = hrViewModel,
                        onNavigateBack = { navController.popBackStack() },
                        isDarkTheme    = isDarkTheme,
                        onToggleTheme  = onToggleTheme
                    )
                }

                // ── Perfil (Acceso universal para todos los roles) ────────────────────
                composable(Routes.PROFILE) {
                    val user = loggedInUser ?: return@composable
                    ProfileScreen(
                        loggedInUser  = user,
                        onLogout      = doLogout,
                        paddingValues = innerPadding
                    )
                }

                // ── Panel de Alertas Hiperbáricas (Ruta Protegida por RBAC) ───────────
                composable(Routes.ALERTS_PANEL) {
                    val user = loggedInUser ?: return@composable
                    if (user.role.isDiver()) {
                        LaunchedEffect(Unit) {
                            navController.navigate(Routes.DASHBOARD) {
                                popUpTo(Routes.DASHBOARD) { inclusive = true }
                            }
                        }
                        return@composable
                    }

                    val alertsViewModel: AlertsPanelViewModel = viewModel(
                        factory = AlertsPanelViewModel.Factory(repository, user)
                    )

                    AlertsPanelScreen(
                        viewModel      = alertsViewModel,
                        onNavigateBack = { navController.popBackStack() },
                        isDarkTheme    = isDarkTheme,
                        onToggleTheme  = onToggleTheme
                    )
                }

                // ── Bitácora Post-Inmersión y Telemetría Census (Sprint 12) ──────────
                composable(
                    route     = Routes.POST_DIVE,
                    arguments = listOf(navArgument("planId") { type = NavType.IntType })
                ) { backStackEntry ->
                    val user = loggedInUser ?: return@composable
                    if (user.role.isDiver()) {
                        LaunchedEffect(Unit) {
                            navController.navigate(Routes.DASHBOARD) {
                                popUpTo(Routes.DASHBOARD) { inclusive = true }
                            }
                        }
                        return@composable
                    }

                    val planId = backStackEntry.arguments?.getInt("planId") ?: return@composable

                    val postDiveViewModel: PostDiveViewModel = viewModel(
                        factory = PostDiveViewModel.Factory(repository, planId, user)
                    )

                    PostDiveScreen(
                        viewModel      = postDiveViewModel,
                        onNavigateBack = { navController.popBackStack() },
                        onFinish       = {
                            navController.navigate(Routes.DASHBOARD) {
                                popUpTo(Routes.DASHBOARD) { inclusive = true }
                            }
                        },
                        isDarkTheme    = isDarkTheme,
                        onToggleTheme  = onToggleTheme
                    )
                }

                // ── Checklist (Ruta Protegida por RBAC) ───────────────────────────────
                composable(
                    route     = Routes.CHECKLIST,
                    arguments = listOf(
                        navArgument("planId") { type = NavType.IntType },
                        navArgument("type")   { type = NavType.StringType }
                    )
                ) { backStackEntry ->
                    val user = loggedInUser ?: return@composable
                    if (user.role.isDiver()) {
                        LaunchedEffect(Unit) {
                            navController.navigate(Routes.DASHBOARD) {
                                popUpTo(Routes.DASHBOARD) { inclusive = true }
                            }
                        }
                        return@composable
                    }

                    val planId    = backStackEntry.arguments?.getInt("planId") ?: return@composable
                    val typeStr   = backStackEntry.arguments?.getString("type") ?: "PRE"
                    val checkType = ChecklistType.valueOf(typeStr)

                    ChecklistScreen(
                        repository     = repository,
                        planId         = planId,
                        checklistType  = checkType,
                        loggedInUser   = user,
                        onNavigateBack = { navController.popBackStack() },
                        onFinish       = {
                            navController.navigate(Routes.DASHBOARD) {
                                popUpTo(Routes.DASHBOARD) { inclusive = true }
                            }
                        }
                    )
                }
            }
        }
    }
}

// ─── Modelos y Componentes de Navegación Global ──────────────────────────────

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

/**
 * Contenido del NavigationDrawer lateral con filtrado dinámico RBAC.
 * Muestra el nombre y rol del usuario activo, los accesos a secciones autorizadas
 * y el botón para cerrar sesión.
 *
 * @param onItemClick Callback invocado al presionar un [DrawerItem]. Ejecuta la acción asignada.
 */
@Composable
fun DashboardDrawer(
    user               : User,
    drawerItems        : List<DrawerItem>,
    isOfflineSimulated : Boolean = false,
    pendingSyncCount   : Int = 0,
    onItemClick        : (item: DrawerItem) -> Unit,
    onLogout           : () -> Unit
) {
    ModalDrawerSheet(drawerContainerColor = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(
                text       = "AquaCheck",
                style      = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color      = MaterialTheme.colorScheme.primary
            )
            Text(
                text  = "AquaChile",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        // Información del usuario activo
        Row(
            modifier          = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector        = Icons.Default.Person,
                contentDescription = null,
                tint               = MaterialTheme.colorScheme.primary,
                modifier           = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text       = user.name,
                    style      = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color      = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text  = user.role.displayName(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        Spacer(modifier = Modifier.height(8.dp))

        // Secciones del drawer filtradas según el rol (Regla 60-30-10: íconos inactivos en onSurfaceVariant)
        drawerItems.forEach { item ->
            NavigationDrawerItem(
                icon     = { Icon(item.icon, contentDescription = item.label) },
                label    = { Text(item.label) },
                selected = false,
                onClick  = { onItemClick(item) },
                colors   = NavigationDrawerItemDefaults.colors(
                    unselectedContainerColor = MaterialTheme.colorScheme.surface,
                    unselectedIconColor      = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor      = MaterialTheme.colorScheme.onSurfaceVariant,
                    selectedContainerColor   = MaterialTheme.colorScheme.primaryContainer,
                    selectedIconColor        = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor        = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Indicador de Estado de Conexión en Drawer
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            shape = RoundedCornerShape(8.dp),
            color = if (isOfflineSimulated) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isOfflineSimulated) Icons.Default.CloudOff else Icons.Default.CloudDone,
                    contentDescription = null,
                    tint = if (isOfflineSimulated) MaterialTheme.colorScheme.primary else MaterialTheme.aquaColors.success,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isOfflineSimulated) "Modo Alta Mar ($pendingSyncCount pend.)" else "En línea (AquaChile)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isOfflineSimulated) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        TextButton(
            onClick  = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Text(
                text       = "Cerrar sesión",
                color      = MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.Bold
            )
        }
    }
}



