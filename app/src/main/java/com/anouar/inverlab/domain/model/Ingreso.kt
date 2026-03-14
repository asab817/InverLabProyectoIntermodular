package com.anouar.inverlab.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ingresos")
data class Ingreso(
    @PrimaryKey(autoGenerate = true) val id_ingreso: Int = 0,
    val id_usuario: String, // Para saber de quién es este ingreso
    val importe: Double,
    val categoria: String, // Ej: "Nómina", "Bizum", "Ventas"
    val descripcion: String,
    val fecha: Long = System.currentTimeMillis()
)