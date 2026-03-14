package com.anouar.inverlab.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // Nueva ruta de la API
    private const val BASE_URL = "https://finnhub.io/"

    val apiService: BolsaApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(BolsaApiService::class.java)
    }
}