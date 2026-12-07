package com.upchiapas.kahu.notifications

import com.google.firebase.messaging.AndroidConfig
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingException
import com.google.firebase.messaging.Message
import com.google.firebase.messaging.MessagingErrorCode
import com.upchiapas.kahu.domain.entity.UserRole
import com.upchiapas.kahu.domain.repository.DeviceTokenRepository
import com.upchiapas.kahu.domain.repository.UserRepository
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.ObjectProvider
import org.springframework.stereotype.Service

/**
 * Contrato para envío de notificaciones push desde el servidor (DIP).
 */
interface NotificationDispatcher {
    fun notifyUser(userId: Long, title: String, body: String, data: Map<String, String> = emptyMap())
    fun notifyAdmins(title: String, body: String, data: Map<String, String> = emptyMap())
}

@Service
class FirebaseNotificationDispatcher(
    private val deviceTokens: DeviceTokenRepository,
    private val users: UserRepository,
    private val firebaseMessagingProvider: ObjectProvider<FirebaseMessaging>
) : NotificationDispatcher {

    private val logger = LoggerFactory.getLogger(FirebaseNotificationDispatcher::class.java)

    override fun notifyUser(userId: Long, title: String, body: String, data: Map<String, String>) {
        val user = users.findById(userId).orElse(null) ?: return
        if (!user.notificationsEnabled) return

        val tokens = deviceTokens.findByUserId(userId)
        if (tokens.isEmpty()) {
            logger.info("[FCM-PENDING] Usuario {} sin tokens registrados -> '{}' : '{}'", userId, title, body)
            return
        }

        val messaging = firebaseMessagingProvider.ifAvailable
        if (messaging == null) {
            tokens.forEach { device ->
                logger.info(
                    "[FCM-SIMULATED] token={}... title='{}' body='{}' data={}",
                    device.fcmToken.take(12),
                    title,
                    body,
                    data
                )
            }
            return
        }

        val payload = buildMap {
            putAll(data)
            put("title", title)
            put("body", body)
            putIfAbsent("screen", "appointments")
        }

        tokens.forEach { device ->
            val message = Message.builder()
                .setToken(device.fcmToken)
                .putAllData(payload)
                .setAndroidConfig(
                    AndroidConfig.builder()
                        .setPriority(AndroidConfig.Priority.HIGH)
                        .build()
                )
                .build()

            try {
                val messageId = messaging.send(message)
                logger.info(
                    "[FCM-SENT] userId={} messageId={} title='{}'",
                    userId,
                    messageId,
                    title
                )
            } catch (ex: FirebaseMessagingException) {
                logger.warn(
                    "[FCM-ERROR] userId={} code={} msg={}",
                    userId,
                    ex.messagingErrorCode,
                    ex.message
                )
                if (ex.messagingErrorCode == MessagingErrorCode.UNREGISTERED ||
                    ex.messagingErrorCode == MessagingErrorCode.INVALID_ARGUMENT
                ) {
                    device.id?.let { deviceTokens.deleteById(it) }
                }
            } catch (ex: Exception) {
                logger.error("[FCM-ERROR] Error inesperado enviando push a userId={}: {}", userId, ex.message)
            }
        }
    }

    override fun notifyAdmins(title: String, body: String, data: Map<String, String>) {
        users.findByRole(UserRole.ADMIN).forEach { admin ->
            admin.id?.let { notifyUser(it, title, body, data) }
        }
    }
}
