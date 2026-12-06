package com.upchiapas.kahu.features.medicalrecords.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kahu.features.appointments.domain.model.AppointmentStatus
import com.upchiapas.kahu.features.appointments.domain.repository.AppointmentRepository
import com.upchiapas.kahu.features.appointments.domain.usecase.UpdateAppointmentStatusUseCase
import com.upchiapas.kahu.features.medicalrecords.domain.usecase.CreateMedicalRecordUseCase
import com.upchiapas.kahu.features.pets.domain.repository.PetRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NewConsultationUiState(
    val reason: String = "",
    val diagnosis: String = "",
    val treatment: String = "",
    val weightKg: String = "",
    val nextCheckup: String = "",
    val errors: Map<String, String> = emptyMap(),
    val generalError: String? = null,
    val isSaving: Boolean = false
)

@HiltViewModel
class NewConsultationViewModel @Inject constructor(
    private val createMedicalRecordUseCase: CreateMedicalRecordUseCase,
    private val petRepository: PetRepository,
    private val appointmentRepository: AppointmentRepository,
    private val updateAppointmentStatusUseCase: UpdateAppointmentStatusUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(NewConsultationUiState())
    val uiState: StateFlow<NewConsultationUiState> = _uiState.asStateFlow()

    fun onReasonChange(v: String) = _uiState.update { it.copy(reason = v, errors = it.errors - "reason", generalError = null) }
    fun onDiagnosisChange(v: String) = _uiState.update { it.copy(diagnosis = v, errors = it.errors - "diagnosis", generalError = null) }
    fun onTreatmentChange(v: String) = _uiState.update { it.copy(treatment = v, errors = it.errors - "treatment", generalError = null) }
    fun onWeightChange(v: String) = _uiState.update { it.copy(weightKg = v, generalError = null) }
    fun onNextCheckupChange(v: String) = _uiState.update { it.copy(nextCheckup = v, generalError = null) }

    fun save(petId: String, onSaved: () -> Unit) {
        val s = _uiState.value
        val errors = buildMap {
            if (s.reason.isBlank()) put("reason", "Escribe el motivo de la consulta")
            if (s.diagnosis.isBlank()) put("diagnosis", "Escribe el diagnóstico")
            if (s.treatment.isBlank()) put("treatment", "Escribe el tratamiento o indicaciones")
        }
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(errors = errors) }
            return
        }

        _uiState.update { it.copy(isSaving = true, generalError = null) }
        viewModelScope.launch {
            createMedicalRecordUseCase(
                petId = petId,
                reason = s.reason,
                diagnosis = s.diagnosis,
                treatment = s.treatment,
                weightKg = s.weightKg,
                nextCheckup = s.nextCheckup
            ).fold(
                onSuccess = {
                    if (s.weightKg.isNotBlank()) {
                        petRepository.updatePetWeight(petId, s.weightKg.trim())
                    }
                    val activeApt = appointmentRepository.observeAppointments().first().firstOrNull {
                        it.petId == petId &&
                            (it.status == AppointmentStatus.CONFIRMED || it.status == AppointmentStatus.PENDING)
                    }
                    if (activeApt != null) {
                        updateAppointmentStatusUseCase(activeApt.id, AppointmentStatus.ATTENDED)
                    }
                    _uiState.value = NewConsultationUiState()
                    onSaved()
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isSaving = false, generalError = err.message) }
                }
            )
        }
    }
}
