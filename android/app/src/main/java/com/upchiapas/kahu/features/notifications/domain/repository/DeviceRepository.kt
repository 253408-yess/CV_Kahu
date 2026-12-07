package com.upchiapas.kahu.features.notifications.domain.repository

interface DeviceRepository {
    suspend fun register(fcmToken: String)
    suspend fun unregister(fcmToken: String)
}

/**
 * Entrega el token de Firebase Cloud Messaging de este teléfono.
 * Devuelve null mientras Firebase no esté configurado (ver docs/FCM.md).
 */
interface FcmTokenProvider {
    suspend fun currentToken(): String?
}
