package com.example.aquacheck.view.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.aquacheck.model.local.entities.ChecklistType
import com.example.aquacheck.model.repository.AquaCheckRepository
import com.example.aquacheck.view.screens.ChecklistScreen
import com.example.aquacheck.view.screens.DashboardScreen
import com.example.aquacheck.view.screens.HistoryScreen
import com.example.aquacheck.view.screens.LoginScreen
import com.example.aquacheck.view.screens.PlannerScreen
import com.example.aquacheck.view.screens.ProfileScreen
import com.example.aquacheck.view.screens.ReportsScreen
import com.example.aquacheck.viewmodel.AuthViewModel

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
 * Contiene siete destinos:
 * - [Routes.LOGIN]: Selector de usuario.
 * - [Routes.DASHBOARD]: Panel principal con accesos a módulos.
 * - [Routes.PLANNER]: Planificador de inmersiones (lista + formulario).
 * - [Routes.HISTORY]: Historial de inmersiones finalizadas con filtros.
 * - [Routes.REPORTS]: Informes de rendimiento con métricas y rankings.
 * - [Routes.PROFILE]: Perfil del usuario activo con opción de cierre de sesión.
 * - [Routes.CHECKLIST]: Checklist digital Pre/Post de un plan específico.
 *
 * **Flujo de sesión**: LOGIN → DASHBOARD → Módulos → PROFILE → Logout → LOGIN.
 * El `popUpTo` inclusivo en el logout garantiza que el botón Atrás de Android
 * no pueda regresar a una pantalla autenticada tras cerrar sesión.
 *
 * El [AuthViewModel] se crea en este nivel para que Login y Dashboard compartan
 * la misma instancia de sesión. El resto de pantallas reciben [repository]
 * directamente y construyen sus propios ViewModels.
 *
 * @param repository La instancia del repositorio creada en [MainActivity].
 */
@Composable
fun AppNavigation(repository: AquaCheckRepository) {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModel.Factory(repository)
    )
    val loggedInUser by authViewModel.loggedInUser.collectAsState()

    /** Lambda de logout reutilizable: limpia sesión y regresa al Login sin back stack. */
    val doLogout: () -> Unit = {
        authViewModel.logout()
        navController.navigate(Routes.LOGIN) {
            // popUpTo con inclusive = true elimina TODO el back stack hasta el Login,
            // incluyendo el Dashboard. Así el botón Atrás físico cierra la app en lugar
            // de volver a una pantalla autenticada.
            popUpTo(0) { inclusive = true }
        }
    }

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
                onLogout               = doLogout,
                onNavigateToPlanner    = { navController.navigate(Routes.PLANNER) },
                onNavigateToHistory    = { navController.navigate(Routes.HISTORY) },
                onNavigateToReports    = { navController.navigate(Routes.REPORTS) },
                onNavigateToProfile    = { navController.navigate(Routes.PROFILE) },
                onNavigateToChecklist  = { planId ->
                    navController.navigate(
                        Routes.checklistRoute(planId, ChecklistType.PRE, user.id, user.id)
                    )
                }
            )
        }

        // ── Planificador ─────────────────────────────────────────────────────
        composable(Routes.PLANNER) {
            val user = loggedInUser ?: return@composable
            PlannerScreen(
                repository            = repository,
                onNavigateBack        = { navController.popBackStack() },
                onNavigateToChecklist = { planId ->
                    navController.navigate(
                        Routes.checklistRoute(planId, ChecklistType.PRE, user.id, user.id)
                    )
                }
            )
        }

        // ── Historial ────────────────────────────────────────────────────────
        composable(Routes.HISTORY) {
            val user = loggedInUser ?: return@composable
            HistoryScreen(
                repository   = repository,
                loggedInUser = user
            )
        }

        // ── Informes ─────────────────────────────────────────────────────────
        composable(Routes.REPORTS) {
            ReportsScreen(repository = repository)
        }

        // ── Perfil ───────────────────────────────────────────────────────────
        composable(Routes.PROFILE) {
            val user = loggedInUser ?: return@composable
            ProfileScreen(
                loggedInUser = user,
                onLogout     = doLogout
            )
        }

        // ── Checklist ────────────────────────────────────────────────────────
        composable(
            route     = Routes.CHECKLIST,
            arguments = listOf(
                navArgument("planId")       { type = NavType.IntType },
                navArgument("type")         { type = NavType.StringType },
                navArgument("supervisorId") { type = NavType.IntType },
                navArgument("diverId")      { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val planId       = backStackEntry.arguments?.getInt("planId")       ?: return@composable
            val typeStr      = backStackEntry.arguments?.getString("type")       ?: "PRE"
            val supervisorId = backStackEntry.arguments?.getInt("supervisorId") ?: return@composable
            val diverId      = backStackEntry.arguments?.getInt("diverId")       ?: return@composable
            val checkType    = ChecklistType.valueOf(typeStr)

            ChecklistScreen(
                repository    = repository,
                planId        = planId,
                checklistType = checkType,
                supervisorId  = supervisorId,
                diverId       = diverId,
                onFinish      = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.DASHBOARD) { inclusive = true }
                    }
                }
            )
        }
    }
}

