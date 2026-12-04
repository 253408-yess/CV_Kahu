package com.upchiapas.kahu.core.hardware.biometric.data

import android.content.Context
import android.content.pm.PackageManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import com.upchiapas.kahu.core.hardware.biometric.domain.model.BiometricResult
import com.upchiapas.kahu.core.hardware.biometric.domain.repository.BiometricRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

@Singleton
class AndroidBiometricRepository @Inject constructor(
    @ApplicationContext private val appContext: Context
) : BiometricRepository {

    override fun isBiometricAvailable(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return false
        val pm = appContext.packageManager
        return pm.hasSystemFeature(PackageManager.FEATURE_FINGERPRINT) ||
            (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                (pm.hasSystemFeature(PackageManager.FEATURE_FACE) ||
                    pm.hasSystemFeature(PackageManager.FEATURE_IRIS)))
    }

    override suspend fun authenticate(
        activityContext: Context,
        title: String,
        subtitle: String
    ): BiometricResult {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            return BiometricResult.NotAvailable
        }

        return suspendCancellableCoroutine { continuation ->
            val cancellationSignal = CancellationSignal()
            continuation.invokeOnCancellation { cancellationSignal.cancel() }

            val executor = ContextCompat.getMainExecutor(activityContext)
            val prompt = BiometricPrompt.Builder(activityContext)
                .setTitle(title)
                .setSubtitle(subtitle)
                .setNegativeButton("Usar contraseña", executor) { _, _ ->
                    if (continuation.isActive) continuation.resume(BiometricResult.Cancelled)
                }
                .build()

            try {
                prompt.authenticate(
                    cancellationSignal,
                    executor,
                    object : BiometricPrompt.AuthenticationCallback() {
                        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                            if (continuation.isActive) continuation.resume(BiometricResult.Success)
                        }

                        override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                            if (continuation.isActive) {
                                val res = if (errorCode == BiometricPrompt.BIOMETRIC_ERROR_USER_CANCELED ||
                                    errorCode == BiometricPrompt.BIOMETRIC_ERROR_CANCELED
                                ) {
                                    BiometricResult.Cancelled
                                } else {
                                    BiometricResult.Error(errString.toString())
                                }
                                continuation.resume(res)
                            }
                        }

                        override fun onAuthenticationFailed() {
                            // El sistema permite reintentar antes de disparar error.
                        }
                    }
                )
            } catch (e: Exception) {
                if (continuation.isActive) {
                    continuation.resume(
                        BiometricResult.Error(e.message ?: "No se pudo abrir el sensor biométrico")
                    )
                }
            }
        }
    }
}
