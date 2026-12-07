package com.upchiapas.kahu.features.medicalrecords.data.datasources.remote.models

import kotlinx.serialization.Serializable

@Serializable
data class CreateMedicalRecordRequestDto(
    val appointmentId: Long? = null,
    val recordType: String = "CONSULTATION",
    val reason: String,
    val diagnosis: String,
    val treatment: String,
    val weightKg: String = "",
    val nextCheckupNote: String? = null
)

@Serializable
data class MedicalRecordResponseDto(
    val id: Long,
    val petId: Long,
    val appointmentId: Long? = null,
    val vetName: String? = null,
    val recordType: String = "CONSULTATION",
    val reason: String,
    val diagnosis: String,
    val treatment: String,
    val weightKg: String = "",
    val nextCheckupNote: String? = null,
    val recordedAt: String = ""
)
