package com.anouar.inverlab

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

import com.anouar.inverlab.presentation.asesor.AsesorScreen
import com.anouar.inverlab.presentation.asesor.AsesorViewModel
import com.anouar.inverlab.presentation.home.HomeScreen
import com.anouar.inverlab.presentation.home.HomeViewModel
import com.anouar.inverlab.presentation.login.LoginScreen
import com.anouar.inverlab.presentation.login.LoginViewModel
import com.anouar.inverlab.presentation.mercado.MercadoScreen
import com.anouar.inverlab.presentation.mercado.MercadoViewModel
import com.anouar.inverlab.presentation.movimientos.AddMovimientoScreen
import com.anouar.inverlab.presentation.movimientos.AddMovimientoViewModel
import com.anouar.inverlab.presentation.register.RegisterScreen
import com.anouar.inverlab.presentation.register.RegisterViewModel
import com.anouar.inverlab.presentation.simulador.SimuladorScreen
import com.anouar.inverlab.presentation.simulador.SimuladorViewModel
import com.anouar.inverlab.presentation.splash.SplashScreen
import com.anouar.inverlab.presentation.plan.PlanFinancieroScreen
import com.anouar.inverlab.presentation.ajustes.AjustesScreen
import com.anouar.inverlab.presentation.deudas.DeudasViewModel
import com.anouar.inverlab.presentation.objetivos.ObjetivosViewModel

sealed class BottomNavItem(val route: String, val title: String, val icon: ImageVector) {
    object Home : BottomNavItem("home", "Inicio", Icons.Default.Home)
    object Plan : BottomNavItem("plan", "Plan", Icons.Default.Star)
    object Simulador : BottomNavItem("simulador", "Simula", Icons.Default.Build)
    object Mercado : BottomNavItem("mercado", "Bolsa", Icons.Default.Search)
    object Asesor : BottomNavItem("asesor", "IA", Icons.Default.Face)
    object Ajustes : BottomNavItem("ajustes", "Ajustes", Icons.Default.Person)
}

@Composable
fun NavigationWrapper(
    loginViewModel: LoginViewModel,
    registerViewModel: RegisterViewModel,
    homeViewModel: HomeViewModel,
    addMovimientoViewModel: AddMovimientoViewModel,
    objetivosViewModel: ObjetivosViewModel,
    deudasViewModel: DeudasViewModel,
    simuladorViewModel: SimuladorViewModel,
    mercadoViewModel: MercadoViewModel,
    asesorViewModel: AsesorViewModel,
    isDarkMode: Boolean, // ¡AQUÍ ESTÁ EL PARÁMETRO QUE FALTABA!
    onToggleDarkMode: (Boolean) -> Unit // ¡Y AQUÍ EL OTRO!
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val items = listOf(
        BottomNavItem.Home,
        BottomNavItem.Plan,
        BottomNavItem.Simulador,
        BottomNavItem.Mercado,
        BottomNavItem.Asesor,
        BottomNavItem.Ajustes
    )
    val showBottomBar = currentRoute in items.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceVariant) {
                    items.forEach { item ->
                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = item.title) },
                            label = { Text(item.title, maxLines = 1, style = MaterialTheme.typography.labelSmall) },
                            selected = currentRoute == item.route,
                            alwaysShowLabel = false,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(navController = navController, startDestination = "splash", modifier = Modifier.padding(innerPadding)) {

            composable("splash") {
                SplashScreen(
                    onNavigateToHome = { navController.navigate("home") { popUpTo("splash") { inclusive = true } } },
                    onNavigateToLogin = { navController.navigate("login") { popUpTo("splash") { inclusive = true } } }
                )
            }

            composable("login") {
                LoginScreen(
                    viewModel = loginViewModel,
                    onNavigateToHome = { navController.navigate("home") { popUpTo("login") { inclusive = true } } },
                    onNavigateToRegister = { navController.navigate("register") }
                )
            }

            composable("register") {
                RegisterScreen(
                    viewModel = registerViewModel,
                    onNavigateToLogin = { navController.popBackStack() }
                )
            }

            composable("home") {
                HomeScreen(
                    viewModel = homeViewModel,
                    onSignOut = { navController.navigate("login") { popUpTo(0) } },
                    onNavigateToAdd = { navController.navigate("add_movimiento") }
                )
            }

            composable("add_movimiento") {
                AddMovimientoScreen(
                    viewModel = addMovimientoViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable("plan") {
                PlanFinancieroScreen(
                    objetivosViewModel = objetivosViewModel,
                    deudasViewModel = deudasViewModel
                )
            }

            composable("ajustes") {
                AjustesScreen(
                    viewModel = homeViewModel,
                    isDarkMode = isDarkMode, // Le pasamos el estado a la pantalla
                    onToggleDarkMode = onToggleDarkMode, // Le pasamos la función para cambiarlo
                    onSignOut = {
                        navController.navigate("login") { popUpTo(0) }
                    }
                )
            }

            composable("simulador") {
                SimuladorScreen(viewModel = simuladorViewModel, onNavigateBack = { navController.popBackStack() })
            }

            composable("mercado") {
                MercadoScreen(viewModel = mercadoViewModel)
            }

            composable("asesor") {
                AsesorScreen(
                    asesorViewModel = asesorViewModel,
                    homeViewModel = homeViewModel
                )
            }
        }
    }
}