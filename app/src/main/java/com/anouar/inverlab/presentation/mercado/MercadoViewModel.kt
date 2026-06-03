package com.anouar.inverlab.presentation.mercado

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anouar.inverlab.data.remote.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class MarketAsset(
    val nombre: String,
    val simbolo: String,
    val categoria: String,
    val precio: Double,
    val cambio: Double,
    val historicoGrafico: List<Float>,
    val esFavorito: Boolean = false
)

class MercadoViewModel : ViewModel() {

    private val listaInicial = listOf(
        // TECNOLOGÍA
        MarketAsset("Apple Inc.", "AAPL", "Tecnología", 175.3, 0.8, listOf(0.4f, 0.45f, 0.42f, 0.5f, 0.48f, 0.55f, 0.53f, 0.6f)),
        MarketAsset("Microsoft Corp.", "MSFT", "Tecnología", 420.3, 0.5, listOf(0.5f, 0.52f, 0.51f, 0.55f, 0.53f, 0.58f, 0.56f, 0.62f)),
        MarketAsset("NVIDIA Corp.", "NVDA", "Tecnología", 875.2, 5.6, listOf(0.1f, 0.2f, 0.4f, 0.35f, 0.6f, 0.75f, 0.7f, 0.98f)),
        MarketAsset("Google LLC", "GOOGL", "Tecnología", 152.4, -0.4, listOf(0.6f, 0.62f, 0.55f, 0.58f, 0.5f, 0.54f, 0.48f, 0.46f)),
        MarketAsset("Amazon.com Inc.", "AMZN", "Tecnología", 180.5, 1.2, listOf(0.3f, 0.35f, 0.4f, 0.38f, 0.45f, 0.5f, 0.48f, 0.55f)),
        MarketAsset("Meta Platforms", "META", "Tecnología", 495.1, 2.5, listOf(0.2f, 0.3f, 0.28f, 0.45f, 0.5f, 0.65f, 0.6f, 0.78f)),
        MarketAsset("Advanced Micro Devices", "AMD", "Tecnología", 160.4, 4.2, listOf(0.3f, 0.4f, 0.35f, 0.55f, 0.5f, 0.7f, 0.65f, 0.85f)),
        MarketAsset("Intel Corp.", "INTC", "Tecnología", 43.2, -1.5, listOf(0.7f, 0.65f, 0.6f, 0.62f, 0.55f, 0.5f, 0.45f, 0.4f)),
        MarketAsset("IBM Corp.", "IBM", "Tecnología", 190.5, 0.3, listOf(0.5f, 0.52f, 0.51f, 0.53f, 0.55f, 0.54f, 0.56f, 0.58f)),
        MarketAsset("Cisco Systems", "CSCO", "Tecnología", 48.7, -0.2, listOf(0.6f, 0.58f, 0.59f, 0.55f, 0.57f, 0.56f, 0.54f, 0.52f)),
        MarketAsset("Oracle Corp.", "ORCL", "Tecnología", 125.6, 1.4, listOf(0.4f, 0.42f, 0.45f, 0.48f, 0.47f, 0.5f, 0.55f, 0.6f)),
        MarketAsset("Adobe Inc.", "ADBE", "Tecnología", 510.2, -0.8, listOf(0.8f, 0.75f, 0.7f, 0.72f, 0.68f, 0.65f, 0.6f, 0.55f)),
        MarketAsset("Salesforce Inc.", "CRM", "Tecnología", 295.4, 2.1, listOf(0.3f, 0.35f, 0.4f, 0.45f, 0.5f, 0.55f, 0.6f, 0.65f)),

        // CRIPTOMONEDAS
        MarketAsset("Bitcoin", "BTC", "Cripto", 62450.0, 3.4, listOf(0.2f, 0.4f, 0.3f, 0.6f, 0.5f, 0.8f, 0.7f, 0.95f)),
        MarketAsset("Ethereum", "ETH", "Cripto", 3420.5, -1.2, listOf(0.8f, 0.85f, 0.7f, 0.75f, 0.5f, 0.6f, 0.4f, 0.35f)),
        MarketAsset("Solana", "SOL", "Cripto", 145.2, 8.7, listOf(0.15f, 0.25f, 0.3f, 0.5f, 0.45f, 0.7f, 0.65f, 0.92f)),
        MarketAsset("Cardano", "ADA", "Cripto", 0.48, -3.5, listOf(0.6f, 0.55f, 0.58f, 0.45f, 0.48f, 0.35f, 0.38f, 0.25f)),
        MarketAsset("Binance Coin", "BNB", "Cripto", 590.3, 1.8, listOf(0.4f, 0.45f, 0.42f, 0.5f, 0.55f, 0.6f, 0.58f, 0.65f)),
        MarketAsset("Ripple", "XRP", "Cripto", 0.58, -0.5, listOf(0.5f, 0.52f, 0.48f, 0.45f, 0.47f, 0.42f, 0.4f, 0.38f)),
        MarketAsset("Polkadot", "DOT", "Cripto", 8.4, 4.1, listOf(0.7f, 0.65f, 0.6f, 0.75f, 0.8f, 0.85f, 0.9f, 0.95f)),
        MarketAsset("Dogecoin", "DOGE", "Cripto", 0.15, 12.4, listOf(0.1f, 0.2f, 0.15f, 0.3f, 0.25f, 0.5f, 0.7f, 0.98f)),
        MarketAsset("Polygon", "MATIC", "Cripto", 0.95, -2.1, listOf(0.8f, 0.75f, 0.7f, 0.65f, 0.6f, 0.55f, 0.5f, 0.45f)),
        MarketAsset("Chainlink", "LINK", "Cripto", 18.2, 2.5, listOf(0.3f, 0.35f, 0.4f, 0.45f, 0.42f, 0.5f, 0.55f, 0.6f)),
        MarketAsset("Litecoin", "LTC", "Cripto", 85.6, 0.9, listOf(0.5f, 0.52f, 0.51f, 0.55f, 0.54f, 0.58f, 0.6f, 0.62f)),

        // CONSUMO
        MarketAsset("Nike Inc.", "NKE", "Consumo", 94.6, -1.5, listOf(0.55f, 0.52f, 0.54f, 0.48f, 0.5f, 0.44f, 0.46f, 0.42f)),
        MarketAsset("Coca-Cola Co.", "KO", "Consumo", 61.2, 0.1, listOf(0.5f, 0.51f, 0.5f, 0.52f, 0.51f, 0.53f, 0.52f, 0.54f)),
        MarketAsset("PepsiCo Inc.", "PEP", "Consumo", 168.4, -0.2, listOf(0.54f, 0.53f, 0.55f, 0.52f, 0.53f, 0.51f, 0.52f, 0.50f)),
        MarketAsset("McDonald's Corp.", "MCD", "Consumo", 267.3, -0.9, listOf(0.65f, 0.62f, 0.64f, 0.58f, 0.6f, 0.55f, 0.57f, 0.53f)),
        MarketAsset("Starbucks Corp.", "SBUX", "Consumo", 88.5, 1.1, listOf(0.4f, 0.42f, 0.45f, 0.43f, 0.48f, 0.52f, 0.5f, 0.56f)),
        MarketAsset("Procter & Gamble", "PG", "Consumo", 158.2, 0.4, listOf(0.45f, 0.47f, 0.46f, 0.5f, 0.52f, 0.51f, 0.54f, 0.55f)),
        MarketAsset("Walmart Inc.", "WMT", "Consumo", 60.5, 0.7, listOf(0.3f, 0.35f, 0.4f, 0.42f, 0.45f, 0.48f, 0.5f, 0.55f)),

        // FINANZAS
        MarketAsset("Visa Inc.", "V", "Finanzas", 275.8, 1.4, listOf(0.35f, 0.38f, 0.42f, 0.45f, 0.43f, 0.48f, 0.52f, 0.56f)),
        MarketAsset("Mastercard Inc.", "MA", "Finanzas", 460.2, 1.8, listOf(0.3f, 0.35f, 0.4f, 0.45f, 0.5f, 0.55f, 0.6f, 0.65f)),
        MarketAsset("JPMorgan Chase", "JPM", "Finanzas", 195.4, 0.6, listOf(0.4f, 0.42f, 0.45f, 0.48f, 0.5f, 0.52f, 0.55f, 0.58f)),
        MarketAsset("Bank of America", "BAC", "Finanzas", 37.8, -0.4, listOf(0.6f, 0.58f, 0.59f, 0.55f, 0.57f, 0.56f, 0.54f, 0.52f)),
        MarketAsset("Goldman Sachs", "GS", "Finanzas", 410.5, 2.2, listOf(0.2f, 0.3f, 0.35f, 0.4f, 0.45f, 0.55f, 0.6f, 0.7f)),
        MarketAsset("PayPal Holdings", "PYPL", "Finanzas", 65.4, -2.8, listOf(0.8f, 0.75f, 0.7f, 0.65f, 0.6f, 0.55f, 0.5f, 0.4f)),

        // SALUD Y ENERGÍA
        MarketAsset("Johnson & Johnson", "JNJ", "Salud", 155.2, -0.1, listOf(0.5f, 0.52f, 0.51f, 0.5f, 0.49f, 0.51f, 0.5f, 0.48f)),
        MarketAsset("Pfizer Inc.", "PFE", "Salud", 28.5, -1.2, listOf(0.7f, 0.65f, 0.6f, 0.58f, 0.55f, 0.5f, 0.48f, 0.45f)),
        MarketAsset("Moderna Inc.", "MRNA", "Salud", 110.4, 4.5, listOf(0.3f, 0.2f, 0.4f, 0.5f, 0.45f, 0.6f, 0.7f, 0.85f)),
        MarketAsset("ExxonMobil Corp.", "XOM", "Energía", 118.6, 0.9, listOf(0.4f, 0.45f, 0.5f, 0.48f, 0.52f, 0.55f, 0.58f, 0.6f)),
        MarketAsset("Chevron Corp.", "CVX", "Energía", 162.3, 0.5, listOf(0.45f, 0.48f, 0.5f, 0.52f, 0.54f, 0.56f, 0.58f, 0.6f)),

        // OCIO Y AUTOMOCIÓN
        MarketAsset("Walt Disney Co.", "DIS", "Ocio", 112.4, 0.3, listOf(0.48f, 0.5f, 0.49f, 0.52f, 0.51f, 0.54f, 0.52f, 0.55f)),
        MarketAsset("Netflix Inc.", "NFLX", "Ocio", 610.8, -0.8, listOf(0.7f, 0.72f, 0.65f, 0.68f, 0.62f, 0.64f, 0.58f, 0.55f)),
        MarketAsset("Spotify Technology", "SPOT", "Ocio", 300.2, 1.1, listOf(0.4f, 0.42f, 0.45f, 0.43f, 0.48f, 0.52f, 0.5f, 0.56f)),
        MarketAsset("Electronic Arts", "EA", "Ocio", 130.5, -0.4, listOf(0.55f, 0.58f, 0.56f, 0.54f, 0.5f, 0.48f, 0.52f, 0.49f)),
        MarketAsset("Tesla Inc.", "TSLA", "Automoción", 195.2, -2.1, listOf(0.7f, 0.65f, 0.58f, 0.62f, 0.45f, 0.5f, 0.38f, 0.32f)),
        MarketAsset("Ford Motor Co.", "F", "Automoción", 12.8, 0.2, listOf(0.5f, 0.51f, 0.49f, 0.52f, 0.53f, 0.51f, 0.54f, 0.55f)),
        MarketAsset("Toyota Motor", "TM", "Automoción", 245.6, 1.5, listOf(0.3f, 0.35f, 0.4f, 0.45f, 0.5f, 0.55f, 0.6f, 0.65f)),
        MarketAsset("Ferrari N.V.", "RACE", "Automoción", 410.2, 2.8, listOf(0.2f, 0.25f, 0.3f, 0.4f, 0.45f, 0.6f, 0.7f, 0.8f))
    )

    private val _activos = MutableStateFlow<List<MarketAsset>>(listaInicial)
    val activos: StateFlow<List<MarketAsset>> = _activos

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val API_KEY = "d6oqfi9r01qmqugbvghgd6oqfi9r01qmqugbvgi0"
    // Limitamos la llamada API a las 6 principales para evitar baneos por límite de peticiones (Error 429) en cuentas gratuitas
    private val simbolosFinnhub = listOf("AAPL", "MSFT", "TSLA", "AMZN", "GOOGL", "NVDA")

    init {
        cargarBolsaReal()
    }

    private fun cargarBolsaReal() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val respuestasReales = simbolosFinnhub.mapNotNull { simbolo ->
                    try {
                        val resp = RetrofitClient.apiService.getQuote(simbolo, API_KEY)
                        if (resp.c > 0) simbolo to resp else null
                    } catch (e: Exception) { null }
                }.toMap()

                _activos.value = _activos.value.map { activo ->
                    val datosReales = respuestasReales[activo.simbolo]
                    if (datosReales != null) {
                        activo.copy(precio = datosReales.c, cambio = datosReales.dp)
                    } else {
                        activo
                    }
                }
            } catch (e: Exception) {
                _error.value = "Error de conexión."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun toggleFavorito(simbolo: String) {
        _activos.value = _activos.value.map {
            if (it.simbolo == simbolo) it.copy(esFavorito = !it.esFavorito) else it
        }
    }
}