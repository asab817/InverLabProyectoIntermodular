package com.anouar.inverlab.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usuarios")
data class Usuario(
    @PrimaryKey val id_usuario: String, // Usaremos el UID de Firebase aquí
    val email: String,
    val nombre: String,
    val fecha_registro: Long = System.currentTimeMillis(),
    val moneda_preferida: String = "EUR"
)