package com.anouar.inverlab.presentation.asesor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AsesorViewModel : ViewModel() {
    private val _respuesta = MutableStateFlow<String?>(null)
    val respuesta: StateFlow<String?> = _respuesta
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    // PEGA TU CLAVE AQUÍ (AIzaSy...)
    private val apiKey = "AIzaSyBvh7hd651jEgsNjFxkJS6y28npRBLK4vU"

    fun enviarPregunta(pregunta: String, saldo: Double) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val model = GenerativeModel(modelName = "gemini-pro", apiKey = apiKey)
                val response = model.generateContent("Eres asesor de InverLab. Mi saldo es $saldo€. $pregunta")
                _respuesta.value = response.text
            } catch (e: Exception) {
                _respuesta.value = "Error: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}