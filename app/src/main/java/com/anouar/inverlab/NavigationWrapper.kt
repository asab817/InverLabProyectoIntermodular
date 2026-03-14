package com.anouar.inverlab

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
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
import com.anouar.inverlab.presentation.deudas.DeudasScreen
import com.anouar.inverlab.presentation.deudas.DeudasViewModel
import com.anouar.inverlab.presentation.home.HomeScreen
import com.anouar.inverlab.presentation.home.HomeViewModel
import com.anouar.inverlab.presentation.login.LoginScreen
import com.anouar.inverlab.presentation.login.LoginViewModel
import com.anouar.inverlab.presentation.mercado.MercadoScreen
import com.anouar.inverlab.presentation.mercado.MercadoViewModel
import com.anouar.inverlab.presentation.movimientos.AddMovimientoScreen
import com.anouar.inverlab.presentation.movimientos.AddMovimientoViewModel
import com.anouar.inverlab.presentation.objetivos.ObjetivosScreen
import com.anouar.inverlab.presentation.objetivos.ObjetivosViewModel
import com.anouar.inverlab.presentation.register.RegisterScreen
import com.anouar.inverlab.presentation.register.RegisterViewModel
import com.anouar.inverlab.presentation.simulador.SimuladorScreen
import com.anouar.inverlab.presentation.simulador.SimuladorViewModel
import com.anouar.inverlab.presentation.splash.SplashScreen // <-- IMPORTANTE: Añadida la importación del Splash

// Clase que define las pestañas del menú inferior
sealed class BottomNavItem(val route: String, val title: String, val icon: ImageVector) {
    object Home : BottomNavItem("home", "Inicio", Icons.Default.Home)
    object Objetivos : BottomNavItem("objetivos", "Metas", Icons.Default.Star)
    object Deudas : BottomNavItem("deudas", "Deudas", Icons.Default.List)
    object Simulador : BottomNavItem("simulador", "Herramientas", Icons.Default.Build)
    object Mercado : BottomNavItem("mercado", "Bolsa", Icons.Default.Search)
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
    mercadoViewModel: MercadoViewModel
) {
    val navController = rememberNavController()

    // Esto nos dice en qué pantalla estamos en cada momento
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Lista de las pantallas que deben mostrar el menú inferior
    val items = listOf(
        BottomNavItem.Home,
        BottomNavItem.Objetivos,
        BottomNavItem.Deudas,
        BottomNavItem.Simulador,
        BottomNavItem.Mercado
    )
    val showBottomBar = currentRoute in items.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    items.forEach { item ->
                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = item.title) },
                            label = { Text(item.title) },
                            selected = currentRoute == item.route,
                            onClick = {
                                navController.navigate(item.route) {
                                    // Evitamos que se apilen las pantallas si el usuario hace muchos clics
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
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

        // AHORA EL START DESTINATION ES EL SPLASH
        NavHost(navController = navController, startDestination = "splash", modifier = Modifier.padding(innerPadding)) {

            // 1. PANTALLA DE CARGA INICIAL
            composable("splash") {
                SplashScreen(
                    onNavigateToHome = {
                        navController.navigate("home") {
                            popUpTo("splash") { inclusive = true }
                        }
                    },
                    onNavigateToLogin = {
                        navController.navigate("login") {
                            popUpTo("splash") { inclusive = true }
                        }
                    }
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
                AddMovimientoScreen(viewModel = addMovimientoViewModel, onNavigateBack = { navController.popBackStack() })
            }

            composable("objetivos") {
                ObjetivosScreen(viewModel = objetivosViewModel, onNavigateBack = { navController.popBackStack() })
            }

            composable("deudas") {
                DeudasScreen(viewModel = deudasViewModel, onNavigateBack = { navController.popBackStack() })
            }

            composable("simulador") {
                SimuladorScreen(viewModel = simuladorViewModel, onNavigateBack = { navController.popBackStack() })
            }

            composable("mercado") {
                MercadoScreen(viewModel = mercadoViewModel, onNavigateBack = { navController.popBackStack() })
            }
        }
    }
}