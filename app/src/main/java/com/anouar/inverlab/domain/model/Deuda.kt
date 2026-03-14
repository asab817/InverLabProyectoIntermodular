package com.anouar.inverlab.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "deudas")
data class Deuda(
    @PrimaryKey(autoGenerate = true) val id_deuda: Int = 0,
    val id_usuario: String,
    val nombre: String,             // Ej: "Hipoteca", "Coche", "Préstamo Personal"
    val cantidad_total: Double,     // Ej: 15000.0 (El total que debemos)
    val cantidad_pagada: Double = 0.0, // Lo que ya hemos ido pagando
    val fecha_creacion: Long = System.currentTimeMillis()
)