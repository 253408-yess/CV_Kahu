package com.upchiapas.kahu.core.network

import com.upchiapas.kahu.core.datastore.SessionPreferences
import javax.inject.Inject
import javax.inject.Singleton
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Adjunta "Authorization: Bearer <token>" cuando existe un JWT guardado en sesión.
 * Como respaldo de desarrollo (cuando se usan cuentas locales sin JWT), envía X-Debug-User-Id.
 */
@Singleton
class TemporaryIdentityInterceptor @Inject constructor(
    private val session: SessionPreferences,
    private val sessionEventBus: SessionEventBus
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val builder = original.newBuilder()
        val token = session.getAccessToken()
        if (!token.isNullOrBlank()) {
            builder.header("Authorization", "Bearer $token")
        } else {
            val email = session.getSavedUser()?.email?.trim()?.lowercase()
            val userId = email?.let { SEED_USER_IDS[it] }
            if (userId != null) {
                builder.header("X-Debug-User-Id", userId.toString())
            }
        }
        val response = chain.proceed(builder.build())
        val isAuthEndpoint = original.url.encodedPath.contains("/api/v1/auth/")
        if (response.code == 401 && !isAuthEndpoint && !token.isNullOrBlank()) {
            session.clearSession()
            sessionEventBus.notifyUnauthorized()
        }
        return response
    }

    private companion object {
        val SEED_USER_IDS = mapOf(
            "admin@kahu.com" to 1L,
            "tutor@kahu.com" to 2L,
            "ana.torres@correo.com" to 3L
        )
    }
}
