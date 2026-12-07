package com.upchiapas.kahu.features.notifications.data.repository

import com.upchiapas.kahu.features.notifications.domain.repository.FcmTokenProvider
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Proveedor temporal: todavía no hay proyecto de Firebase, así que no hay token.
 * Cuando se agregue google-services.json, se reemplaza por FirebaseFcmTokenProvider
 * (código listo en docs/FCM.md) cambiando una línea en NotificationsModule.
 */
@Singleton
class NoopFcmTokenProvider @Inject constructor() : FcmTokenProvider {
    override suspend fun currentToken(): String? = null
}
