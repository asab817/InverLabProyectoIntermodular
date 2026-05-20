package com.anouar.inverlab.presentation.objetivos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anouar.inverlab.data.local.ObjetivoDao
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
        // Sacamos el ID del usuario logueado en Firebase
        val uid = auth.currentUser?.uid ?: return

        viewModelScope.launch {
            // Llamamos a tu función real del DAO y le pasamos el uid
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
}