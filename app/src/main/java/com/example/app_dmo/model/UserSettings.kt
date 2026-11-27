package com.example.app_dmo.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// Configurações do usuário. A tabela tem no máximo uma linha, sempre com o mesmo id.
@Entity(tableName = "user_settings")
data class UserSettings(
    @PrimaryKey
    val id: Int = SINGLE_ROW_ID,
    val weightKg: Double
) {
    companion object {
        const val SINGLE_ROW_ID = 1
    }
}
