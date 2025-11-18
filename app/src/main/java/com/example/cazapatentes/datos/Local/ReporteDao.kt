package com.example.cazapatentes.datos.Local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ReporteDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(reporte: ReporteLocal)

    @Query("SELECT * FROM reportes ORDER BY fecha DESC")
    fun observarTodos(): Flow<List<ReporteLocal>>

    @Query("DELETE FROM reportes")
    suspend fun borrarTodo()

    @Query("SELECT patente FROM reportes")
    suspend fun obtenerPatentesReportadas(): List<String>
}
