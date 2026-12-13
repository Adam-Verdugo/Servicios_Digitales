package com.example.dsy1105_005d.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.dsy1105_005d.data.local.AppDatabase
import com.example.dsy1105_005d.data.repository.AuthRepository
import com.example.dsy1105_005d.data.repository.SolicitudRepository
import com.example.dsy1105_005d.data.repository.UserRepository
import com.example.dsy1105_005d.ui.dashboard.DashboardScreen
import com.example.dsy1105_005d.ui.dashboard.DashboardViewModel
import com.example.dsy1105_005d.ui.login.AuthViewModel
import com.example.dsy1105_005d.ui.login.HomeScreen
import com.example.dsy1105_005d.ui.login.RegisterScreen
import com.example.dsy1105_005d.ui.solicitudes.SolicitudDetailScreen
import com.example.dsy1105_005d.ui.solicitudes.SolicitudFormScreen
import com.example.dsy1105_005d.ui.solicitudes.SolicitudesScreen
import com.example.dsy1105_005d.ui.solicitudes.SolicitudesViewModel
import com.example.dsy1105_005d.ui.users.UsersManagementScreen
import com.example.dsy1105_005d.ui.users.UsersViewModel
import androidx.compose.ui.platform.LocalContext
import com.example.dsy1105_005d.data.model.UserRole

/**
 * Grafo de navegación principal para la aplicación de Gestión y Seguimiento de Solicitudes (Caso DSY1105).
 */
@Composable
fun AppNav(
    authViewModel: AuthViewModel = viewModel()
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val authState by authViewModel.uiState.collectAsState()
    val currentRole = authState.role ?: UserRole.COORDINADOR
    val currentUsername = authState.username

    val database = AppDatabase.getDatabase(context)
    val solicitudRepository = SolicitudRepository(
        solicitudDao = database.solicitudDao(),
        comentarioDao = database.comentarioDao(),
        categoriaDao = database.categoriaDao()
    )

    val authRepository = AuthRepository(database.userDao())
    val configuredAuthViewModel: AuthViewModel = viewModel(
        factory = AuthViewModel.Factory(authRepository)
    )

    val userRepository = UserRepository(database.userDao())
    val usersViewModel: UsersViewModel = viewModel(
        factory = UsersViewModel.Factory(userRepository)
    )

    val solicitudesViewModel: SolicitudesViewModel = viewModel(
        factory = SolicitudesViewModel.Factory(solicitudRepository)
    )
    val dashboardViewModel: DashboardViewModel = viewModel(
        factory = DashboardViewModel.Factory(solicitudRepository)
    )

    NavHost(navController = navController, startDestination = "login") {

        // ── Login ──
        composable("login") {
            HomeScreen(navController = navController, vm = configuredAuthViewModel)
        }

        // ── Registro de Nueva Cuenta Cliente ──
        composable("register") {
            RegisterScreen(
                viewModel = configuredAuthViewModel,
                onBackToLogin = { navController.popBackStack() },
                onRegisterSuccess = { navController.popBackStack() }
            )
        }

        // ── Dashboard ──
        composable(
            route = "muestraDatos/{username}",
            arguments = listOf(navArgument("username") { type = NavType.StringType })
        ) { backStackEntry ->
            val usernameArg = backStackEntry.arguments?.getString("username") ?: currentUsername
            DashboardScreen(
                viewModel = dashboardViewModel,
                currentUserRole = currentRole,
                currentUsername = usernameArg,
                onNavigateToSolicitudes = { filtro -> navController.navigate("solicitudes?filtro=$filtro") },
                onNavigateToNuevaSolicitud = { navController.navigate("nuevaSolicitud") },
                onNavigateToUsers = { navController.navigate("usersManagement") },
                onSolicitudClick = { id -> navController.navigate("solicitudDetail/$id") },
                onLogout = {
                    navController.navigate("login") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        // ── Gestión de Usuarios / Perfiles (Solo Admin/Coordinador) ──
        composable("usersManagement") {
            if (currentRole == UserRole.COORDINADOR) {
                UsersManagementScreen(
                    viewModel = usersViewModel,
                    onBack = { navController.popBackStack() }
                )
            } else {
                LaunchedEffect(Unit) {
                    navController.popBackStack()
                }
            }
        }

        // ── Listado de Solicitudes con filtro opcional ──
        composable(
            route = "solicitudes?filtro={filtro}",
            arguments = listOf(navArgument("filtro") {
                type = NavType.StringType
                defaultValue = "Todas"
            })
        ) { backStackEntry ->
            val filtro = backStackEntry.arguments?.getString("filtro") ?: "Todas"
            SolicitudesScreen(
                viewModel = solicitudesViewModel,
                initialFiltro = filtro,
                currentUserRole = currentRole,
                currentUsername = currentUsername,
                onNavigateToNueva = { navController.navigate("nuevaSolicitud") },
                onSolicitudClick = { id -> navController.navigate("solicitudDetail/$id") },
                onNavigateToDashboard = { navController.popBackStack() }
            )
        }

        // ── Formulario Nueva Solicitud ──
        composable("nuevaSolicitud") {
            SolicitudFormScreen(
                viewModel = solicitudesViewModel,
                currentUsername = currentUsername,
                onBack = { navController.popBackStack() },
                onNavigateToDashboard = { navController.popBackStack() },
                onSuccess = { _ ->
                    navController.popBackStack()
                }
            )
        }

        // ── Detalle y Seguimiento de Solicitud ──
        composable(
            route = "solicitudDetail/{solicitudId}",
            arguments = listOf(navArgument("solicitudId") { type = NavType.LongType })
        ) { backStackEntry ->
            val solicitudId = backStackEntry.arguments?.getLong("solicitudId") ?: 0L
            SolicitudDetailScreen(
                viewModel = solicitudesViewModel,
                solicitudId = solicitudId,
                currentUserRole = currentRole,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
