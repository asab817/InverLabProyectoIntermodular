package com.anouar.inverlab.presentation.movimientos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anouar.inverlab.data.local.MovimientoDao
import com.anouar.inverlab.domain.model.Gasto
import com.anouar.inverlab.domain.model.Ingreso
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AddMovimientoViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    private val _guardadoExitoso = MutableStateFlow(false)
    val guardadoExitoso: StateFlow<Boolean> = _guardadoExitoso

    fun guardarMovimiento(
        dao: MovimientoDao,
        tipo: String,
        importeStr: String,
        categoria: String,
        descripcion: String
    ) {
        val uid = auth.currentUser?.uid ?: return
        val importe = importeStr.toDoubleOrNull() ?: 0.0

        if (importe <= 0.0) return

        viewModelScope.launch {
            if (tipo == "Ingreso") {
                dao.insertarIngreso(Ingreso(id_usuario = uid, importe = importe, categoria = categoria, descripcion = descripcion, fecha = System.currentTimeMillis()))
            } else {
                dao.insertarGasto(Gasto(id_usuario = uid, importe = importe, categoria = categoria, tipo = "Variable", descripcion = descripcion, fecha = System.currentTimeMillis()))
            }
            _guardadoExitoso.value = true
        }
    }

    fun resetEstado() {
        _guardadoExitoso.value = false
    }
}