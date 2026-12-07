package com.upchiapas.kahu.features.contact.data.remote.dto

import kotlinx.serialization.Serializable

/** DTOs de la API. No salen de la capa data: el resto de la app usa los modelos de domain. */

@Serializable
data class ClinicInfoDto(
    val name: String,
    val address: String,
    val schedule: String,
    val phone: String,
    val email: String,
    val latitude: Double,
    val longitude: Double
)

@Serializable
data class ContactRequestDto(
    val name: String,
    val email: String,
    val subject: String,
    val message: String
)

@Serializable
data class ContactSentDto(
    val id: Long,
    val createdAt: String
)
