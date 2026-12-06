package com.upchiapas.kahu.features.auth.presentation.viewmodels

import androidx.lifecycle.ViewModel
import com.upchiapas.kahu.core.datastore.SessionPreferences
import com.upchiapas.kahu.features.auth.domain.model.User
import com.upchiapas.kahu.features.auth.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ProfileUiState(
    val user: User? = null,
    val biometricEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val loggedOut: Boolean = false
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val sessionPreferences: SessionPreferences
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
    }

    fun logout() {
        authRepository.logout()
        _uiState.update { it.copy(user = null, loggedOut = true) }
    }
}
