package com.upchiapas.kahu.core.notifications

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.upchiapas.kahu.core.datastore.SessionPreferences
import com.upchiapas.kahu.features.notifications.domain.repository.DeviceRepository
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Servicio FCM que recibe notificaciones push (en primer y segundo plano)
 * y actualiza el token del dispositivo en el backend cuando Firebase lo rota.
 */
@AndroidEntryPoint
class KahuMessagingService : FirebaseMessagingService() {

    @Inject
    lateinit var deviceRepository: DeviceRepository

    @Inject
    lateinit var sessionPreferences: SessionPreferences

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onMessageReceived(message: RemoteMessage) {
        val title = message.data["title"]
            ?: message.notification?.title
            ?: "Kahú"
        val body = message.data["body"]
            ?: message.notification?.body
            ?: return
        val screen = message.data["screen"] ?: KahuNotifications.SCREEN_APPOINTMENTS
        val notificationId = message.messageId?.hashCode() ?: System.currentTimeMillis().toInt()
        KahuNotifications.show(this, notificationId, title, body, screen)
    }

    override fun onNewToken(token: String) {
        if (sessionPreferences.getAccessToken().isNullOrBlank()) return
        serviceScope.launch {
            runCatching { deviceRepository.register(token) }
        }
    }
}
