package com.anouar.inverlab.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.anouar.inverlab.domain.model.Deuda
import kotlinx.coroutines.flow.Flow

@Dao
interface DeudaDao {

    // Añadir una nueva deuda
    @Insert
    suspend fun insertarDeuda(deuda: Deuda)

    // Actualizar una deuda (cuando registramos un pago para ir restando)
    @Update
    suspend fun actualizarDeuda(deuda: Deuda)

    // Borrar una deuda (cuando ya está pagada o si nos equivocamos)
    @Delete
    suspend fun borrarDeuda(deuda: Deuda)

    // Leer todas las deudas del usuario en tiempo real
    @Query("SELECT * FROM deudas WHERE id_usuario = :idUsuario ORDER BY fecha_creacion DESC")
    fun obtenerDeudasUsuario(idUsuario: String): Flow<List<Deuda>>
}