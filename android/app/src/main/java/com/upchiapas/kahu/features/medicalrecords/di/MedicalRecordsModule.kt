package com.upchiapas.kahu.features.medicalrecords.di

import com.upchiapas.kahu.features.medicalrecords.data.repository.InMemoryMedicalRecordRepository
import com.upchiapas.kahu.features.medicalrecords.domain.repository.MedicalRecordRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class MedicalRecordsModule {

    @Binds
    @Singleton
    abstract fun bindMedicalRecordRepository(
        impl: InMemoryMedicalRecordRepository
    ): MedicalRecordRepository
}
