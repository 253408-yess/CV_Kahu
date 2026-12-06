package com.upchiapas.kahu.features.auth.presentation.viewmodels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kahu.core.datastore.SessionPreferences
import com.upchiapas.kahu.core.hardware.biometric.domain.model.BiometricResult
import com.upchiapas.kahu.core.hardware.biometric.domain.usecase.AuthenticateWithBiometricUseCase
import com.upchiapas.kahu.features.auth.domain.model.User
import com.upchiapas.kahu.features.auth.domain.repository.AuthRepository
import com.upchiapas.kahu.features.auth.domain.usecase.AuthValidator
import com.upchiapas.kahu.features.auth.domain.usecase.LoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errors: Map<String, String> = emptyMap(),
    val generalError: String? = null,
    val loggedInUser: User? = null,
    val canUseBiometric: Boolean = true,
    val showBiometricSheet: Boolean = false
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val authRepository: AuthRepository,
    private val sessionPreferences: SessionPreferences,
    private val authenticateWithBiometricUseCase: AuthenticateWithBiometricUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        LoginUiState(canUseBiometric = sessionPreferences.isBiometricEnabled())
    )
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) =
        _uiState.update { it.copy(email = value, errors = it.errors - "email", generalError = null) }

    fun onPasswordChange(value: String) =
        _uiState.update { it.copy(password = value, errors = it.errors - "password", generalError = null) }

    fun fillDemoCredentials(email: String, password: String) =
        _uiState.update { it.copy(email = email, password = password, errors = emptyMap(), generalError = null) }

    fun login() {
        val current = _uiState.value
        if (current.isLoading) return
        val errors = AuthValidator.validateLogin(current.email, current.password)
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(errors = errors) }
            return
        }
        _uiState.update { it.copy(isLoading = true, generalError = null) }
        viewModelScope.launch {
            loginUseCase(current.email, current.password).fold(
                onSuccess = { user ->
                    _uiState.update { it.copy(isLoading = false, password = "", loggedInUser = user) }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, generalError = err.message) }
                }
            )
        }
    }

    fun onBiometricClick(activityContext: Context) {
        if (!sessionPreferences.isBiometricEnabled()) {
            _uiState.update { it.copy(generalError = "Activa 'Entrar con huella' desde tu perfil") }
            return
        }
        viewModelScope.launch {
            if (authenticateWithBiometricUseCase.isAvailable()) {
                when (authenticateWithBiometricUseCase(activityContext)) {
                    is BiometricResult.Success -> completeBiometricLogin()
                    is BiometricResult.Cancelled -> Unit
                    is BiometricResult.NotAvailable, is BiometricResult.Error -> {
                        _uiState.update { it.copy(showBiometricSheet = true) }
                    }
                }
            } else {
                _uiState.update { it.copy(showBiometricSheet = true) }
            }
        }
    }

    fun onConfirmBiometricFallback() {
        _uiState.update { it.copy(showBiometricSheet = false) }
        completeBiometricLogin()
    }

    fun onDismissBiometricSheet() = _uiState.update { it.copy(showBiometricSheet = false) }

    private fun completeBiometricLogin() {
        val saved = authRepository.getCurrentSession()
        if (saved != null) {
            _uiState.update { it.copy(loggedInUser = saved) }
        } else {
            viewModelScope.launch {
                loginUseCase("tutor@kahu.com", "123456").onSuccess { user ->
                    _uiState.update { it.copy(loggedInUser = user) }
                }
            }
        }
    }
}
