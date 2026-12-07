package com.upchiapas.kahu.auth

import com.upchiapas.kahu.domain.entity.UserRole
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class JwtServiceTest {

    private val jwtService = JwtService(
        secret = "test-secret-key-for-kahu-jwt-unit-tests-2026",
        expirationSeconds = 3600
    )

    @Test
    fun generatesAndValidatesTokenWithClaims() {
        val now = 1_765_000_000L
        val token = jwtService.generateToken(
            userId = 2L,
            email = "tutor@kahu.com",
            role = UserRole.CLIENT,
            nowEpoch = now
        )

        val claims = jwtService.parseAndValidate(token, nowEpoch = now + 10)
        assertNotNull(claims)
        assertEquals(2L, claims.userId)
        assertEquals("tutor@kahu.com", claims.email)
        assertEquals(UserRole.CLIENT, claims.role)
    }

    @Test
    fun rejectsTamperedSignature() {
        val now = 1_765_000_000L
        val token = jwtService.generateToken(1L, "admin@kahu.com", UserRole.ADMIN, nowEpoch = now)
        val tampered = token.dropLast(2) + "xx"

        assertNull(jwtService.parseAndValidate(tampered, nowEpoch = now + 10))
    }

    @Test
    fun rejectsExpiredToken() {
        val now = 1_765_000_000L
        val token = jwtService.generateToken(1L, "admin@kahu.com", UserRole.ADMIN, nowEpoch = now)

        assertNull(jwtService.parseAndValidate(token, nowEpoch = now + 4000))
    }
}
