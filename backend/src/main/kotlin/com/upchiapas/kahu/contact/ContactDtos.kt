package com.upchiapas.kahu.contact

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.time.OffsetDateTime

// POST /api/v1/contact  (formulario de la pantalla Contáctame)
data class ContactRequest(
    @field:NotBlank(message = "name es obligatorio")
    @field:Size(min = 2, max = 120, message = "name debe tener entre 2 y 120 caracteres")
    val name: String?,

    @field:NotBlank(message = "email es obligatorio")
    @field:Email(message = "email no tiene un formato válido")
    @field:Size(max = 160, message = "email no puede pasar de 160 caracteres")
    val email: String?,

    @field:NotBlank(message = "subject es obligatorio")
    @field:Size(min = 3, max = 160, message = "subject debe tener entre 3 y 160 caracteres")
    val subject: String?,

    @field:NotBlank(message = "message es obligatorio")
    @field:Size(min = 10, max = 2000, message = "message debe tener entre 10 y 2000 caracteres")
    val message: String?
)

// Respuesta al cliente cuando envía el formulario
data class ContactSentResponse(val id: Long, val createdAt: OffsetDateTime)

// GET /api/v1/contact  (datos de la clínica para los botones de correo, teléfono, WhatsApp y mapa)
data class ClinicInfoResponse(
    val name: String,
    val address: String,
    val schedule: String,
    val phone: String,
    val email: String,
    val latitude: Double,
    val longitude: Double
)

// GET /api/v1/contact/messages  (solo ADMIN)
data class ContactMessageResponse(
    val id: Long,
    val name: String,
    val email: String,
    val subject: String,
    val message: String,
    val read: Boolean,
    val createdAt: OffsetDateTime
)
