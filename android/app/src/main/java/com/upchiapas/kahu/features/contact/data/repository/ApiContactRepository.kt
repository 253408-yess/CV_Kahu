package com.upchiapas.kahu.features.contact.data.repository

import com.upchiapas.kahu.core.hardware.location.domain.model.GeoPoint
import com.upchiapas.kahu.core.network.ApiCallExecutor
import com.upchiapas.kahu.features.contact.data.mapper.toDomain
import com.upchiapas.kahu.features.contact.data.mapper.toRequest
import com.upchiapas.kahu.features.contact.data.remote.ContactApi
import com.upchiapas.kahu.features.contact.domain.model.ClinicInfo
import com.upchiapas.kahu.features.contact.domain.model.ContactMessage
import com.upchiapas.kahu.features.contact.domain.repository.ContactRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Contacto contra la API REST (GET y POST /api/v1/contact).
 *
 * getClinicInfo() es síncrono porque las pantallas lo leen al abrirse: devuelve el último dato
 * conocido (al inicio, los datos del seed). refreshClinicInfo() pide el dato real a la API
 * y lo guarda para la siguiente lectura.
 */
@Singleton
class ApiContactRepository @Inject constructor(
    private val api: ContactApi,
    private val executor: ApiCallExecutor
) : ContactRepository {

    @Volatile
    private var lastKnown: ClinicInfo = DEFAULT_CLINIC

    override fun getClinicInfo(): ClinicInfo = lastKnown

    override suspend fun refreshClinicInfo(): ClinicInfo {
        val fresh = executor.execute { api.getClinicInfo() }.toDomain()
        lastKnown = fresh
        return fresh
    }

    override suspend fun sendMessage(message: ContactMessage) {
        executor.execute { api.sendMessage(message.toRequest()) }
    }

    private companion object {
        val DEFAULT_CLINIC = ClinicInfo(
            name = "Veterinaria Kahú",
            address = "Blvd. Belisario Domínguez 1420, Tuxtla Gutiérrez, Chis.",
            schedule = "Lun a Sáb · 9:00 a 18:00",
            phone = "961 000 0000",
            email = "contacto@kahu.vet",
            location = GeoPoint(latitude = 16.7569, longitude = -93.1292)
        )
    }
}
