package com.upchiapas.kahu.features.auth.data.datasources.remote.models

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequestDto(
    val email: String,
    val password: String
)

@Serializable
data class RegisterRequestDto(
    val fullName: String,
    val email: String,
    val phone: String,
    val password: String
)

@Serializable
data class UserProfileDto(
    val id: Long,
    val fullName: String,
    val email: String,
    val phone: String,
    val role: String,
    val notificationsEnabled: Boolean = true,
    val biometricEnabled: Boolean = true
)

@Serializable
data class AuthResponseDto(
    val accessToken: String,
    val tokenType: String = "Bearer",
    val user: UserProfileDto
)
