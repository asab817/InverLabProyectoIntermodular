package com.anouar.inverlab.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.anouar.inverlab.domain.model.ObjetivoAhorro
import kotlinx.coroutines.flow.Flow

@Dao
interface ObjetivoDao {

    // Añadir un nuevo objetivo
    @Insert
    suspend fun insertarObjetivo(objetivo: ObjetivoAhorro)

    // Actualizar un objetivo (por ejemplo, cuando le metemos dinero)
    @Update
    suspend fun actualizarObjetivo(objetivo: ObjetivoAhorro)

    // Borrar un objetivo
    @Delete
    suspend fun borrarObjetivo(objetivo: ObjetivoAhorro)

    // Leer todos los objetivos del usuario en tiempo real (Flow)
    @Query("SELECT * FROM objetivos_ahorro WHERE id_usuario = :idUsuario ORDER BY fecha_creacion DESC")
    fun obtenerObjetivosUsuario(idUsuario: String): Flow<List<ObjetivoAhorro>>
}