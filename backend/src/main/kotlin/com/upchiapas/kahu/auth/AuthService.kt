package com.upchiapas.kahu.auth

import com.upchiapas.kahu.common.ApiException
import com.upchiapas.kahu.common.CurrentUser
import com.upchiapas.kahu.domain.entity.UserEntity
import com.upchiapas.kahu.domain.entity.UserRole
import com.upchiapas.kahu.domain.repository.UserRepository
import org.springframework.http.HttpStatus
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class AuthService(
    private val users: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtService: JwtService
) {

    @Transactional
    fun register(request: RegisterRequest): AuthResponse {
        val cleanEmail = request.email.trim().lowercase()
        if (users.existsByEmailIgnoreCase(cleanEmail)) {
            throw ApiException(HttpStatus.CONFLICT, "Ya existe una cuenta registrada con ese correo")
        }

        // El registro público siempre crea cuentas con rol CLIENT (tutor)
        val saved = users.saveAndFlush(
            UserEntity(
                fullName = request.fullName.trim(),
                email = cleanEmail,
                phone = request.phone.trim(),
                passwordHash = passwordEncoder.encode(request.password)!!,
                role = UserRole.CLIENT
            )
        )
        return buildAuthResponse(saved)
    }

    @Transactional(readOnly = true)
    fun login(request: LoginRequest): AuthResponse {
        val cleanEmail = request.email.trim().lowercase()
        val user = users.findByEmailIgnoreCase(cleanEmail)
            ?: throw ApiException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos")

        if (!passwordEncoder.matches(request.password, user.passwordHash)) {
            throw ApiException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos")
        }
        return buildAuthResponse(user)
    }

    @Transactional(readOnly = true)
    fun getProfile(currentUser: CurrentUser): UserProfileResponse {
        val user = users.findById(currentUser.id).orElse(null)
            ?: throw ApiException(HttpStatus.NOT_FOUND, "Usuario no encontrado")
        return user.toProfileResponse()
    }

    @Transactional
    fun updateProfile(currentUser: CurrentUser, request: UpdateProfileRequest): UserProfileResponse {
        val user = users.findById(currentUser.id).orElse(null)
            ?: throw ApiException(HttpStatus.NOT_FOUND, "Usuario no encontrado")

        request.fullName?.trim()?.takeIf { it.isNotEmpty() }?.let { user.fullName = it }
        request.phone?.trim()?.takeIf { it.isNotEmpty() }?.let { user.phone = it }
        request.notificationsEnabled?.let { user.notificationsEnabled = it }
        request.biometricEnabled?.let { user.biometricEnabled = it }

        return users.saveAndFlush(user).toProfileResponse()
    }

    private fun buildAuthResponse(user: UserEntity): AuthResponse {
        val token = jwtService.generateToken(user.id!!, user.email, user.role)
        return AuthResponse(accessToken = token, user = user.toProfileResponse())
    }
}

private fun UserEntity.toProfileResponse() = UserProfileResponse(
    id = id!!,
    fullName = fullName,
    email = email,
    phone = phone,
    role = role,
    notificationsEnabled = notificationsEnabled,
    biometricEnabled = biometricEnabled
)
