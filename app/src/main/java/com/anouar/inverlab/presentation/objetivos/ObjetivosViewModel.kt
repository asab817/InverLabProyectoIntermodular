package com.anouar.inverlab.presentation.objetivos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anouar.inverlab.data.local.MovimientoDao
import com.anouar.inverlab.data.local.ObjetivoDao
import com.anouar.inverlab.domain.model.Gasto
import com.anouar.inverlab.domain.model.ObjetivoAhorro
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ObjetivosViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    private val _objetivos = MutableStateFlow<List<ObjetivoAhorro>>(emptyList())
    val objetivos: StateFlow<List<ObjetivoAhorro>> = _objetivos

    fun cargarObjetivos(dao: ObjetivoDao) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            dao.obtenerObjetivosUsuario(uid).collect { lista ->
                _objetivos.value = lista
            }
        }
    }

    fun insertarObjetivo(dao: ObjetivoDao, objetivo: ObjetivoAhorro) {
        viewModelScope.launch {
            dao.insertarObjetivo(objetivo)
        }
    }

    // ACTUALIZADO: Ahora también inserta el gasto en el historial
    fun aportarDinero(daoObjetivo: ObjetivoDao, daoMovimiento: MovimientoDao, objetivo: ObjetivoAhorro, cantidad: Double) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            // 1. Actualizamos la meta
            val nuevoTotal = objetivo.cantidad_actual + cantidad
            val objetivoActualizado = objetivo.copy(cantidad_actual = nuevoTotal)
            daoObjetivo.actualizarObjetivo(objetivoActualizado)

            // 2. Registramos el movimiento para que se descuente del banco
            val movimientoAhorro = Gasto(
                id_usuario = uid,
                importe = cantidad,
                categoria = "Ahorro: ${objetivo.nombre}",
                tipo = "Variable",
                descripcion = "Aportación a objetivo",
                fecha = System.currentTimeMillis()
            )
            daoMovimiento.insertarGasto(movimientoAhorro)
        }
    }
}