package com.upchiapas.kahu.core.hardware.biometric.di

import com.upchiapas.kahu.core.hardware.biometric.data.AndroidBiometricRepository
import com.upchiapas.kahu.core.hardware.biometric.domain.repository.BiometricRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class BiometricModule {

    @Binds
    @Singleton
    abstract fun bindBiometricRepository(
        impl: AndroidBiometricRepository
    ): BiometricRepository
}
