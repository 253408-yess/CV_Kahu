package com.upchiapas.kahu.auth

import com.upchiapas.kahu.domain.entity.UserRole
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class LoginRequest(
    @field:NotBlank(message = "El correo es obligatorio")
    @field:Email(message = "El correo no es válido")
    val email: String = "",

    @field:NotBlank(message = "La contraseña es obligatoria")
    val password: String = ""
)

data class RegisterRequest(
    @field:NotBlank(message = "El nombre completo es obligatorio")
    @field:Size(min = 3, max = 120, message = "El nombre debe tener entre 3 y 120 caracteres")
    val fullName: String = "",

    @field:NotBlank(message = "El correo es obligatorio")
    @field:Email(message = "El correo no es válido")
    val email: String = "",

    @field:NotBlank(message = "El teléfono es obligatorio")
    @field:Size(min = 7, max = 30, message = "Escribe un teléfono válido")
    val phone: String = "",

    @field:NotBlank(message = "La contraseña es obligatoria")
    @field:Size(min = 6, max = 100, message = "La contraseña debe tener al menos 6 caracteres")
    val password: String = ""
)

data class UpdateProfileRequest(
    @field:Size(min = 3, max = 120, message = "El nombre debe tener entre 3 y 120 caracteres")
    val fullName: String? = null,

    @field:Size(min = 7, max = 30, message = "Escribe un teléfono válido")
    val phone: String? = null,

    val notificationsEnabled: Boolean? = null,
    val biometricEnabled: Boolean? = null
)

data class UserProfileResponse(
    val id: Long,
    val fullName: String,
    val email: String,
    val phone: String,
    val role: UserRole,
    val notificationsEnabled: Boolean,
    val biometricEnabled: Boolean
)

data class AuthResponse(
    val accessToken: String,
    val tokenType: String = "Bearer",
    val user: UserProfileResponse
)
