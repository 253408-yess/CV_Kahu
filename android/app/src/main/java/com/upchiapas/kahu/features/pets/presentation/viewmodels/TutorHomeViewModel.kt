package com.upchiapas.kahu.features.pets.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kahu.features.auth.domain.repository.AuthRepository
import com.upchiapas.kahu.features.medicalrecords.domain.model.MedicalRecord
import com.upchiapas.kahu.features.medicalrecords.domain.repository.MedicalRecordRepository
import com.upchiapas.kahu.features.pets.domain.model.Pet
import com.upchiapas.kahu.features.pets.domain.repository.PetRepository
import com.upchiapas.kahu.features.pets.domain.usecase.GetPetsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TutorHomeUiState(
    val userName: String = "Tutor",
    val pets: List<Pet> = emptyList(),
    val selectedPetIndex: Int = 0,
    val allRecords: List<MedicalRecord> = emptyList(),
    val isOfflineMode: Boolean = false
)

@HiltViewModel
class TutorHomeViewModel @Inject constructor(
    getPetsUseCase: GetPetsUseCase,
    private val petRepository: PetRepository,
    medicalRecordRepository: MedicalRecordRepository,
    authRepository: AuthRepository
) : ViewModel() {

    private val selectedIndex = MutableStateFlow(0)
    private val offlineMode = MutableStateFlow(false)
    private val currentUserName = authRepository.getCurrentSession()?.name ?: "Tutor"

    val uiState: StateFlow<TutorHomeUiState> = combine(
        getPetsUseCase(),
        medicalRecordRepository.observeAllRecords(),
        selectedIndex,
        offlineMode
    ) { pets, records, idx, offline ->
        TutorHomeUiState(
            userName = currentUserName,
            pets = pets,
            selectedPetIndex = idx.coerceIn(0, (pets.size - 1).coerceAtLeast(0)),
            allRecords = records,
            isOfflineMode = offline
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TutorHomeUiState(userName = currentUserName))

    fun selectPetIndex(index: Int) {
        selectedIndex.value = index
    }

    fun toggleOfflinePreview() {
        offlineMode.update { !it }
    }

    fun retryConnection() {
        viewModelScope.launch {
            petRepository.refreshFromCache()
            offlineMode.value = false
        }
    }
}
