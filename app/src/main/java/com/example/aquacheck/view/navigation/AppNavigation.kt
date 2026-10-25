package com.example.aquacheck.view.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.aquacheck.model.local.entities.ChecklistType
import com.example.aquacheck.model.local.entities.isDiver
import com.example.aquacheck.model.repository.AquaCheckRepository
import com.example.aquacheck.ui.theme.AquaNavy
import com.example.aquacheck.ui.theme.AquaOrange
import com.example.aquacheck.ui.theme.AquaSurface
import com.example.aquacheck.ui.theme.AquaSurfaceVariant
import com.example.aquacheck.view.screens.BottomNavItem
import com.example.aquacheck.view.screens.ChecklistScreen
import com.example.aquacheck.view.screens.DashboardDrawer
import com.example.aquacheck.view.screens.DashboardScreen
import com.example.aquacheck.view.screens.DrawerItem
import com.example.aquacheck.view.screens.HistoryScreen
import com.example.aquacheck.view.screens.LoginScreen
import com.example.aquacheck.view.screens.PlannerScreen
import com.example.aquacheck.view.screens.ProfileScreen
import com.example.aquacheck.view.screens.ReportsScreen
import com.example.aquacheck.viewmodel.AuthViewModel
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

    /**
     * Perfil del usuario activo: datos de contacto, rol y acción de cerrar sesión.
     * No requiere argumentos porque el usuario ya está disponible en [AppNavigation].
     */
    const val PROFILE     = "profile"

    /**
     * Checklist digital. Recibe múltiples argumentos:
     * - `planId`: Id del plan a chequear.
     * - `type`: Tipo de chequeo ("PRE" o "POST").
     * - `supervisorId`: Id del Supervisor firmante.
     * - `diverId`: Id del Buzo inspeccionado.
     */
    const val CHECKLIST   = "checklist/{planId}/{type}/{supervisorId}/{diverId}"

    /**
     * Construye la ruta de Checklist con sus argumentos resueltos.
     * Se usa en los llamados a [androidx.navigation.NavController.navigate].
     */
    fun checklistRoute(planId: Int, type: ChecklistType, supervisorId: Int, diverId: Int) =
        "checklist/$planId/${type.name}/$supervisorId/$diverId"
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
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(repository: AquaCheckRepository) {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModel.Factory(repository)
    )
    val loggedInUser by authViewModel.loggedInUser.collectAsState()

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

    // El Scaffold principal solo se visualiza cuando el usuario está autenticado y no está en el login ni en checklist
    val isMainScaffoldActive = loggedInUser != null &&
            currentRoute != null &&
            currentRoute != Routes.LOGIN &&
            currentRoute?.startsWith("checklist") != true

    val activeUser = loggedInUser

    // ─── Ítems de la barra de navegación inferior (BottomNav) filtrados por RBAC ────
    val bottomNavItems = if (activeUser?.role?.isDiver() == true) {
        listOf(
            BottomNavItem("Inicio", Icons.Default.Home, isHome = true, onSelect = {
                navController.navigate(Routes.DASHBOARD) {
                    popUpTo(Routes.DASHBOARD) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }),
            BottomNavItem("Historial", Icons.Default.List, onSelect = {
                navController.navigate(Routes.HISTORY) {
                    popUpTo(Routes.DASHBOARD) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }),
            BottomNavItem("Perfil", Icons.Default.Person, onSelect = {
                navController.navigate(Routes.PROFILE) {
                    popUpTo(Routes.DASHBOARD) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            })
        )
    } else {
        listOf(
            BottomNavItem("Inicio", Icons.Default.Home, isHome = true, onSelect = {
                navController.navigate(Routes.DASHBOARD) {
                    popUpTo(Routes.DASHBOARD) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }),
            BottomNavItem("Planificador", Icons.Default.Edit, onSelect = {
                navController.navigate(Routes.PLANNER) {
                    popUpTo(Routes.DASHBOARD) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }),
            BottomNavItem("Historial", Icons.Default.List, onSelect = {
                navController.navigate(Routes.HISTORY) {
                    popUpTo(Routes.DASHBOARD) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }),
            BottomNavItem("Informes", Icons.Default.Check, onSelect = {
                navController.navigate(Routes.REPORTS) {
                    popUpTo(Routes.DASHBOARD) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }),
            BottomNavItem("Perfil", Icons.Default.Person, onSelect = {
                navController.navigate(Routes.PROFILE) {
                    popUpTo(Routes.DASHBOARD) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            })
        )
    }

    // ─── Ítems del menú lateral (NavigationDrawer) filtrados por RBAC ────────
    val drawerItems = if (activeUser?.role?.isDiver() == true) {
        listOf(
            DrawerItem("Dashboard / Mi Turno", Icons.Default.Home, action = {
                navController.navigate(Routes.DASHBOARD) {
                    popUpTo(Routes.DASHBOARD) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }),
            DrawerItem("Mi Historial Realizado", Icons.Default.List, action = {
                navController.navigate(Routes.HISTORY) {
                    popUpTo(Routes.DASHBOARD) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }),
            DrawerItem("Mi Perfil de Buzo", Icons.Default.Person, action = {
                navController.navigate(Routes.PROFILE) {
                    popUpTo(Routes.DASHBOARD) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            })
        )
    } else {
        listOf(
            DrawerItem("Dashboard / Inicio", Icons.Default.Home, action = {
                navController.navigate(Routes.DASHBOARD) {
                    popUpTo(Routes.DASHBOARD) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }),
            DrawerItem("Planificador de Inmersiones", Icons.Default.Edit, action = {
                navController.navigate(Routes.PLANNER) {
                    popUpTo(Routes.DASHBOARD) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }),
            DrawerItem("Historial General", Icons.Default.List, action = {
                navController.navigate(Routes.HISTORY) {
                    popUpTo(Routes.DASHBOARD) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }),
            DrawerItem("Informes de Rendimiento", Icons.Default.Check, action = {
                navController.navigate(Routes.REPORTS) {
                    popUpTo(Routes.DASHBOARD) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }),
            DrawerItem("Perfil y Configuración", Icons.Default.Person, action = {
                navController.navigate(Routes.PROFILE) {
                    popUpTo(Routes.DASHBOARD) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            })
        )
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
                    user        = activeUser,
                    drawerItems = drawerItems,
                    onItemClick = { item ->
                        scope.launch { drawerState.close() }
                        item.action()
                    },
                    onLogout    = {
                        scope.launch { drawerState.close() }
                        doLogout()
                    }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                if (isMainScaffoldActive) {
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
                }
            },
            bottomBar = {
                if (isMainScaffoldActive) {
                    NavigationBar(containerColor = AquaSurface) {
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
                        }
                    )
                }

                // ── Dashboard ────────────────────────────────────────────────────────
                composable(Routes.DASHBOARD) {
                    val user = loggedInUser ?: return@composable
                    DashboardScreen(
                        repository             = repository,
                        loggedInUser           = user,
                        paddingValues          = innerPadding,
                        onLogout               = doLogout,
                        onNavigateToPlanner    = { navController.navigate(Routes.PLANNER) },
                        onNavigateToHistory    = { navController.navigate(Routes.HISTORY) },
                        onNavigateToReports    = { navController.navigate(Routes.REPORTS) },
                        onNavigateToProfile    = { navController.navigate(Routes.PROFILE) },
                        onNavigateToChecklist  = { planId, type ->
                            scope.launch { drawerState.close() }
                            navController.navigate(
                                Routes.checklistRoute(planId, type, user.id, user.id)
                            )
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
                                Routes.checklistRoute(planId, type, user.id, user.id)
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

                // ── Perfil (Acceso universal para todos los roles) ────────────────────
                composable(Routes.PROFILE) {
                    val user = loggedInUser ?: return@composable
                    ProfileScreen(
                        loggedInUser  = user,
                        onLogout      = doLogout,
                        paddingValues = innerPadding
                    )
                }

                // ── Checklist (Ruta Protegida por RBAC) ───────────────────────────────
                composable(
                    route     = Routes.CHECKLIST,
                    arguments = listOf(
                        navArgument("planId")       { type = NavType.IntType },
                        navArgument("type")         { type = NavType.StringType },
                        navArgument("supervisorId") { type = NavType.IntType },
                        navArgument("diverId")      { type = NavType.IntType }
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

                    val planId       = backStackEntry.arguments?.getInt("planId")       ?: return@composable
                    val typeStr      = backStackEntry.arguments?.getString("type")       ?: "PRE"
                    val supervisorId = backStackEntry.arguments?.getInt("supervisorId") ?: return@composable
                    val diverId      = backStackEntry.arguments?.getInt("diverId")       ?: return@composable
                    val checkType    = ChecklistType.valueOf(typeStr)

                    ChecklistScreen(
                        repository     = repository,
                        planId         = planId,
                        checklistType  = checkType,
                        supervisorId   = supervisorId,
                        diverId        = diverId,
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


