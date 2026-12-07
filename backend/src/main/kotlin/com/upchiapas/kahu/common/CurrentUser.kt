package com.upchiapas.kahu.common

import com.upchiapas.kahu.domain.entity.UserRole
import com.upchiapas.kahu.domain.repository.UserRepository
import jakarta.servlet.http.HttpServletRequest
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Component

// Quién está haciendo la petición. Los servicios solo conocen esta interfaz.
data class CurrentUser(val id: Long, val role: UserRole)

interface CurrentUserProvider {
    fun current(): CurrentUser
}

// TEMPORAL (solo desarrollo): lee el usuario del encabezado X-Debug-User-Id.
// Se reemplaza por la implementación con JWT cuando Lali termine auth.
@Component
class HeaderCurrentUserProvider(
    private val users: UserRepository,
    private val request: HttpServletRequest
) : CurrentUserProvider {

    override fun current(): CurrentUser {
        val id = request.getHeader("X-Debug-User-Id")?.toLongOrNull()
            ?: throw ApiException(HttpStatus.UNAUTHORIZED, "Falta el encabezado X-Debug-User-Id")
        val user = users.findById(id).orElse(null)
            ?: throw ApiException(HttpStatus.UNAUTHORIZED, "El usuario no existe")
        return CurrentUser(user.id!!, user.role)
    }
}
