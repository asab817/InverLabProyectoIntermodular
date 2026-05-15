package com.anouar.inverlab

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import com.anouar.inverlab.presentation.asesor.AsesorViewModel // <-- IMPORTACIÓN DE LA IA
import com.anouar.inverlab.presentation.deudas.DeudasViewModel
import com.anouar.inverlab.presentation.home.HomeViewModel
import com.anouar.inverlab.presentation.login.LoginViewModel
import com.anouar.inverlab.presentation.mercado.MercadoViewModel
import com.anouar.inverlab.presentation.movimientos.AddMovimientoViewModel
import com.anouar.inverlab.presentation.objetivos.ObjetivosViewModel
import com.anouar.inverlab.presentation.register.RegisterViewModel
import com.anouar.inverlab.presentation.simulador.SimuladorViewModel

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Inicializamos todos los ViewModels de la app
            val loginViewModel: LoginViewModel = viewModel()
            val registerViewModel: RegisterViewModel = viewModel()
            val homeViewModel: HomeViewModel = viewModel()
            val addMovimientoViewModel: AddMovimientoViewModel = viewModel()
            val objetivosViewModel: ObjetivosViewModel = viewModel()
            val deudasViewModel: DeudasViewModel = viewModel()
            val simuladorViewModel: SimuladorViewModel = viewModel()
            val mercadoViewModel: MercadoViewModel = viewModel()

            // NUEVO: Inicializamos el ViewModel de la IA
            val asesorViewModel: AsesorViewModel = viewModel()

            // Lanzamos el enrutador principal pasándole los ViewModels
            NavigationWrapper(
                loginViewModel = loginViewModel,
                registerViewModel = registerViewModel,
                homeViewModel = homeViewModel,
                addMovimientoViewModel = addMovimientoViewModel,
                objetivosViewModel = objetivosViewModel,
                deudasViewModel = deudasViewModel,
                simuladorViewModel = simuladorViewModel,
                mercadoViewModel = mercadoViewModel,
                asesorViewModel = asesorViewModel // NUEVO: Se lo pasamos al enrutador
            )
        }
    }
}