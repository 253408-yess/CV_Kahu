package com.upchiapas.kahu.auth

import com.upchiapas.kahu.domain.entity.UserRole
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.time.Instant
import java.util.Base64
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service

data class JwtClaims(
    val userId: Long,
    val email: String,
    val role: UserRole,
    val expiresAtEpochSeconds: Long
)

/**
 * Servicio estándar JWT (HS256 / RFC 7519) sin dependencias externas adicionales.
 */
@Service
class JwtService(
    @Value("\${kahu.jwt.secret}") private val secret: String,
    @Value("\${kahu.jwt.expiration-seconds:604800}") private val expirationSeconds: Long
) {
    private val encoder = Base64.getUrlEncoder().withoutPadding()
    private val decoder = Base64.getUrlDecoder()

    fun generateToken(userId: Long, email: String, role: UserRole, nowEpoch: Long = Instant.now().epochSecond): String {
        val headerJson = """{"alg":"HS256","typ":"JWT"}"""
        val exp = nowEpoch + expirationSeconds
        val payloadJson =
            """{"sub":$userId,"email":"${escapeJson(email)}","role":"${role.name}","iat":$nowEpoch,"exp":$exp}"""

        val headerB64 = encoder.encodeToString(headerJson.toByteArray(StandardCharsets.UTF_8))
        val payloadB64 = encoder.encodeToString(payloadJson.toByteArray(StandardCharsets.UTF_8))
        val signingInput = "$headerB64.$payloadB64"
        val signatureB64 = encoder.encodeToString(sign(signingInput))
        return "$signingInput.$signatureB64"
    }

    fun parseAndValidate(token: String, nowEpoch: Long = Instant.now().epochSecond): JwtClaims? {
        val parts = token.split('.')
        if (parts.size != 3) return null

        val signingInput = "${parts[0]}.${parts[1]}"
        val expectedSig = sign(signingInput)
        val providedSig = runCatching { decoder.decode(parts[2]) }.getOrNull() ?: return null
        if (!MessageDigest.isEqual(expectedSig, providedSig)) return null

        val payloadJson = runCatching {
            String(decoder.decode(parts[1]), StandardCharsets.UTF_8)
        }.getOrNull() ?: return null

        val sub = extractLong(payloadJson, "sub") ?: return null
        val exp = extractLong(payloadJson, "exp") ?: return null
        if (exp <= nowEpoch) return null

        val email = extractString(payloadJson, "email") ?: return null
        val roleStr = extractString(payloadJson, "role") ?: return null
        val role = runCatching { UserRole.valueOf(roleStr) }.getOrNull() ?: return null

        return JwtClaims(userId = sub, email = email, role = role, expiresAtEpochSeconds = exp)
    }

    private fun sign(data: String): ByteArray {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(secret.toByteArray(StandardCharsets.UTF_8), "HmacSHA256"))
        return mac.doFinal(data.toByteArray(StandardCharsets.UTF_8))
    }

    private fun escapeJson(value: String): String =
        value.replace("\\", "\\\\").replace("\"", "\\\"")

    private fun extractLong(json: String, key: String): Long? =
        Regex(""""$key"\s*:\s*(\d+)""").find(json)?.groupValues?.get(1)?.toLongOrNull()

    private fun extractString(json: String, key: String): String? =
        Regex(""""$key"\s*:\s*"((?:\\.|[^"\\])*)"""").find(json)?.groupValues?.get(1)
            ?.replace("\\\"", "\"")
            ?.replace("\\\\", "\\")
}
