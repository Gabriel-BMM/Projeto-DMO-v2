package com.example.app_dmo.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.app_dmo.model.UserSettings

@Dao
interface UserSettingsDao {

    // Retorna null enquanto o usuário não tiver informado o peso
    @Query("SELECT weightKg FROM user_settings WHERE id = 1")
    fun getWeightKg(): Double?

    // REPLACE: insere na primeira vez e atualiza nas seguintes
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun save(settings: UserSettings)
}
