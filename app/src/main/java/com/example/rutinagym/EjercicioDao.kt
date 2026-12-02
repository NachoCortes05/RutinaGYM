package com.example.rutinagym

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface EjercicioDao {

    @Delete
    suspend fun delete(ejercicio: Ejercicio)

    @Query("SELECT * FROM ejercicios ORDER BY id DESC")
    suspend fun getAllEjercicios(): List<Ejercicio>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(ejercicio: Ejercicio): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(ejercicios: List<Ejercicio>)

    @Query("DELETE FROM ejercicios")
    suspend fun deleteAll()
}