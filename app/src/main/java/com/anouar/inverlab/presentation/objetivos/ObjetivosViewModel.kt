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

    // Lista de objetivos que se mostrará en la pantalla
    private val _objetivos = MutableStateFlow<List<ObjetivoAhorro>>(emptyList())
    val objetivos: StateFlow<List<ObjetivoAhorro>> = _objetivos

    // Carga los objetivos de la base de datos en tiempo real
    fun cargarObjetivos(dao: ObjetivoDao) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            dao.obtenerObjetivosUsuario(uid).collect { lista ->
                _objetivos.value = lista
            }
        }
    }

    // Guarda un nuevo objetivo en la base de datos
    fun guardarObjetivo(dao: ObjetivoDao, nombre: String, cantidadTotalStr: String) {
        val uid = auth.currentUser?.uid ?: return
        val cantidadTotal = cantidadTotalStr.toDoubleOrNull() ?: 0.0

        if (nombre.isBlank() || cantidadTotal <= 0.0) return

        viewModelScope.launch {
            val nuevoObjetivo = ObjetivoAhorro(
                id_usuario = uid,
                nombre = nombre,
                cantidad_objetivo = cantidadTotal,
                cantidad_actual = 0.0 // Todo objetivo empieza en 0€
            )
            dao.insertarObjetivo(nuevoObjetivo)
        }
    }
}