package com.upchiapas.kahu.common

import com.upchiapas.kahu.domain.entity.UserRole
import org.springframework.http.HttpStatus
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component

// Quién está haciendo la petición. Los servicios solo conocen esta interfaz.
data class CurrentUser(val id: Long, val role: UserRole)

interface CurrentUserProvider {
    fun current(): CurrentUser
}

/**
 * Obtiene el usuario autenticado desde el SecurityContext poblado por JwtAuthenticationFilter.
 */
@Component
class SecurityCurrentUserProvider : CurrentUserProvider {

    override fun current(): CurrentUser {
        val principal = SecurityContextHolder.getContext().authentication?.principal
        return principal as? CurrentUser
            ?: throw ApiException(HttpStatus.UNAUTHORIZED, "No autenticado: inicia sesión con tu token Bearer")
    }
}
