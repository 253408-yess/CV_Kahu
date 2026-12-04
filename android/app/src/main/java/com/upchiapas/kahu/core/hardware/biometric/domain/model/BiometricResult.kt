package com.upchiapas.kahu.core.hardware.biometric.domain.model

sealed interface BiometricResult {
    data object Success : BiometricResult
    data class Error(val message: String) : BiometricResult
    data object Cancelled : BiometricResult
    data object NotAvailable : BiometricResult
}
