package com.example.dispensaludcrud

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TratamientoDao {
    @Query("SELECT * FROM Tratamiento ORDER BY horario")
    fun getAll(): Flow<List<Tratamiento>>

    @Insert
    suspend fun insert(tratamiento: Tratamiento)

    @Update
    suspend fun update(tratamiento: Tratamiento)

    @Delete
    suspend fun delete(tratamiento: Tratamiento)
}