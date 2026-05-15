package com.anouar.inverlab.presentation.mercado

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anouar.inverlab.data.remote.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class AccionUI(
    val simbolo: String,
    val nombre: String,
    val precio: Double,
    val variacion: Double,
    val porcentaje: Double
)

class MercadoViewModel : ViewModel() {

    private val _acciones = MutableStateFlow<List<AccionUI>>(emptyList())
    val acciones: StateFlow<List<AccionUI>> = _acciones

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    // Símbolos de las empresas que vamos a buscar
    private val simbolos = listOf(
        Pair("AAPL", "Apple Inc."),
        Pair("MSFT", "Microsoft Corp."),
        Pair("TSLA", "Tesla Inc."),
        Pair("AMZN", "Amazon.com Inc."),
        Pair("GOOGL", "Alphabet Inc.")
    )

    // API KEY gratuita de prueba (si falla, puedes crearte una gratis en finnhub.io)
    private val API_KEY = "d6oqfi9r01qmqugbvghgd6oqfi9r01qmqugbvgi0"

    init {
        cargarBolsa()
    }

    fun cargarBolsa() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val listaActualizada = mutableListOf<AccionUI>()
                for (item in simbolos) {
                    val response = RetrofitClient.apiService.getQuote(item.first, API_KEY)
                    // Solo añadimos si el precio es mayor que 0 (por si la API falla en alguno)
                    if (response.c > 0) {
                        listaActualizada.add(
                            AccionUI(
                                simbolo = item.first,
                                nombre = item.second,
                                precio = response.c,
                                variacion = response.d,
                                porcentaje = response.dp
                            )
                        )
                    }
                }
                _acciones.value = listaActualizada
            } catch (e: Exception) {
                _error.value = "Error técnico: ${e.message}"
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }
}