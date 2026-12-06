package com.upchiapas.kahu.features.home.presentation.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kahu.features.medicalrecords.domain.model.MedicalRecord
import com.upchiapas.kahu.features.medicalrecords.domain.usecase.GetMedicalRecordsUseCase
import com.upchiapas.kahu.features.pets.domain.model.Pet
import com.upchiapas.kahu.features.pets.domain.usecase.GetPetsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class AdminPatientDetailUiState(
    val pet: Pet? = null,
    val records: List<MedicalRecord> = emptyList()
)

@HiltViewModel
class AdminPatientDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    getPetsUseCase: GetPetsUseCase,
    getMedicalRecordsUseCase: GetMedicalRecordsUseCase
) : ViewModel() {

    private val petId: String = savedStateHandle["petId"] ?: ""

    val uiState: StateFlow<AdminPatientDetailUiState> = combine(
        getPetsUseCase(),
        getMedicalRecordsUseCase(petId)
    ) { pets, records ->
        AdminPatientDetailUiState(
            pet = pets.firstOrNull { it.id == petId },
            records = records
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AdminPatientDetailUiState())
}
