package com.upchiapas.kahu.features.notifications.data.repository

import com.google.firebase.messaging.FirebaseMessaging
import com.upchiapas.kahu.features.notifications.domain.repository.FcmTokenProvider
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

/**
 * Obtiene el token de registro FCM real del dispositivo.
 * Si todavía no se ha colocado google-services.json, devuelve null sin romper la app.
 */
@Singleton
class FirebaseFcmTokenProvider @Inject constructor() : FcmTokenProvider {

    override suspend fun currentToken(): String? = suspendCancellableCoroutine { cont ->
        try {
            FirebaseMessaging.getInstance().token
                .addOnSuccessListener { token ->
                    if (cont.isActive) cont.resume(token)
                }
                .addOnFailureListener {
                    if (cont.isActive) cont.resume(null)
                }
        } catch (_: IllegalStateException) {
            if (cont.isActive) cont.resume(null)
        }
    }
}
