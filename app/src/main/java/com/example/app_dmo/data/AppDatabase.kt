package com.example.app_dmo.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.app_dmo.model.Trail

@Database(entities = [Trail::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun trailDao(): TrailDao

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
                // Simplificação didática: o banco é pequeno, então as consultas rodam na thread principal
                .allowMainThreadQueries()
                .build()

            instance = created
            return created
        }
    }
}
