package com.upchiapas.kahu.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.upchiapas.kahu.features.pets.data.datasources.local.dao.PetDao
import com.upchiapas.kahu.features.pets.data.datasources.local.entities.PetEntity

@Database(
    entities = [PetEntity::class],
    version = 1,
    exportSchema = false
)
abstract class KahuDatabase : RoomDatabase() {
    abstract fun petDao(): PetDao
}
