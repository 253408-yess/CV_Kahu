package com.upchiapas.kahu.features.notifications.domain.usecase

import com.upchiapas.kahu.features.notifications.domain.repository.DeviceRepository
import com.upchiapas.kahu.features.notifications.domain.repository.FcmTokenProvider
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

/**
 * Registra este teléfono en la API para recibir avisos. Se llama después de iniciar sesión.
 * Si todavía no hay token de Firebase, no hace nada y devuelve éxito.
 */
class RegisterDeviceUseCase @Inject constructor(
    private val tokenProvider: FcmTokenProvider,
    private val repository: DeviceRepository
) {
    suspend operator fun invoke(): Result<Unit> =
        try {
            val token = tokenProvider.currentToken()
            if (token != null) repository.register(token)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
}
