package com.example.app_dmo.data

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// Versão 1 -> 2: registro de atividades físicas.
// Apenas ACRESCENTA colunas e uma tabela: nenhum dado existente é apagado.
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `trails` ADD COLUMN `activityType` TEXT NOT NULL DEFAULT 'WALKING'")
        db.execSQL("ALTER TABLE `trails` ADD COLUMN `durationMinutes` INTEGER")
        db.execSQL("ALTER TABLE `trails` ADD COLUMN `effortLevel` TEXT")
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `user_settings` " +
                "(`id` INTEGER NOT NULL, `weightKg` REAL NOT NULL, PRIMARY KEY(`id`))"
        )
    }
}
