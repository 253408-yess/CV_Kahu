package com.upchiapas.kahu.features.pets.data.datasources.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.upchiapas.kahu.features.pets.data.datasources.local.entities.PetEntity

@Dao
interface PetDao {

    @Query("SELECT * FROM pets ORDER BY id DESC")
    suspend fun getAll(): List<PetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(pets: List<PetEntity>)

    @Query("DELETE FROM pets")
    suspend fun clearAll()

    @Transaction
    suspend fun replaceAll(pets: List<PetEntity>) {
        clearAll()
        if (pets.isNotEmpty()) insertAll(pets)
    }
}
