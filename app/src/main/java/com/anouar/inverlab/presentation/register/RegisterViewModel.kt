package com.anouar.inverlab.presentation.register

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class RegisterViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _isRegisterSuccess = MutableStateFlow(false)
    val isRegisterSuccess: StateFlow<Boolean> = _isRegisterSuccess

    fun registrarUsuario(nombre: String, email: String, contrasena: String) {
        _isLoading.value = true
        _error.value = null

        auth.createUserWithEmailAndPassword(email, contrasena)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    val profileUpdates = UserProfileChangeRequest.Builder()
                        .setDisplayName(nombre)
                        .build()
                    user?.updateProfile(profileUpdates)?.addOnCompleteListener {
                        _isRegisterSuccess.value = true
                        _isLoading.value = false
                    }
                } else {
                    _error.value = task.exception?.message ?: "Error al crear cuenta"
                    _isLoading.value = false
                }
            }
    }

    fun loginConGoogle(idToken: String) {
        _isLoading.value = true
        _error.value = null
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                _isRegisterSuccess.value = true
            } else {
                _error.value = task.exception?.message
            }
            _isLoading.value = false
        }
    }
}