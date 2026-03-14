package com.anouar.inverlab.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.anouar.inverlab.domain.model.Deuda // <-- IMPORTANTE
import com.anouar.inverlab.domain.model.Gasto
import com.anouar.inverlab.domain.model.Ingreso
import com.anouar.inverlab.domain.model.ObjetivoAhorro
import com.anouar.inverlab.domain.model.Usuario

// SUBIMOS LA VERSIÓN A 4 Y AÑADIMOS Deuda::class
@Database(
    entities = [Usuario::class, Ingreso::class, Gasto::class, ObjetivoAhorro::class, Deuda::class],
    version = 4,
    exportSchema = false
)
abstract class InverLabDatabase : RoomDatabase() {

    abstract fun usuarioDao(): UsuarioDao
    abstract fun movimientoDao(): MovimientoDao
    abstract fun objetivoDao(): ObjetivoDao
    abstract fun deudaDao(): DeudaDao // <-- AÑADIMOS EL NUEVO DAO DE DEUDAS

    companion object {
        @Volatile
        private var INSTANCE: InverLabDatabase? = null

        fun getDatabase(context: Context): InverLabDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    InverLabDatabase::class.java,
                    "inverlab_database"
                )
                    .fallbackToDestructiveMigration() // Borrará y recreará la BD para aplicar la versión 4
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}