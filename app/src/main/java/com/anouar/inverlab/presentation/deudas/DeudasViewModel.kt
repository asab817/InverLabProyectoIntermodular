package com.anouar.inverlab.presentation.deudas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anouar.inverlab.data.local.DeudaDao
import com.anouar.inverlab.data.local.MovimientoDao
import com.anouar.inverlab.domain.model.Deuda
import com.anouar.inverlab.domain.model.Gasto
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class DeudasViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    private val _deudas = MutableStateFlow<List<Deuda>>(emptyList())
    val deudas: StateFlow<List<Deuda>> = _deudas

    fun cargarDeudas(dao: DeudaDao) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            dao.obtenerDeudasUsuario(uid).collect { lista ->
                _deudas.value = lista
            }
        }
    }

    fun insertarDeuda(dao: DeudaDao, deuda: Deuda) {
        viewModelScope.launch {
            dao.insertarDeuda(deuda)
        }
    }

    // ACTUALIZADO: Ahora inserta el pago como gasto
    fun pagarDeuda(daoDeuda: DeudaDao, daoMovimiento: MovimientoDao, deuda: Deuda, cantidad: Double) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            val nuevoPagado = deuda.cantidad_pagada + cantidad

            // Limitamos para no pasarnos del 100% de la deuda
            val pagadoFinal = if (nuevoPagado > deuda.cantidad_total) deuda.cantidad_total else nuevoPagado
            val cantidadRealPagada = pagadoFinal - deuda.cantidad_pagada // Dinero real que sale del banco

            // 1. Actualizamos la deuda
            val deudaActualizada = deuda.copy(cantidad_pagada = pagadoFinal)
            daoDeuda.actualizarDeuda(deudaActualizada)

            // 2. Registramos el movimiento (si de verdad hemos pagado algo)
            if (cantidadRealPagada > 0) {
                val pagoDeuda = Gasto(
                    id_usuario = uid,
                    importe = cantidadRealPagada,
                    categoria = "Deuda: ${deuda.nombre}",
                    tipo = "Fijo",
                    descripcion = "Amortización de deuda",
                    fecha = System.currentTimeMillis()
                )
                daoMovimiento.insertarGasto(pagoDeuda)
            }
        }
    }
}