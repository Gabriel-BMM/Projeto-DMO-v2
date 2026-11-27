package com.example.app_dmo.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.app_dmo.model.Trail

// DAO (Data Access Object): lista as operações que o app pode fazer na tabela "trails"
@Dao
interface TrailDao {

    @Query("SELECT * FROM trails ORDER BY name COLLATE NOCASE ASC")
    fun getAll(): List<Trail>

    @Query("SELECT * FROM trails WHERE id = :trailId")
    fun getById(trailId: Int): Trail?

    @Insert
    fun insert(trail: Trail)

    @Update
    fun update(trail: Trail)

    @Delete
    fun delete(trail: Trail)
}
