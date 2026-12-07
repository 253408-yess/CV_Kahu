package com.upchiapas.kahu.features.contact.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kahu.core.hardware.location.domain.usecase.CalculateClinicDistanceUseCase
import com.upchiapas.kahu.features.contact.domain.model.ClinicInfo
import com.upchiapas.kahu.features.contact.domain.usecase.GetClinicInfoUseCase
import com.upchiapas.kahu.features.contact.domain.usecase.RefreshClinicInfoUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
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

@HiltViewModel
class ClinicViewModel @Inject constructor(
    getClinicInfoUseCase: GetClinicInfoUseCase,
    private val refreshClinicInfoUseCase: RefreshClinicInfoUseCase,
    private val calculateClinicDistanceUseCase: CalculateClinicDistanceUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ClinicUiState(
            clinicInfo = getClinicInfoUseCase(),
            hasLocationPermission = calculateClinicDistanceUseCase.hasPermission()
        )
    )
    val uiState: StateFlow<ClinicUiState> = _uiState.asStateFlow()

    init {
        refreshClinic()
        refreshDistance()
    }

    // Pide los datos reales de la clínica a la API; si falla, se queda con los últimos conocidos.
    private fun refreshClinic() {
        viewModelScope.launch {
            refreshClinicInfoUseCase().onSuccess { fresh ->
                _uiState.update { it.copy(clinicInfo = fresh) }
                refreshDistance()
            }
        }
    }

    fun refreshDistance() {
        val granted = calculateClinicDistanceUseCase.hasPermission()
        _uiState.update { it.copy(hasLocationPermission = granted) }
        if (granted) {
            viewModelScope.launch {
                val dist = calculateClinicDistanceUseCase(_uiState.value.clinicInfo.location)
                _uiState.update {
                    it.copy(
                        distanceLabel = dist?.formattedText ?: "A 2.4 km de ti",
                        manualFallbackNote = null
                    )
                }
            }
        }
    }

    fun openPermissionRationale() = _uiState.update { it.copy(showPermissionRationale = true) }

    fun onPermissionResult(granted: Boolean) {
        _uiState.update {
            it.copy(
                hasLocationPermission = granted,
                showPermissionRationale = false,
                manualFallbackNote = if (granted) null else "Puedes abrir Google Maps y escribir: ${_uiState.value.clinicInfo.address}"
            )
        }
        if (granted) refreshDistance()
    }

    fun onDismissPermissionRationale() {
        _uiState.update {
            it.copy(
                showPermissionRationale = false,
                manualFallbackNote = "Sin permiso de GPS: puedes abrir Google Maps con la dirección escrita."
            )
        }
    }
}
