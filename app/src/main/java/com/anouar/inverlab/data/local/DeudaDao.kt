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

    @Insert
    suspend fun insertarDeuda(deuda: Deuda)

    // NUEVO: Para poder actualizar lo que hemos pagado
    @Update
    suspend fun actualizarDeuda(deuda: Deuda)

    @Delete
    suspend fun borrarDeuda(deuda: Deuda)

    @Query("SELECT * FROM deudas WHERE id_usuario = :idUsuario")
    fun obtenerDeudasUsuario(idUsuario: String): Flow<List<Deuda>>
}