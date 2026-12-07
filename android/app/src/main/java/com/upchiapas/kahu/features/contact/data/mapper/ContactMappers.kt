package com.upchiapas.kahu.features.contact.data.mapper

import com.upchiapas.kahu.core.hardware.location.domain.model.GeoPoint
import com.upchiapas.kahu.features.contact.data.remote.dto.ClinicInfoDto
import com.upchiapas.kahu.features.contact.data.remote.dto.ContactRequestDto
import com.upchiapas.kahu.features.contact.domain.model.ClinicInfo
import com.upchiapas.kahu.features.contact.domain.model.ContactMessage

fun ClinicInfoDto.toDomain(): ClinicInfo = ClinicInfo(
    name = name,
    address = address,
    schedule = schedule,
    phone = phone,
    email = email,
    location = GeoPoint(latitude = latitude, longitude = longitude)
)

fun ContactMessage.toRequest(): ContactRequestDto = ContactRequestDto(
    name = senderName,
    email = senderEmail,
    subject = subject,
    message = body
)
