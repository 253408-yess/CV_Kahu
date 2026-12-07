package com.upchiapas.kahu.notifications

import com.upchiapas.kahu.domain.entity.UserRole
import com.upchiapas.kahu.domain.repository.DeviceTokenRepository
import com.upchiapas.kahu.domain.repository.UserRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

/**
 * Contrato para envío de notificaciones push desde el servidor (DIP).
 * Cuando se agregue la cuenta de servicio de Firebase Admin SDK, solo se sustituye esta implementación.
 */
interface NotificationDispatcher {
    fun notifyUser(userId: Long, title: String, body: String, data: Map<String, String> = emptyMap())
    fun notifyAdmins(title: String, body: String, data: Map<String, String> = emptyMap())
}

@Service
class LoggingFcmNotificationDispatcher(
    private val deviceTokens: DeviceTokenRepository,
    private val users: UserRepository
) : NotificationDispatcher {

    private val logger = LoggerFactory.getLogger(LoggingFcmNotificationDispatcher::class.java)

    override fun notifyUser(userId: Long, title: String, body: String, data: Map<String, String>) {
        val user = users.findById(userId).orElse(null) ?: return
        if (!user.notificationsEnabled) return

        val tokens = deviceTokens.findByUserId(userId)
        if (tokens.isEmpty()) {
            logger.info("[FCM-PENDING] Usuario {} sin tokens registrados -> '{}' : '{}'", userId, title, body)
            return
        }
        tokens.forEach { device ->
            logger.info(
                "[FCM-DISPATCH] token={}... title='{}' body='{}' data={}",
                device.fcmToken.take(12),
                title,
                body,
                data
            )
        }
    }

    override fun notifyAdmins(title: String, body: String, data: Map<String, String>) {
        users.findByRole(UserRole.ADMIN).forEach { admin ->
            admin.id?.let { notifyUser(it, title, body, data) }
        }
    }
}
