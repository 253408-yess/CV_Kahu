package com.upchiapas.kahu.features.contact.domain.model

import com.upchiapas.kahu.core.hardware.location.domain.model.GeoPoint

data class ClinicInfo(
    val name: String,
    val address: String,
    val schedule: String,
    val phone: String,
    val email: String,
    val location: GeoPoint
)

data class ContactMessage(
    val senderName: String,
    val senderEmail: String,
    val subject: String,
    val body: String
)
