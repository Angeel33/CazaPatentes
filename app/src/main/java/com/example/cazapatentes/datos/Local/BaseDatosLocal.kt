package com.example.cazapatentes.datos.Local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ReporteLocal::class],
    version = 1,
    exportSchema = false
)
abstract class BaseDatosLocal : RoomDatabase() {

    abstract fun reporteDao(): ReporteDao

    companion object {
        @Volatile private var INSTANCE: BaseDatosLocal? = null

        fun obtenerInstancia(context: Context): BaseDatosLocal {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    BaseDatosLocal::class.java,
                    "cazapatentes.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
