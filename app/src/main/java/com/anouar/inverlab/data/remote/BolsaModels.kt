package com.anouar.inverlab.data.remote

import com.google.gson.annotations.SerializedName

data class FinnhubQuote(
    @SerializedName("c") val price: Double,        // Precio actual
    @SerializedName("dp") val changePercent: Double // Porcentaje de cambio
)