package com.upchiapas.kahu.features.appointments.di

import com.upchiapas.kahu.features.appointments.data.repository.InMemoryAppointmentRepository
import com.upchiapas.kahu.features.appointments.domain.repository.AppointmentRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppointmentsModule {

    @Binds
    @Singleton
    abstract fun bindAppointmentRepository(
        impl: InMemoryAppointmentRepository
    ): AppointmentRepository
}
