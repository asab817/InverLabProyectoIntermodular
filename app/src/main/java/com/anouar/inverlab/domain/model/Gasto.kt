package com.anouar.inverlab.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "gastos")
data class Gasto(
    @PrimaryKey(autoGenerate = true) val id_gasto: Int = 0,
    val id_usuario: String,
    val importe: Double,
    val categoria: String, // Ej: "Comida", "Alquiler", "Ocio"
    val tipo: String, // "Fijo" o "Variable"
    val descripcion: String,
    val fecha: Long = System.currentTimeMillis()
)