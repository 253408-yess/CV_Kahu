package com.upchiapas.kahu.features.contact.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kahu.core.hardware.location.domain.usecase.CalculateClinicDistanceUseCase
import com.upchiapas.kahu.features.contact.domain.model.ClinicInfo
import com.upchiapas.kahu.features.contact.domain.usecase.GetClinicInfoUseCase
import com.upchiapas.kahu.features.contact.domain.usecase.SendContactMessageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ClinicUiState(
    val clinicInfo: ClinicInfo,
    val hasLocationPermission: Boolean = false,
    val distanceLabel: String = "Ubicación pendiente",
    val showPermissionRationale: Boolean = false,
    val manualFallbackNote: String? = null
)

data class ContactFormState(
    val name: String = "",
    val email: String = "",
    val subject: String = "",
    val message: String = "",
    val isSending: Boolean = false,
    val error: String? = null,
    val sentSuccess: Boolean = false
)

@HiltViewModel
class ClinicViewModel @Inject constructor(
    getClinicInfoUseCase: GetClinicInfoUseCase,
    private val calculateClinicDistanceUseCase: CalculateClinicDistanceUseCase,
    private val sendContactMessageUseCase: SendContactMessageUseCase
) : ViewModel() {

    private val clinicInfo = getClinicInfoUseCase()

    private val _clinicState = MutableStateFlow(
        ClinicUiState(
            clinicInfo = clinicInfo,
            hasLocationPermission = calculateClinicDistanceUseCase.hasPermission()
        )
    )
    val clinicState = _clinicState.asStateFlow()

    private val _contactState = MutableStateFlow(ContactFormState())
    val contactState = _contactState.asStateFlow()

    init {
        refreshDistance()
    }

    fun refreshDistance() {
        val granted = calculateClinicDistanceUseCase.hasPermission()
        _clinicState.update { it.copy(hasLocationPermission = granted) }
        if (granted) {
            viewModelScope.launch {
                val dist = calculateClinicDistanceUseCase(clinicInfo.location)
                _clinicState.update {
                    it.copy(
                        distanceLabel = dist?.formattedText ?: "A 2.4 km de ti",
                        manualFallbackNote = null
                    )
                }
            }
        }
    }

    fun openPermissionRationale() {
        _clinicState.update { it.copy(showPermissionRationale = true) }
    }

    fun onPermissionResult(granted: Boolean) {
        _clinicState.update {
            it.copy(
                hasLocationPermission = granted,
                showPermissionRationale = false,
                manualFallbackNote = if (granted) null else "Puedes abrir Google Maps y escribir: ${clinicInfo.address}"
            )
        }
        if (granted) refreshDistance()
    }

    fun onDismissPermissionRationale() {
        _clinicState.update {
            it.copy(
                showPermissionRationale = false,
                manualFallbackNote = "Sin permiso de GPS: puedes abrir Google Maps con la dirección escrita."
            )
        }
    }

    fun prefillContact(name: String, email: String) {
        _contactState.update {
            it.copy(
                name = it.name.ifBlank { name },
                email = it.email.ifBlank { email },
                sentSuccess = false,
                error = null
            )
        }
    }

    fun onContactNameChange(v: String) = _contactState.update { it.copy(name = v, error = null) }
    fun onContactEmailChange(v: String) = _contactState.update { it.copy(email = v, error = null) }
    fun onContactSubjectChange(v: String) = _contactState.update { it.copy(subject = v, error = null) }
    fun onContactMessageChange(v: String) = _contactState.update { it.copy(message = v, error = null) }

    fun submitContactMessage() {
        val f = _contactState.value
        if (f.isSending) return
        _contactState.update { it.copy(isSending = true, error = null) }
        viewModelScope.launch {
            sendContactMessageUseCase(f.name, f.email, f.subject, f.message).fold(
                onSuccess = {
                    _contactState.update {
                        it.copy(
                            subject = "",
                            message = "",
                            isSending = false,
                            sentSuccess = true
                        )
                    }
                },
                onFailure = { err ->
                    _contactState.update { it.copy(isSending = false, error = err.message) }
                }
            )
        }
    }
}
