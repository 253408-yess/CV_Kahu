package com.upchiapas.kahu.features.auth.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kahu.features.auth.domain.usecase.AuthValidator
import com.upchiapas.kahu.features.auth.domain.usecase.RegisterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val errors: Map<String, String> = emptyMap(),
    val generalError: String? = null,
    val registered: Boolean = false
)

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val registerUseCase: RegisterUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onNameChange(v: String) = _uiState.update { it.copy(fullName = v, errors = it.errors - "name", generalError = null) }
    fun onEmailChange(v: String) = _uiState.update { it.copy(email = v, errors = it.errors - "email", generalError = null) }
    fun onPhoneChange(v: String) = _uiState.update { it.copy(phone = v, errors = it.errors - "phone", generalError = null) }
    fun onPasswordChange(v: String) = _uiState.update { it.copy(password = v, errors = it.errors - "password", generalError = null) }
    fun onConfirmChange(v: String) = _uiState.update { it.copy(confirmPassword = v, errors = it.errors - "confirmPassword", generalError = null) }

    fun register() {
        val s = _uiState.value
        if (s.isLoading) return
        val errors = AuthValidator.validateRegister(s.fullName, s.email, s.phone, s.password, s.confirmPassword)
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(errors = errors) }
            return
        }
        _uiState.update { it.copy(isLoading = true, generalError = null) }
        viewModelScope.launch {
            registerUseCase(s.fullName, s.email, s.phone, s.password, s.confirmPassword).fold(
                onSuccess = { _uiState.update { it.copy(isLoading = false, registered = true) } },
                onFailure = { err -> _uiState.update { it.copy(isLoading = false, generalError = err.message) } }
            )
        }
    }
}
