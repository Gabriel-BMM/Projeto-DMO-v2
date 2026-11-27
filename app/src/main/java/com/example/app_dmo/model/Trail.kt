package com.example.app_dmo.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// Representa uma trilha. Cada objeto Trail vira uma linha da tabela "trails" no Room.
@Entity(tableName = "trails")
data class Trail(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val location: String,
    val description: String,
    val distanceKm: Double,
    val maxAltitudeMeters: Int,
    // A foto não é salva no banco: guardamos apenas o endereço (URI) dela como texto
    val imageUri: String?
)
