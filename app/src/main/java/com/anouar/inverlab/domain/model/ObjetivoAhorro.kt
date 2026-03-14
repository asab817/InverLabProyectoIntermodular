package com.anouar.inverlab.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "objetivos_ahorro")
data class ObjetivoAhorro(
    @PrimaryKey(autoGenerate = true) val id_objetivo: Int = 0,
    val id_usuario: String,
    val nombre: String,             // Ej: "Viaje a Japón"
    val cantidad_objetivo: Double,  // Ej: 3000.0
    val cantidad_actual: Double = 0.0, // Lo que llevamos ahorrado
    val fecha_creacion: Long = System.currentTimeMillis()
)