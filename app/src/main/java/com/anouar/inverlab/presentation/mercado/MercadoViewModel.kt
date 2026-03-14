package com.anouar.inverlab.presentation.mercado

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anouar.inverlab.data.remote.FinnhubQuote
import com.anouar.inverlab.data.remote.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class MercadoState {
    object Idle : MercadoState()
    object Loading : MercadoState()
    data class Success(val quote: FinnhubQuote, val symbol: String) : MercadoState()
    data class Error(val message: String) : MercadoState()
}

data class Empresa(val nombre: String, val simbolo: String, val sector: String)

class MercadoViewModel : ViewModel() {

    private val _mercadoState = MutableStateFlow<MercadoState>(MercadoState.Idle)
    val mercadoState: StateFlow<MercadoState> = _mercadoState

    // LA LISTA GIGANTE PARA TU PANTALLA
    val empresasPopulares = listOf(
        // TECNOLOGÍA
        Empresa("Apple Inc.", "AAPL", "Tecnología"),
        Empresa("Microsoft Corp.", "MSFT", "Tecnología"),
        Empresa("NVIDIA Corp.", "NVDA", "Tecnología"),
        Empresa("Alphabet (Google)", "GOOGL", "Tecnología"),
        Empresa("Amazon.com", "AMZN", "Tecnología"),
        Empresa("Meta Platforms (Facebook)", "META", "Tecnología"),
        Empresa("Intel Corp.", "INTC", "Tecnología"),
        Empresa("AMD", "AMD", "Tecnología"),

        // FINANZAS Y CRIPTOMINEROS
        Empresa("Visa Inc.", "V", "Finanzas"),
        Empresa("Mastercard", "MA", "Finanzas"),
        Empresa("JPMorgan Chase", "JPM", "Finanzas"),
        Empresa("Coinbase Global", "COIN", "Finanzas"),

        // AUTOMOCIÓN Y ENERGÍA
        Empresa("Tesla Inc.", "TSLA", "Automoción"),
        Empresa("Ford Motor Co.", "F", "Automoción"),
        Empresa("General Motors", "GM", "Automoción"),
        Empresa("Exxon Mobil", "XOM", "Energía"),

        // ENTRETENIMIENTO Y CONSUMO
        Empresa("Walt Disney Co.", "DIS", "Consumo"),
        Empresa("Netflix Inc.", "NFLX", "Consumo"),
        Empresa("Coca-Cola Co.", "KO", "Consumo"),
        Empresa("PepsiCo", "PEP", "Consumo"),
        Empresa("McDonald's", "MCD", "Consumo"),
        Empresa("Nike Inc.", "NKE", "Consumo"),

        // SALUD Y OTROS
        Empresa("Johnson & Johnson", "JNJ", "Salud"),
        Empresa("Pfizer Inc.", "PFE", "Salud"),
        Empresa("Boeing Co.", "BA", "Industria")
    )

    fun buscarAccion(symbol: String) {
        if (symbol.isBlank()) return

        _mercadoState.value = MercadoState.Loading

        viewModelScope.launch {
            try {
                // Llamada a Finnhub
                val response = RetrofitClient.apiService.getStockQuote(symbol = symbol.uppercase())

                // Finnhub devuelve 0.0 si el símbolo no existe o es erróneo
                if (response.price > 0.0) {
                    _mercadoState.value = MercadoState.Success(response, symbol.uppercase())
                } else {
                    _mercadoState.value = MercadoState.Error("Símbolo no encontrado.")
                }
            } catch (e: Exception) {
                _mercadoState.value = MercadoState.Error("Error de red. Verifica tu internet.")
            }
        }
    }

    fun limpiarBusqueda() {
        _mercadoState.value = MercadoState.Idle
    }
}