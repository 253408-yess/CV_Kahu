package com.upchiapas.kahu.features.appointments.data.repository

import com.upchiapas.kahu.features.appointments.domain.model.Appointment
import com.upchiapas.kahu.features.appointments.domain.model.AppointmentStatus
import com.upchiapas.kahu.features.appointments.domain.repository.AppointmentRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

@Singleton
class InMemoryAppointmentRepository @Inject constructor() : AppointmentRepository {

    private val appointments = MutableStateFlow(
        listOf(
            Appointment(
                id = "apt_1",
                petId = "pet_luna",
                petName = "Luna",
                ownerName = "Ana Torres",
                dateLabel = "Hoy, 15 Nov",
                timeSlot = "10:00 AM",
                reason = "Vacunación Anual",
                status = AppointmentStatus.PENDING
            ),
            Appointment(
                id = "apt_2",
                petId = "pet_kira",
                petName = "Kira",
                ownerName = "Carlos Ruiz",
                dateLabel = "Hoy, 15 Nov",
                timeSlot = "11:30 AM",
                reason = "Consulta General",
                status = AppointmentStatus.CONFIRMED
            ),
            Appointment(
                id = "apt_3",
                petId = "pet_max",
                petName = "Max",
                ownerName = "Marta López",
                dateLabel = "Mañana, 16 Nov",
                timeSlot = "09:00 AM",
                reason = "Revisión dermatológica",
                status = AppointmentStatus.PENDING
            )
        )
    )

    override fun observeAppointments(): Flow<List<Appointment>> = appointments

    override suspend fun getOccupiedSlots(dateLabel: String): Set<String> =
        appointments.value
            .filter {
                it.dateLabel == dateLabel &&
                    (it.status == AppointmentStatus.PENDING || it.status == AppointmentStatus.CONFIRMED)
            }
            .map { it.timeSlot }
            .toSet()

    override suspend fun createAppointment(appointment: Appointment) {
        appointments.update { current -> listOf(appointment) + current }
    }

    override suspend fun updateStatus(appointmentId: String, status: AppointmentStatus) {
        appointments.update { current ->
            current.map { if (it.id == appointmentId) it.copy(status = status) else it }
        }
    }
}
