package com.anouar.inverlab.presentation.login

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class LoginViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _isLoginSuccess = MutableStateFlow(false)
    val isLoginSuccess: StateFlow<Boolean> = _isLoginSuccess

    fun iniciarSesion(email: String, contrasena: String) {
        _isLoading.value = true
        _error.value = null
        auth.signInWithEmailAndPassword(email, contrasena).addOnCompleteListener { task ->
            if (task.isSuccessful) { _isLoginSuccess.value = true }
            else { _error.value = "Correo o contraseña incorrectos" }
            _isLoading.value = false
        }
    }

    fun loginConGoogle(idToken: String) {
        _isLoading.value = true
        _error.value = null
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential).addOnCompleteListener { task ->
            if (task.isSuccessful) { _isLoginSuccess.value = true }
            else { _error.value = task.exception?.message ?: "Error de Firebase con Google" }
            _isLoading.value = false
        }
    }

    // NUEVA FUNCIÓN: Para que la pantalla nos chive por qué falla Google
    fun mostrarErrorPersonalizado(mensaje: String) {
        _error.value = mensaje
        _isLoading.value = false
    }
}