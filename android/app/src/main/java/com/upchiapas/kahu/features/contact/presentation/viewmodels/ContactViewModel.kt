package com.upchiapas.kahu.features.contact.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kahu.features.auth.domain.repository.AuthRepository
import com.upchiapas.kahu.features.contact.domain.usecase.GetClinicInfoUseCase
import com.upchiapas.kahu.features.contact.domain.usecase.SendContactMessageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ContactUiState(
    val name: String = "",
    val email: String = "",
    val subject: String = "",
    val message: String = "",
    val clinicPhone: String = "",
    val errors: Map<String, String> = emptyMap(),
    val generalError: String? = null,
    val isSending: Boolean = false,
    val sentSuccess: Boolean = false
)

@HiltViewModel
class ContactViewModel @Inject constructor(
    authRepository: AuthRepository,
    getClinicInfoUseCase: GetClinicInfoUseCase,
    private val sendContactMessageUseCase: SendContactMessageUseCase
) : ViewModel() {

    private val currentUser = authRepository.getCurrentSession()
    private val clinic = getClinicInfoUseCase()

    private val _uiState = MutableStateFlow(
        ContactUiState(
            name = currentUser?.name.orEmpty(),
            email = currentUser?.email.orEmpty(),
            clinicPhone = clinic.phone
        )
    )
    val uiState: StateFlow<ContactUiState> = _uiState.asStateFlow()

    fun onNameChange(v: String) = _uiState.update { it.copy(name = v, errors = it.errors - "name", generalError = null, sentSuccess = false) }
    fun onEmailChange(v: String) = _uiState.update { it.copy(email = v, errors = it.errors - "email", generalError = null, sentSuccess = false) }
    fun onSubjectChange(v: String) = _uiState.update { it.copy(subject = v, errors = it.errors - "subject", generalError = null, sentSuccess = false) }
    fun onMessageChange(v: String) = _uiState.update { it.copy(message = v, errors = it.errors - "message", generalError = null, sentSuccess = false) }

    fun submit() {
        val f = _uiState.value
        if (f.isSending) return
        val errors = buildMap {
            if (f.name.trim().length < 2) put("name", "Escribe tu nombre")
            if (!f.email.contains("@")) put("email", "Escribe un correo válido")
            if (f.subject.trim().length < 3) put("subject", "Escribe el asunto")
            if (f.message.trim().length < 10) put("message", "Mínimo 10 caracteres")
        }
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(errors = errors) }
            return
        }

        _uiState.update { it.copy(isSending = true, generalError = null) }
        viewModelScope.launch {
            sendContactMessageUseCase(f.name, f.email, f.subject, f.message).fold(
                onSuccess = {
                    _uiState.update { it.copy(subject = "", message = "", isSending = false, sentSuccess = true) }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isSending = false, generalError = err.message) }
                }
            )
        }
    }
}
