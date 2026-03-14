package com.anouar.inverlab.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.anouar.inverlab.domain.model.Usuario

@Dao
interface UsuarioDao {
    // Inserta un usuario, y si ya existe uno con el mismo ID, lo reemplaza
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarUsuario(usuario: Usuario)

    // Busca un usuario por su ID de Firebase
    @Query("SELECT * FROM usuarios WHERE id_usuario = :id")
    suspend fun obtenerUsuario(id: String): Usuario?
}