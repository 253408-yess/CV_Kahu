package com.upchiapas.kahu.core.hardware.camera.di

import com.upchiapas.kahu.core.hardware.camera.data.LocalCameraRepository
import com.upchiapas.kahu.core.hardware.camera.domain.repository.CameraRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CameraModule {

    @Binds
    @Singleton
    abstract fun bindCameraRepository(
        impl: LocalCameraRepository
    ): CameraRepository
}
