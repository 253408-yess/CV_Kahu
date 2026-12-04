package com.upchiapas.kahu.features.auth.presentation.screens

import com.upchiapas.kahu.features.auth.domain.model.User

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val user: User? = null,
    val canUseBiometric: Boolean = false,
    val showBiometricSheet: Boolean = false
)

data class RegisterUiState(
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)

data class ProfileUiState(
    val user: User? = null,
    val biometricEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true
)
