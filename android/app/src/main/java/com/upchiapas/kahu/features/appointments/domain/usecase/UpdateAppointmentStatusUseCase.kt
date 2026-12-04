package com.upchiapas.kahu.features.appointments.domain.usecase

import com.upchiapas.kahu.features.appointments.domain.model.AppointmentStatus
import com.upchiapas.kahu.features.appointments.domain.repository.AppointmentRepository
import javax.inject.Inject

class UpdateAppointmentStatusUseCase @Inject constructor(
    private val repository: AppointmentRepository
) {
    suspend operator fun invoke(appointmentId: String, newStatus: AppointmentStatus) {
        repository.updateStatus(appointmentId, newStatus)
    }
}
