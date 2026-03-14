package com.anouar.inverlab.presentation.deudas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anouar.inverlab.data.local.DeudaDao
import com.anouar.inverlab.domain.model.Deuda
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class DeudasViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    // Lista de deudas para mostrar en pantalla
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

    fun guardarDeuda(dao: DeudaDao, nombre: String, cantidadTotalStr: String) {
        val uid = auth.currentUser?.uid ?: return
        val cantidadTotal = cantidadTotalStr.toDoubleOrNull() ?: 0.0

        if (nombre.isBlank() || cantidadTotal <= 0.0) return

        viewModelScope.launch {
            val nuevaDeuda = Deuda(
                id_usuario = uid,
                nombre = nombre,
                cantidad_total = cantidadTotal,
                cantidad_pagada = 0.0 // Al registrarla, aún no hemos pagado nada
            )
            dao.insertarDeuda(nuevaDeuda)
        }
    }
}