package com.example.dispensaludcrud

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Tratamiento(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val medicamento: String,
    val dosis: String,
    val horario: String
)