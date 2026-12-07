package com.upchiapas.kahu.features.contact.domain.usecase

import com.upchiapas.kahu.features.contact.domain.model.ClinicInfo
import com.upchiapas.kahu.features.contact.domain.repository.ContactRepository
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

/** Pide a la API los datos actuales de la clínica. Si falla, la pantalla se queda con los últimos conocidos. */
class RefreshClinicInfoUseCase @Inject constructor(
    private val repository: ContactRepository
) {
    suspend operator fun invoke(): Result<ClinicInfo> =
        try {
            Result.success(repository.refreshClinicInfo())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
}
