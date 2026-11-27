package com.example.app_dmo.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

// Representa uma atividade física (caminhada, corrida ou ciclismo).
// Cada objeto vira uma linha da tabela "trails". Os nomes da classe e da tabela foram
// mantidos para preservar o código existente e os dados já salvos.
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
    val imageUri: String?,
    // Trilhas cadastradas antes da versão 2 do banco passam a ser caminhadas
    @ColumnInfo(defaultValue = "'WALKING'")
    val activityType: ActivityType,
    // Tempo total em minutos. Nulo = não informado (registros antigos)
    val durationMinutes: Int?,
    // Nulo = não informado (registros antigos)
    val effortLevel: EffortLevel?
)
