package com.upchiapas.kahu.features.appointments.domain.repository

import com.upchiapas.kahu.features.appointments.domain.model.Appointment
import com.upchiapas.kahu.features.appointments.domain.model.AppointmentStatus
import kotlinx.coroutines.flow.Flow

interface AppointmentRepository {
    fun observeAppointments(): Flow<List<Appointment>>
    suspend fun getOccupiedSlots(dateLabel: String): Set<String>
    suspend fun getAvailableSlots(dateLabel: String): List<String>? = null
    suspend fun createAppointment(appointment: Appointment)
    suspend fun updateStatus(appointmentId: String, status: AppointmentStatus)
}
