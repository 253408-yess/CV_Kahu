package com.upchiapas.kahu.features.auth.presentation.viewmodels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kahu.core.datastore.SessionPreferences
import com.upchiapas.kahu.core.hardware.biometric.domain.model.BiometricResult
import com.upchiapas.kahu.core.hardware.biometric.domain.usecase.AuthenticateWithBiometricUseCase
import com.upchiapas.kahu.features.auth.domain.model.User
import com.upchiapas.kahu.features.auth.domain.repository.AuthRepository
import com.upchiapas.kahu.features.auth.domain.usecase.LoginUseCase
import com.upchiapas.kahu.features.auth.domain.usecase.RegisterUseCase
import com.upchiapas.kahu.features.auth.presentation.screens.LoginUiState
import com.upchiapas.kahu.features.auth.presentation.screens.ProfileUiState
import com.upchiapas.kahu.features.auth.presentation.screens.RegisterUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val registerUseCase: RegisterUseCase,
    private val authRepository: AuthRepository,
    private val sessionPreferences: SessionPreferences,
    private val authenticateWithBiometricUseCase: AuthenticateWithBiometricUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        LoginUiState(
            canUseBiometric = sessionPreferences.isBiometricEnabled()
        )
    )
    val uiState = _uiState.asStateFlow()

    private val _registerState = MutableStateFlow(RegisterUiState())
    val registerState = _registerState.asStateFlow()

    private val _profileState = MutableStateFlow(
        ProfileUiState(
            user = authRepository.getCurrentSession(),
            biometricEnabled = sessionPreferences.isBiometricEnabled(),
            notificationsEnabled = sessionPreferences.isNotificationsEnabled()
        )
    )
    val profileState = _profileState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, error = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, error = null) }
    }

    fun fillDemoCredentials(email: String, password: String) {
        _uiState.update { it.copy(email = email, password = password, error = null) }
    }

    fun onLoginClick() {
        val state = _uiState.value
        if (state.isLoading) return

        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            loginUseCase(state.email, state.password).fold(
                onSuccess = { user -> applyAuthenticatedUser(user) },
                onFailure = { error ->
                    _uiState.update { it.copy(isLoading = false, error = error.message) }
                }
            )
        }
    }

    fun onBiometricClick(activityContext: Context) {
        if (!sessionPreferences.isBiometricEnabled()) {
            _uiState.update { it.copy(error = "Activa 'Entrar con huella' desde tu perfil") }
            return
        }
        viewModelScope.launch {
            if (authenticateWithBiometricUseCase.isAvailable()) {
                when (val result = authenticateWithBiometricUseCase(activityContext)) {
                    is BiometricResult.Success -> loginSavedOrDefaultTutor()
                    is BiometricResult.Cancelled -> Unit
                    is BiometricResult.NotAvailable -> {
                        _uiState.update { it.copy(showBiometricSheet = true) }
                    }
                    is BiometricResult.Error -> {
                        // Si el emulador no tiene huellas enroladas, mostramos el diálogo visual de Figma
                        _uiState.update { it.copy(showBiometricSheet = true, error = null) }
                    }
                }
            } else {
                _uiState.update { it.copy(showBiometricSheet = true) }
            }
        }
    }

    fun onConfirmBiometricFallback() {
        _uiState.update { it.copy(showBiometricSheet = false) }
        loginSavedOrDefaultTutor()
    }

    fun onDismissBiometricSheet() {
        _uiState.update { it.copy(showBiometricSheet = false) }
    }

    private fun loginSavedOrDefaultTutor() {
        val saved = authRepository.getCurrentSession()
        if (saved != null) {
            applyAuthenticatedUser(saved)
        } else {
            viewModelScope.launch {
                loginUseCase("tutor@kahu.com", "123456").onSuccess { applyAuthenticatedUser(it) }
            }
        }
    }

    // Registro de tutor
    fun onRegisterNameChange(v: String) = _registerState.update { it.copy(fullName = v, error = null) }
    fun onRegisterEmailChange(v: String) = _registerState.update { it.copy(email = v, error = null) }
    fun onRegisterPhoneChange(v: String) = _registerState.update { it.copy(phone = v, error = null) }
    fun onRegisterPasswordChange(v: String) = _registerState.update { it.copy(password = v, error = null) }
    fun onRegisterConfirmChange(v: String) = _registerState.update { it.copy(confirmPassword = v, error = null) }

    fun onRegisterSubmit(onRegistered: () -> Unit) {
        val s = _registerState.value
        if (s.isLoading) return
        _registerState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            registerUseCase(s.fullName, s.email, s.phone, s.password, s.confirmPassword).fold(
                onSuccess = { user ->
                    _registerState.value = RegisterUiState()
                    applyAuthenticatedUser(user)
                    onRegistered()
                },
                onFailure = { err ->
                    _registerState.update { it.copy(isLoading = false, error = err.message) }
                }
            )
        }
    }

    // Perfil
    fun onToggleBiometric(enabled: Boolean) {
        sessionPreferences.setBiometricEnabled(enabled)
        _profileState.update { it.copy(biometricEnabled = enabled) }
        _uiState.update { it.copy(canUseBiometric = enabled) }
    }

    fun onToggleNotifications(enabled: Boolean) {
        sessionPreferences.setNotificationsEnabled(enabled)
        _profileState.update { it.copy(notificationsEnabled = enabled) }
    }

    fun onLogoutClick() {
        authRepository.logout()
        _uiState.value = LoginUiState(canUseBiometric = sessionPreferences.isBiometricEnabled())
        _profileState.update { it.copy(user = null) }
    }

    private fun applyAuthenticatedUser(user: User) {
        _uiState.update {
            it.copy(
                isLoading = false,
                password = "",
                error = null,
                user = user,
                showBiometricSheet = false
            )
        }
        _profileState.update {
            it.copy(
                user = user,
                biometricEnabled = sessionPreferences.isBiometricEnabled(),
                notificationsEnabled = sessionPreferences.isNotificationsEnabled()
            )
        }
    }
}
