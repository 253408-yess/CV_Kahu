package com.upchiapas.kahu.features.auth.data.repository

import com.upchiapas.kahu.core.datastore.SessionPreferences
import com.upchiapas.kahu.core.network.ApiCallExecutor
import com.upchiapas.kahu.features.auth.data.datasources.remote.api.AuthApi
import com.upchiapas.kahu.features.auth.data.datasources.remote.models.LoginRequestDto
import com.upchiapas.kahu.features.auth.data.datasources.remote.models.RegisterRequestDto
import com.upchiapas.kahu.features.auth.domain.model.User
import com.upchiapas.kahu.features.auth.domain.model.UserRole
import com.upchiapas.kahu.features.auth.domain.repository.AuthRepository
import com.upchiapas.kahu.features.notifications.domain.usecase.RegisterDeviceUseCase
import com.upchiapas.kahu.features.notifications.domain.usecase.UnregisterDeviceUseCase
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Singleton
class ApiAuthRepository @Inject constructor(
    private val api: AuthApi,
    private val callExecutor: ApiCallExecutor,
    private val sessionPreferences: SessionPreferences,
    private val registerDeviceUseCase: RegisterDeviceUseCase,
    private val unregisterDeviceUseCase: UnregisterDeviceUseCase
) : AuthRepository {

    private val backgroundScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override suspend fun login(email: String, password: String): User {
        val response = callExecutor.execute {
            api.login(LoginRequestDto(email = email.trim(), password = password))
        }
        val user = response.user.toDomain()
        sessionPreferences.saveAccessToken(response.accessToken)
        sessionPreferences.saveUser(user)
        sessionPreferences.setNotificationsEnabled(response.user.notificationsEnabled)
        sessionPreferences.setBiometricEnabled(response.user.biometricEnabled)
        backgroundScope.launch { runCatching { registerDeviceUseCase() } }
        return user
    }

    override suspend fun register(
        name: String,
        email: String,
        phone: String,
        password: String
    ): User {
        val response = callExecutor.execute {
            api.register(
                RegisterRequestDto(
                    fullName = name.trim(),
                    email = email.trim(),
                    phone = phone.trim(),
                    password = password
                )
            )
        }
        val user = response.user.toDomain()
        sessionPreferences.saveAccessToken(response.accessToken)
        sessionPreferences.saveUser(user)
        backgroundScope.launch { runCatching { registerDeviceUseCase() } }
        return user
    }

    override fun getCurrentSession(): User? = sessionPreferences.getSavedUser()

    override fun logout() {
        backgroundScope.launch {
            runCatching { unregisterDeviceUseCase() }
            sessionPreferences.clearSession()
        }
        sessionPreferences.clearSession()
    }

    private fun com.upchiapas.kahu.features.auth.data.datasources.remote.models.UserProfileDto.toDomain(): User {
        val parsedRole = runCatching { UserRole.valueOf(role.uppercase()) }.getOrDefault(UserRole.CLIENT)
        return User(name = fullName, email = email, phone = phone, role = parsedRole)
    }
}
