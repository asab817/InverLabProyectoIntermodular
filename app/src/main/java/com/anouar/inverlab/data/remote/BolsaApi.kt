package com.anouar.inverlab.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

// Modelo de datos que nos devuelve la API de Finnhub
data class FinnhubQuoteResponse(
    val c: Double, // Current price (Precio actual)
    val d: Double, // Change (Variación en dinero)
    val dp: Double // Percent change (Porcentaje de variación)
)

// Interfaz de conexión Retrofit
interface BolsaApiService {
    @GET("quote")
    suspend fun getQuote(
        @Query("symbol") symbol: String,
        @Query("token") apiKey: String
    ): FinnhubQuoteResponse
}

// Objeto Singleton para no crear múltiples conexiones
object RetrofitClient {
    private const val BASE_URL = "https://finnhub.io/api/v1/"

    val apiService: BolsaApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(BolsaApiService::class.java)
    }
}