package com.anouar.inverlab.presentation.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anouar.inverlab.data.local.UsuarioDao
import com.anouar.inverlab.domain.model.Usuario
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class RegisterState {
    object Idle : RegisterState()
    object Loading : RegisterState()
    object Success : RegisterState()
    data class Error(val message: String) : RegisterState()
}

class RegisterViewModel : ViewModel() {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    private val _registerState = MutableStateFlow<RegisterState>(RegisterState.Idle)
    val registerState: StateFlow<RegisterState> = _registerState

    // AÑADIMOS EL NOMBRE Y EL DAO A LA FUNCIÓN
    fun register(email: String, contrasena: String, nombre: String, dao: UsuarioDao) {
        if (email.isBlank() || contrasena.isBlank() || nombre.isBlank()) {
            _registerState.value = RegisterState.Error("Por favor, rellena todos los campos.")
            return
        }
        if (contrasena.length < 6) {
            _registerState.value = RegisterState.Error("La contraseña debe tener al menos 6 caracteres.")
            return
        }

        _registerState.value = RegisterState.Loading

        // 1. Creamos el usuario en Firebase
        auth.createUserWithEmailAndPassword(email, contrasena)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val firebaseUser = task.result?.user
                    if (firebaseUser != null) {
                        // 2. Si Firebase va bien, creamos nuestro objeto Usuario para Room
                        val nuevoUsuario = Usuario(
                            id_usuario = firebaseUser.uid, // Usamos el ID seguro de Firebase
                            email = email,
                            nombre = nombre
                            // fecha y moneda ya tienen valores por defecto en el modelo
                        )

                        // 3. Lo guardamos en la base de datos local usando Corrutinas
                        viewModelScope.launch {
                            try {
                                dao.insertarUsuario(nuevoUsuario)
                                _registerState.value = RegisterState.Success
                            } catch (e: Exception) {
                                _registerState.value = RegisterState.Error("Error al guardar en base de datos local: ${e.message}")
                            }
                        }
                    }
                } else {
                    _registerState.value = RegisterState.Error(task.exception?.message ?: "Error al registrar")
                }
            }
    }

    fun resetState() {
        _registerState.value = RegisterState.Idle
    }
}