package com.upchiapas.kahu.appointments

import com.upchiapas.kahu.domain.entity.AppointmentStatus
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import java.time.LocalDate
import java.time.OffsetDateTime

// POST /api/v1/appointments
data class CreateAppointmentRequest(
    @field:NotNull(message = "petId es obligatorio")
    val petId: Long?,

    @field:NotNull(message = "date es obligatoria (yyyy-MM-dd)")
    val date: LocalDate?,

    @field:NotBlank(message = "timeSlot es obligatorio")
    @field:Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$", message = "timeSlot debe tener formato HH:mm")
    val timeSlot: String?,

    @field:NotBlank(message = "reason es obligatorio")
    @field:Size(min = 3, max = 500, message = "reason debe tener entre 3 y 500 caracteres")
    val reason: String?
)

// PUT /api/v1/appointments/{id}  (el cliente edita su cita mientras está PENDING)
data class UpdateAppointmentRequest(
    @field:NotNull(message = "date es obligatoria (yyyy-MM-dd)")
    val date: LocalDate?,

    @field:NotBlank(message = "timeSlot es obligatorio")
    @field:Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$", message = "timeSlot debe tener formato HH:mm")
    val timeSlot: String?,

    @field:NotBlank(message = "reason es obligatorio")
    @field:Size(min = 3, max = 500, message = "reason debe tener entre 3 y 500 caracteres")
    val reason: String?
)

// PATCH /api/v1/appointments/{id}/status
data class UpdateStatusRequest(
    @field:NotNull(message = "status es obligatorio")
    val status: AppointmentStatus?
)

data class AppointmentResponse(
    val id: Long,
    val petId: Long,
    val petName: String,
    val ownerId: Long,
    val ownerName: String,
    val date: LocalDate,
    val timeSlot: String,
    val reason: String,
    val status: AppointmentStatus,
    val createdAt: OffsetDateTime
)

data class SlotAvailability(val timeSlot: String, val available: Boolean)

data class AvailabilityResponse(val date: LocalDate, val slots: List<SlotAvailability>)
