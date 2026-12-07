package com.upchiapas.kahu.notifications

import com.google.auth.oauth2.GoogleCredentials
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.messaging.FirebaseMessaging
import java.io.File
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * Inicializa Firebase Admin SDK cuando existe el archivo JSON de cuenta de servicio.
 * Si todavía no se monta el archivo, arranca sin fallar en modo simulación (logs).
 */
@Configuration
class FirebaseConfig(
    @Value("\${kahu.firebase.credentials-path:/app/secrets/firebase-service-account.json}")
    private val credentialsPath: String
) {
    private val logger = LoggerFactory.getLogger(FirebaseConfig::class.java)

    @Bean
    fun firebaseMessaging(): FirebaseMessaging? {
        val file = File(credentialsPath)
        if (!file.exists() || !file.isFile) {
            logger.warn(
                "[FCM] Archivo de credenciales no encontrado en '{}'. " +
                    "Las notificaciones funcionarán en modo log hasta subir firebase-service-account.json.",
                credentialsPath
            )
            return null
        }

        return try {
            val app = if (FirebaseApp.getApps().isEmpty()) {
                file.inputStream().use { stream ->
                    val options = FirebaseOptions.builder()
                        .setCredentials(GoogleCredentials.fromStream(stream))
                        .build()
                    FirebaseApp.initializeApp(options)
                }
            } else {
                FirebaseApp.getInstance()
            }
            logger.info("[FCM] Firebase Admin SDK inicializado correctamente desde '{}'", credentialsPath)
            FirebaseMessaging.getInstance(app)
        } catch (ex: Exception) {
            logger.error("[FCM] No se pudo inicializar Firebase Admin SDK: {}", ex.message, ex)
            null
        }
    }
}
