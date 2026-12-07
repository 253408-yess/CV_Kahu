package com.upchiapas.kahu.auth

import com.upchiapas.kahu.common.CurrentUser
import com.upchiapas.kahu.domain.repository.UserRepository
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class JwtAuthenticationFilter(
    private val jwtService: JwtService,
    private val users: UserRepository,
    @Value("\${kahu.security.allow-debug-header:false}") private val allowDebugHeader: Boolean
) : OncePerRequestFilter() {

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val principal = resolveFromBearer(request) ?: resolveFromDebugHeader(request)
        if (principal != null) {
            val auth = UsernamePasswordAuthenticationToken(
                principal,
                null,
                listOf(SimpleGrantedAuthority("ROLE_${principal.role.name}"))
            )
            SecurityContextHolder.getContext().authentication = auth
        }
        filterChain.doFilter(request, response)
    }

    private fun resolveFromBearer(request: HttpServletRequest): CurrentUser? {
        val header = request.getHeader("Authorization") ?: return null
        if (!header.startsWith("Bearer ", ignoreCase = true)) return null
        val token = header.substring(7).trim()
        if (token.isEmpty()) return null
        val claims = jwtService.parseAndValidate(token) ?: return null
        return CurrentUser(claims.userId, claims.role)
    }

    private fun resolveFromDebugHeader(request: HttpServletRequest): CurrentUser? {
        if (!allowDebugHeader) return null
        val id = request.getHeader("X-Debug-User-Id")?.toLongOrNull() ?: return null
        val user = users.findById(id).orElse(null) ?: return null
        return CurrentUser(user.id!!, user.role)
    }
}
