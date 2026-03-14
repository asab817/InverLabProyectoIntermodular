package com.anouar.inverlab.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface BolsaApiService {

    @GET("api/v1/quote")
    suspend fun getStockQuote(
        @Query("symbol") symbol: String,
        // AQUÍ ESTÁ TU CLAVE DE FINNHUB INTEGRADA:
        @Query("token") apiKey: String = "d6oqfi9r01qmqugbvghgd6oqfi9r01qmqugbvgi0"
    ): FinnhubQuote
}