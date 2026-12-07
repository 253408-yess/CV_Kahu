package com.upchiapas.kahu.core.di

import android.content.Context
import androidx.room.Room
import com.upchiapas.kahu.core.database.KahuDatabase
import com.upchiapas.kahu.features.pets.data.datasources.local.dao.PetDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideKahuDatabase(@ApplicationContext context: Context): KahuDatabase =
        Room.databaseBuilder(context, KahuDatabase::class.java, "kahu_local.db")
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    @Provides
    @Singleton
    fun providePetDao(database: KahuDatabase): PetDao = database.petDao()
}
