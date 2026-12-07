package com.upchiapas.kahu.features.contact.domain.repository

import com.upchiapas.kahu.features.contact.domain.model.ClinicInfo
import com.upchiapas.kahu.features.contact.domain.model.ContactMessage

interface ContactRepository {
    fun getClinicInfo(): ClinicInfo
    suspend fun refreshClinicInfo(): ClinicInfo
    suspend fun sendMessage(message: ContactMessage)
}
