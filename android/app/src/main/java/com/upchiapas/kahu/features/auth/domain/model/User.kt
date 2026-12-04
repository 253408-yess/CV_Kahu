package com.upchiapas.kahu.features.auth.domain.model

enum class UserRole { CLIENT, ADMIN }

data class User(
    val name: String,
    val email: String,
    val phone: String = "961 000 0000",
    val role: UserRole
)
