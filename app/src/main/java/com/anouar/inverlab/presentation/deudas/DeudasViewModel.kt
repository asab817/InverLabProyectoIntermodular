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

    private val _deudas = MutableStateFlow<List<Deuda>>(emptyList())
    val deudas: StateFlow<List<Deuda>> = _deudas

    fun cargarDeudas(dao: DeudaDao) {
        // Sacamos el ID del usuario logueado en Firebase
        val uid = auth.currentUser?.uid ?: return

        viewModelScope.launch {
            // Llamamos a tu función real del DAO y le pasamos el uid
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
}