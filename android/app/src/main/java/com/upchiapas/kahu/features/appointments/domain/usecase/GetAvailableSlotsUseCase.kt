package com.upchiapas.kahu.features.appointments.domain.usecase

import com.upchiapas.kahu.features.appointments.domain.repository.AppointmentRepository
import javax.inject.Inject

/**
 * Regla de negocio: evita choques de horarios filtrando solo los espacios libres.
 */
class GetAvailableSlotsUseCase @Inject constructor(
    private val repository: AppointmentRepository
) {
    private val clinicSchedule = listOf(
        "09:00 AM", "10:00 AM", "11:30 AM", "01:00 PM",
        "03:00 PM", "04:30 PM", "05:30 PM"
    )

    suspend operator fun invoke(dateLabel: String): List<String> {
        repository.getAvailableSlots(dateLabel)?.let { return it }
        val occupied = repository.getOccupiedSlots(dateLabel)
        return clinicSchedule.filterNot { it in occupied }
    }
}
