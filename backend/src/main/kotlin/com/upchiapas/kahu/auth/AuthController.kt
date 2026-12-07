package com.upchiapas.kahu.auth

import com.upchiapas.kahu.common.CurrentUserProvider
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1")
class AuthController(
    private val service: AuthService,
    private val currentUser: CurrentUserProvider
) {

    @PostMapping("/auth/register")
    fun register(@Valid @RequestBody request: RegisterRequest): ResponseEntity<AuthResponse> =
        ResponseEntity.status(HttpStatus.CREATED).body(service.register(request))

    @PostMapping("/auth/login")
    fun login(@Valid @RequestBody request: LoginRequest): AuthResponse =
        service.login(request)

    @GetMapping("/users/me")
    fun me(): UserProfileResponse =
        service.getProfile(currentUser.current())

    @PatchMapping("/users/me")
    fun updateMe(@Valid @RequestBody request: UpdateProfileRequest): UserProfileResponse =
        service.updateProfile(currentUser.current(), request)
}
