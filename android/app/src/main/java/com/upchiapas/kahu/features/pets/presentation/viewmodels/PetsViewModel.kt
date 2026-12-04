package com.upchiapas.kahu.features.pets.presentation.viewmodels

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kahu.core.hardware.camera.domain.usecase.SavePetPhotoUseCase
import com.upchiapas.kahu.features.medicalrecords.domain.model.MedicalRecord
import com.upchiapas.kahu.features.medicalrecords.domain.repository.MedicalRecordRepository
import com.upchiapas.kahu.features.medicalrecords.domain.usecase.CreateMedicalRecordUseCase
import com.upchiapas.kahu.features.pets.domain.model.Pet
import com.upchiapas.kahu.features.pets.domain.repository.PetRepository
import com.upchiapas.kahu.features.pets.domain.usecase.CreatePetUseCase
import com.upchiapas.kahu.features.pets.domain.usecase.GetPetsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NewPetFormState(
    val name: String = "",
    val species: String = "",
    val breed: String = "",
    val birthDateApprox: String = "",
    val photoPath: String? = null,
    val error: String? = null
)

data class NewConsultationFormState(
    val reason: String = "",
    val diagnosis: String = "",
    val treatment: String = "",
    val weightKg: String = "",
    val nextCheckup: String = "",
    val error: String? = null
)

@HiltViewModel
class PetsViewModel @Inject constructor(
    getPetsUseCase: GetPetsUseCase,
    private val createPetUseCase: CreatePetUseCase,
    private val petRepository: PetRepository,
    private val medicalRecordRepository: MedicalRecordRepository,
    private val createMedicalRecordUseCase: CreateMedicalRecordUseCase,
    private val savePetPhotoUseCase: SavePetPhotoUseCase
) : ViewModel() {

    val pets: StateFlow<List<Pet>> = getPetsUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allMedicalRecords: StateFlow<List<MedicalRecord>> = medicalRecordRepository
        .observeAllRecords()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _selectedPetIndex = MutableStateFlow(0)
    val selectedPetIndex = _selectedPetIndex.asStateFlow()

    private val _isOfflineMode = MutableStateFlow(false)
    val isOfflineMode = _isOfflineMode.asStateFlow()

    private val _newPetForm = MutableStateFlow(NewPetFormState())
    val newPetForm = _newPetForm.asStateFlow()

    private val _consultationForm = MutableStateFlow(NewConsultationFormState())
    val consultationForm = _consultationForm.asStateFlow()

    fun selectPetIndex(index: Int) {
        _selectedPetIndex.value = index
    }

    fun toggleOfflinePreview() {
        _isOfflineMode.update { !it }
    }

    fun retryConnection() {
        viewModelScope.launch {
            petRepository.refreshFromCache()
            _isOfflineMode.value = false
        }
    }

    fun onPetNameChange(v: String) = _newPetForm.update { it.copy(name = v, error = null) }
    fun onPetSpeciesChange(v: String) = _newPetForm.update { it.copy(species = v, error = null) }
    fun onPetBreedChange(v: String) = _newPetForm.update { it.copy(breed = v, error = null) }
    fun onPetBirthChange(v: String) = _newPetForm.update { it.copy(birthDateApprox = v, error = null) }

    fun onPhotoCaptured(bitmap: Bitmap) {
        viewModelScope.launch {
            savePetPhotoUseCase(bitmap).onSuccess { saved ->
                _newPetForm.update { it.copy(photoPath = saved.filePath, error = null) }
            }
        }
    }

    fun submitNewPet(ownerName: String, ownerPhone: String, onSuccess: () -> Unit) {
        val form = _newPetForm.value
        viewModelScope.launch {
            createPetUseCase(
                name = form.name,
                species = form.species,
                breed = form.breed,
                birthDateApprox = form.birthDateApprox,
                ownerName = ownerName,
                ownerPhone = ownerPhone,
                photoPath = form.photoPath
            ).fold(
                onSuccess = {
                    _newPetForm.value = NewPetFormState()
                    _selectedPetIndex.value = 0
                    onSuccess()
                },
                onFailure = { err ->
                    _newPetForm.update { it.copy(error = err.message) }
                }
            )
        }
    }

    fun onConsultReasonChange(v: String) = _consultationForm.update { it.copy(reason = v, error = null) }
    fun onConsultDiagnosisChange(v: String) = _consultationForm.update { it.copy(diagnosis = v, error = null) }
    fun onConsultTreatmentChange(v: String) = _consultationForm.update { it.copy(treatment = v, error = null) }
    fun onConsultWeightChange(v: String) = _consultationForm.update { it.copy(weightKg = v, error = null) }
    fun onConsultNextCheckupChange(v: String) = _consultationForm.update { it.copy(nextCheckup = v, error = null) }

    fun submitNewConsultation(petId: String, onSaved: () -> Unit) {
        val form = _consultationForm.value
        viewModelScope.launch {
            createMedicalRecordUseCase(
                petId = petId,
                reason = form.reason,
                diagnosis = form.diagnosis,
                treatment = form.treatment,
                weightKg = form.weightKg,
                nextCheckup = form.nextCheckup
            ).fold(
                onSuccess = {
                    if (form.weightKg.isNotBlank()) {
                        petRepository.updatePetWeight(petId, form.weightKg.trim())
                    }
                    _consultationForm.value = NewConsultationFormState()
                    onSaved()
                },
                onFailure = { err ->
                    _consultationForm.update { it.copy(error = err.message) }
                }
            )
        }
    }
}
