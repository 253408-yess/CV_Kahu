package com.upchiapas.kahu.core.hardware.biometric.domain.repository

import android.content.Context
import com.upchiapas.kahu.core.hardware.biometric.domain.model.BiometricResult

interface BiometricRepository {
    fun isBiometricAvailable(): Boolean
    suspend fun authenticate(
        activityContext: Context,
        title: String,
        subtitle: String
    ): BiometricResult
}
