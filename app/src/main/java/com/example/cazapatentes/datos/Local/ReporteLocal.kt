package com.example.cazapatentes.datos.Local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reportes")
data class ReporteLocal(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val patente: String,
    val tipo: String,                  // auto | moto | camion
    val notas: String?,
    val latitud: Double?,
    val longitud: Double?,
    val fotoUri: String?,              // Uri.toString()
    val fecha: Long = System.currentTimeMillis()
)
