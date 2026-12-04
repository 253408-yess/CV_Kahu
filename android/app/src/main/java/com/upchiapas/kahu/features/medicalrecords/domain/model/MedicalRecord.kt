package com.upchiapas.kahu.features.medicalrecords.domain.model

enum class RecordType { CONSULTATION, VACCINE, DEWORMING }

data class MedicalRecord(
    val id: String,
    val petId: String,
    val dateShort: String,
    val title: String,
    val summary: String,
    val diagnosis: String,
    val treatment: String,
    val weightKg: String,
    val nextCheckup: String,
    val type: RecordType = RecordType.CONSULTATION
)
