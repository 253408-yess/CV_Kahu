package com.upchiapas.kahu.features.auth.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kahu.core.datastore.SessionPreferences
import com.upchiapas.kahu.features.auth.domain.model.User
import com.upchiapas.kahu.features.auth.domain.repository.AuthRepository
import com.upchiapas.kahu.features.notifications.domain.usecase.RegisterDeviceUseCase
import com.upchiapas.kahu.features.notifications.domain.usecase.UnregisterDeviceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val user: User? = null,
    val biometricEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val loggedOut: Boolean = false
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val sessionPreferences: SessionPreferences,
    private val registerDeviceUseCase: RegisterDeviceUseCase,
    private val unregisterDeviceUseCase: UnregisterDeviceUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ProfileUiState(
            user = authRepository.getCurrentSession(),
            biometricEnabled = sessionPreferences.isBiometricEnabled(),
            notificationsEnabled = sessionPreferences.isNotificationsEnabled()
        )
    )
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    fun onToggleBiometric(enabled: Boolean) {
        sessionPreferences.setBiometricEnabled(enabled)
        _uiState.update { it.copy(biometricEnabled = enabled) }
    }

    fun onToggleNotifications(enabled: Boolean) {
        sessionPreferences.setNotificationsEnabled(enabled)
        _uiState.update { it.copy(notificationsEnabled = enabled) }
        viewModelScope.launch {
            if (enabled) registerDeviceUseCase() else unregisterDeviceUseCase()
        }
    }

    fun logout() {
        viewModelScope.launch {
            runCatching { unregisterDeviceUseCase() }
            authRepository.logout()
            _uiState.update { it.copy(user = null, loggedOut = true) }
        }
    }
}
