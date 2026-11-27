package com.example.app_dmo.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.app_dmo.model.Trail
import com.example.app_dmo.model.UserSettings

@Database(entities = [Trail::class, UserSettings::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun trailDao(): TrailDao

    abstract fun userSettingsDao(): UserSettingsDao

    companion object {
        private var instance: AppDatabase? = null

        // Garante que o app use sempre o mesmo banco de dados
        fun getInstance(context: Context): AppDatabase {
            val current = instance
            if (current != null) {
                return current
            }

            val created = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "trails.db"
            )
                // Atualiza bancos antigos sem apagar as trilhas já cadastradas
                .addMigrations(MIGRATION_1_2)
                // Simplificação didática: o banco é pequeno, então as consultas rodam na thread principal
                .allowMainThreadQueries()
                .build()

            instance = created
            return created
        }
    }
}
