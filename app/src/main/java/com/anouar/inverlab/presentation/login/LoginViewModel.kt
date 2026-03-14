package com.anouar.inverlab.presentation.login

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

// Definimos los posibles estados de nuestra pantalla
sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    object Success : LoginState()
    data class Error(val message: String) : LoginState()
}

class LoginViewModel : ViewModel() {

    // Instancia de Firebase Auth
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    // Estado observable para que Compose reaccione a los cambios
    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState: StateFlow<LoginState> = _loginState

    // Función para iniciar sesión
    fun login(email: String, contrasena: String) {
        if (email.isBlank() || contrasena.isBlank()) {
            _loginState.value = LoginState.Error("Por favor, rellena todos los campos.")
            return
        }

        _loginState.value = LoginState.Loading

        auth.signInWithEmailAndPassword(email, contrasena)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    _loginState.value = LoginState.Success
                } else {
                    _loginState.value = LoginState.Error(task.exception?.message ?: "Error al iniciar sesión")
                }
            }
    }

    // Función para registrar un usuario nuevo
    fun register(email: String, contrasena: String) {
        if (email.isBlank() || contrasena.isBlank()) {
            _loginState.value = LoginState.Error("Por favor, rellena todos los campos.")
            return
        }

        _loginState.value = LoginState.Loading

        auth.createUserWithEmailAndPassword(email, contrasena)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    _loginState.value = LoginState.Success
                    // Nota: Más adelante, aquí guardaremos el usuario en nuestra base de datos Room local
                } else {
                    _loginState.value = LoginState.Error(task.exception?.message ?: "Error al registrar usuario")
                }
            }
    }
}