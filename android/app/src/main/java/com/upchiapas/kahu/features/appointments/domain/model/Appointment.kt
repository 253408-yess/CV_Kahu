package com.upchiapas.kahu.features.appointments.domain.model

enum class AppointmentStatus(val displayLabel: String) {
    PENDING("Pendiente"),
    CONFIRMED("Confirmada"),
    CANCELLED("Cancelada"),
    ATTENDED("Atendida")
}

data class Appointment(
    val id: String,
    val petId: String,
    val petName: String,
    val ownerName: String,
    val dateLabel: String,
    val timeSlot: String,
    val reason: String,
    val status: AppointmentStatus
)
