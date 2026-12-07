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
    private val session: SessionPreferences
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val builder = chain.request().newBuilder()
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
        return chain.proceed(builder.build())
    }

    private companion object {
        val SEED_USER_IDS = mapOf(
            "admin@kahu.com" to 1L,
            "tutor@kahu.com" to 2L,
            "ana.torres@correo.com" to 3L
        )
    }
}
