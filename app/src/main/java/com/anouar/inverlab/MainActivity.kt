package com.anouar.inverlab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.*
import com.anouar.inverlab.presentation.asesor.AsesorViewModel
import com.anouar.inverlab.presentation.deudas.DeudasViewModel
import com.anouar.inverlab.presentation.home.HomeViewModel
import com.anouar.inverlab.presentation.login.LoginViewModel
import com.anouar.inverlab.presentation.mercado.MercadoViewModel
import com.anouar.inverlab.presentation.movimientos.AddMovimientoViewModel
import com.anouar.inverlab.presentation.objetivos.ObjetivosViewModel
import com.anouar.inverlab.presentation.register.RegisterViewModel
import com.anouar.inverlab.presentation.simulador.SimuladorViewModel
import com.anouar.inverlab.ui.theme.InverLabTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val loginViewModel by viewModels<LoginViewModel>()
        val registerViewModel by viewModels<RegisterViewModel>()
        val homeViewModel by viewModels<HomeViewModel>()
        val addMovimientoViewModel by viewModels<AddMovimientoViewModel>()
        val objetivosViewModel by viewModels<ObjetivosViewModel>()
        val deudasViewModel by viewModels<DeudasViewModel>()
        val simuladorViewModel by viewModels<SimuladorViewModel>()
        val mercadoViewModel by viewModels<MercadoViewModel>()
        val asesorViewModel by viewModels<AsesorViewModel>()

        setContent {
            // ESTADO GLOBAL DEL MODO OSCURO
            var isDarkMode by remember { mutableStateOf(false) }

            InverLabTheme(darkTheme = isDarkMode) {
                NavigationWrapper(
                    loginViewModel = loginViewModel,
                    registerViewModel = registerViewModel,
                    homeViewModel = homeViewModel,
                    addMovimientoViewModel = addMovimientoViewModel,
                    objetivosViewModel = objetivosViewModel,
                    deudasViewModel = deudasViewModel,
                    simuladorViewModel = simuladorViewModel,
                    mercadoViewModel = mercadoViewModel,
                    asesorViewModel = asesorViewModel,
                    isDarkMode = isDarkMode, // Pasamos el estado
                    onToggleDarkMode = { isDarkMode = it } // Función para cambiarlo
                )
            }
        }
    }
}