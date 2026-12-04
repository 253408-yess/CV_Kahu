package com.upchiapas.kahu.features.pets.di

import com.upchiapas.kahu.features.pets.data.repository.CachedPetRepository
import com.upchiapas.kahu.features.pets.domain.repository.PetRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class PetsModule {

    @Binds
    @Singleton
    abstract fun bindPetRepository(
        impl: CachedPetRepository
    ): PetRepository
}
