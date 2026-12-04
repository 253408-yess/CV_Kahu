package com.upchiapas.kahu.features.appointments.domain.usecase

import com.upchiapas.kahu.features.appointments.domain.model.Appointment
import com.upchiapas.kahu.features.appointments.domain.repository.AppointmentRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class GetAppointmentsUseCase @Inject constructor(
    private val repository: AppointmentRepository
) {
    operator fun invoke(): Flow<List<Appointment>> = repository.observeAppointments()
}
