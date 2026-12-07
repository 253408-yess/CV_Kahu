package com.upchiapas.kahu.features.appointments.domain.usecase

import com.upchiapas.kahu.features.appointments.domain.model.Appointment
import com.upchiapas.kahu.features.appointments.domain.model.AppointmentStatus
import com.upchiapas.kahu.features.appointments.domain.repository.AppointmentRepository
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class CreateAppointmentUseCase @Inject constructor(
    private val repository: AppointmentRepository
) {
    suspend operator fun invoke(
        petId: String,
        petName: String,
        ownerName: String,
        dateLabel: String,
        timeSlot: String,
        reason: String
    ): Result<Appointment> {
        val cleanReason = reason.trim()
        if (petId.isBlank() || petName.isBlank()) {
            return Result.failure(Exception("Selecciona una mascota"))
        }
        if (timeSlot.isBlank()) {
            return Result.failure(Exception("Selecciona un horario disponible"))
        }
        if (cleanReason.length < 3) {
            return Result.failure(Exception("Escribe el motivo de la consulta"))
        }
        return try {
            val occupied = repository.getOccupiedSlots(dateLabel)
            if (timeSlot in occupied) {
                return Result.failure(Exception("Ese horario ya está ocupado, elige otro"))
            }

            val created = Appointment(
                id = "apt_${System.currentTimeMillis()}",
                petId = petId,
                petName = petName,
                ownerName = ownerName.ifBlank { "Tutor Kahú" },
                dateLabel = dateLabel,
                timeSlot = timeSlot,
                reason = cleanReason,
                status = AppointmentStatus.PENDING
            )
            repository.createAppointment(created)
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
