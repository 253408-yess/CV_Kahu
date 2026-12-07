package com.upchiapas.kahu.features.notifications.domain.usecase

import com.upchiapas.kahu.features.notifications.domain.repository.DeviceRepository
import com.upchiapas.kahu.features.notifications.domain.repository.FcmTokenProvider
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

/**
 * Da de baja este teléfono en la API. Debe llamarse ANTES de limpiar la sesión,
 * porque la API necesita saber quién es el usuario.
 */
class UnregisterDeviceUseCase @Inject constructor(
    private val tokenProvider: FcmTokenProvider,
    private val repository: DeviceRepository
) {
    suspend operator fun invoke(): Result<Unit> =
        try {
            val token = tokenProvider.currentToken()
            if (token != null) repository.unregister(token)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
}
