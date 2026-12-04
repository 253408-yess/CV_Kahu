package com.upchiapas.kahu.core.hardware.location.di

import com.upchiapas.kahu.core.hardware.location.data.AndroidLocationRepository
import com.upchiapas.kahu.core.hardware.location.domain.repository.LocationRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class LocationModule {

    @Binds
    @Singleton
    abstract fun bindLocationRepository(
        impl: AndroidLocationRepository
    ): LocationRepository
}
