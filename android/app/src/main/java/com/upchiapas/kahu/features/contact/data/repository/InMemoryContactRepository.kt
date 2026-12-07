package com.upchiapas.kahu.features.contact.data.repository

import com.upchiapas.kahu.core.hardware.location.domain.model.GeoPoint
import com.upchiapas.kahu.features.contact.domain.model.ClinicInfo
import com.upchiapas.kahu.features.contact.domain.model.ContactMessage
import com.upchiapas.kahu.features.contact.domain.repository.ContactRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.delay

@Singleton
class InMemoryContactRepository @Inject constructor() : ContactRepository {

    private val sentMessages = mutableListOf<ContactMessage>()

    override fun getClinicInfo(): ClinicInfo = ClinicInfo(
        name = "Veterinaria Kahú",
        address = "Blvd. Belisario Domínguez 1420, Tuxtla Gutiérrez, Chis.",
        schedule = "Lun a Sáb · 9:00 a 18:00",
        phone = "961 000 0000",
        email = "contacto@kahu.vet",
        location = GeoPoint(latitude = 16.7569, longitude = -93.1292)
    )

    override suspend fun refreshClinicInfo(): ClinicInfo = getClinicInfo()

    override suspend fun sendMessage(message: ContactMessage) {
        delay(350)
        sentMessages.add(message)
    }
}
