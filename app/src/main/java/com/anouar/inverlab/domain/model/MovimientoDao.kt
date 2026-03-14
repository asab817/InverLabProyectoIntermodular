package com.anouar.inverlab.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.anouar.inverlab.domain.model.Gasto
import com.anouar.inverlab.domain.model.Ingreso
import kotlinx.coroutines.flow.Flow

@Dao
interface MovimientoDao {

    @Insert
    suspend fun insertarIngreso(ingreso: Ingreso)

    @Insert
    suspend fun insertarGasto(gasto: Gasto)

    @Query("SELECT * FROM ingresos WHERE id_usuario = :idUsuario ORDER BY fecha DESC")
    fun obtenerIngresosUsuario(idUsuario: String): Flow<List<Ingreso>>

    @Query("SELECT * FROM gastos WHERE id_usuario = :idUsuario ORDER BY fecha DESC")
    fun obtenerGastosUsuario(idUsuario: String): Flow<List<Gasto>>

    // NUEVO: Funciones para borrar
    @Delete
    suspend fun borrarIngreso(ingreso: Ingreso)

    @Delete
    suspend fun borrarGasto(gasto: Gasto)
}