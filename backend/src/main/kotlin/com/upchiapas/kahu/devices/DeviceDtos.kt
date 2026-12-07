package com.upchiapas.kahu.devices

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import java.time.OffsetDateTime

// POST /api/v1/devices  (Android lo envía al iniciar sesión)
data class RegisterDeviceRequest(
    @field:NotBlank(message = "fcmToken es obligatorio")
    @field:Size(max = 512, message = "fcmToken no puede pasar de 512 caracteres")
    val fcmToken: String?,

    @field:Pattern(regexp = "^ANDROID$", message = "platform debe ser ANDROID")
    val platform: String? = "ANDROID"
)

data class DeviceResponse(
    val id: Long,
    val platform: String,
    val updatedAt: OffsetDateTime
)
