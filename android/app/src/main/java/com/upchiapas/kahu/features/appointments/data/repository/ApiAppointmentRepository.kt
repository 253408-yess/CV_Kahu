package com.upchiapas.kahu.features.appointments.data.repository

import com.upchiapas.kahu.core.network.ApiCallExecutor
import com.upchiapas.kahu.features.appointments.data.remote.AppointmentApi
import com.upchiapas.kahu.features.appointments.data.remote.AppointmentDto
import com.upchiapas.kahu.features.appointments.data.remote.CreateAppointmentDto
import com.upchiapas.kahu.features.appointments.data.remote.UpdateStatusDto
import com.upchiapas.kahu.features.appointments.domain.model.Appointment
import com.upchiapas.kahu.features.appointments.domain.model.AppointmentStatus
import com.upchiapas.kahu.features.appointments.domain.repository.AppointmentRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Singleton
class ApiAppointmentRepository @Inject constructor(
    private val api: AppointmentApi,
    private val callExecutor: ApiCallExecutor
) : AppointmentRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val appointmentsFlow = MutableStateFlow<List<Appointment>>(emptyList())

    override fun observeAppointments(): Flow<List<Appointment>> = appointmentsFlow.onStart {
        scope.launch { refreshAppointments() }
    }

    override suspend fun getAvailableSlots(dateLabel: String): List<String> {
        return try {
            val availability = callExecutor.execute { api.availability(dateLabel) }
            availability.slots.filter { it.available }.map { it.timeSlot }
        } catch (_: Exception) {
            emptyList()
        }
    }

    override suspend fun getOccupiedSlots(dateLabel: String): Set<String> {
        return try {
            val availability = callExecutor.execute { api.availability(dateLabel) }
            availability.slots.filterNot { it.available }.map { it.timeSlot }.toSet()
        } catch (_: Exception) {
            emptySet()
        }
    }

    override suspend fun createAppointment(appointment: Appointment) {
        val numericPetId = appointment.petId.toLongOrNull()
            ?: throw IllegalArgumentException("Selecciona una mascota válida registrada en el servidor")

        val created = callExecutor.execute {
            api.create(
                CreateAppointmentDto(
                    petId = numericPetId,
                    date = appointment.dateLabel,
                    timeSlot = appointment.timeSlot,
                    reason = appointment.reason
                )
            )
        }.toDomain()

        appointmentsFlow.update { current ->
            listOf(created) + current.filterNot { it.id == created.id }
        }
    }

    override suspend fun updateStatus(appointmentId: String, status: AppointmentStatus) {
        val numericId = appointmentId.toLongOrNull() ?: return
        runCatching {
            val updated = callExecutor.execute {
                api.updateStatus(numericId, UpdateStatusDto(status.name))
            }.toDomain()
            appointmentsFlow.update { list ->
                list.map { if (it.id == updated.id) updated else it }
            }
        }
    }

    private suspend fun refreshAppointments() {
        runCatching {
            val remote = callExecutor.execute { api.list(date = null, status = null) }
                .map { it.toDomain() }
            appointmentsFlow.value = remote
        }
    }

    private fun AppointmentDto.toDomain(): Appointment {
        val parsedStatus = runCatching { AppointmentStatus.valueOf(status.uppercase()) }
            .getOrDefault(AppointmentStatus.PENDING)
        return Appointment(
            id = id.toString(),
            petId = petId.toString(),
            petName = petName,
            ownerName = ownerName,
            dateLabel = date,
            timeSlot = timeSlot,
            reason = reason,
            status = parsedStatus
        )
    }
}
