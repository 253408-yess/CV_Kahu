package com.upchiapas.kahu.core.hardware.biometric.domain.usecase

import android.content.Context
import com.upchiapas.kahu.core.hardware.biometric.domain.model.BiometricResult
import com.upchiapas.kahu.core.hardware.biometric.domain.repository.BiometricRepository
import javax.inject.Inject

class AuthenticateWithBiometricUseCase @Inject constructor(
    private val repository: BiometricRepository
) {
    fun isAvailable(): Boolean = repository.isBiometricAvailable()

    suspend operator fun invoke(activityContext: Context): BiometricResult {
        if (!repository.isBiometricAvailable()) {
            return BiometricResult.NotAvailable
        }
        return repository.authenticate(
            activityContext = activityContext,
            title = "Confirma tu identidad",
            subtitle = "Toca el sensor de huella para entrar a Kahú"
        )
    }
}
