package com.anouar.inverlab.presentation.asesor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anouar.inverlab.data.local.MovimientoDao
import com.google.ai.client.generativeai.GenerativeModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar

// Modelo para diferenciar quién habla en el chat
data class Mensaje(val texto: String, val esUsuario: Boolean)

class AsesorViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()

    // Tu API Key de Gemini
    private val apiKey = "AIzaSyBvh7hd651jEgsNjFxkJS6y28npRBLK4vU"

    // Lista de mensajes (Empieza con un saludo)
    private val _mensajes = MutableStateFlow<List<Mensaje>>(listOf(
        Mensaje("¡Hola! Soy Gemini, tu Asesor Financiero en InverLab. Analizo tus finanzas en tiempo real. ¿En qué puedo ayudarte?", false)
    ))
    val mensajes: StateFlow<List<Mensaje>> = _mensajes

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando

    fun enviarMensaje(textoUsuario: String, dao: MovimientoDao) {
        if (textoUsuario.isBlank()) return

        // 1. Añadimos el mensaje del usuario al chat
        _mensajes.value = _mensajes.value + Mensaje(textoUsuario, true)
        _cargando.value = true

        viewModelScope.launch {
            try {
                val uid = auth.currentUser?.uid

                var saldoTotal = 0.0
                var gastosEsteMes = 0.0

                // 2. Extraemos los datos reales de la BD si el usuario está logueado
                if (uid != null) {
                    val ingresos = dao.obtenerIngresosUsuario(uid).first()
                    val gastos = dao.obtenerGastosUsuario(uid).first()

                    val cal = Calendar.getInstance()
                    val mes = cal.get(Calendar.MONTH)
                    val anio = cal.get(Calendar.YEAR)

                    val gastosMes = gastos.filter {
                        val c = Calendar.getInstance().apply { timeInMillis = it.fecha }
                        c.get(Calendar.MONTH) == mes && c.get(Calendar.YEAR) == anio
                    }

                    val totalIngresos = ingresos.sumOf { it.importe }
                    val totalGastos = gastos.sumOf { it.importe }

                    saldoTotal = totalIngresos - totalGastos
                    gastosEsteMes = gastosMes.sumOf { it.importe }
                }

                // 3. Creamos el "Prompt Oculto" con Contexto para tu IA Gemini
                val promptContexto = """
                    Eres un asesor financiero experto integrado en la app InverLab. 
                    El usuario actual tiene un saldo de $saldoTotal €.
                    Durante este mes en curso, ha gastado un total de $gastosEsteMes €.
                    Responde a la siguiente consulta del usuario de forma concisa, útil y amable (máximo 3 frases cortas).
                    Ten en cuenta sus datos económicos si tienen sentido para la respuesta.
                    Consulta del usuario: "$textoUsuario"
                """.trimIndent()

                // 4. Llamada real a tu IA (Gemini-pro)
                val model = GenerativeModel(modelName = "gemini-pro", apiKey = apiKey)
                val response = model.generateContent(promptContexto)

                val textoRespuesta = response.text ?: "Lo siento, no he podido generar una respuesta."

                // 5. Añadimos la respuesta de Gemini a la pantalla
                _mensajes.value = _mensajes.value + Mensaje(textoRespuesta, false)

            } catch (e: Exception) {
                _mensajes.value = _mensajes.value + Mensaje("Error de conexión: ${e.localizedMessage}", false)
            } finally {
                _cargando.value = false
            }
        }
    }
}