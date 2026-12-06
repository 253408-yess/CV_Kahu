package com.upchiapas.kahu.features.home.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kahu.features.pets.domain.model.Pet
import com.upchiapas.kahu.features.pets.domain.usecase.GetPetsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class AdminPatientsUiState(
    val query: String = "",
    val patients: List<Pet> = emptyList()
)

@HiltViewModel
class AdminPatientsViewModel @Inject constructor(
    getPetsUseCase: GetPetsUseCase
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")

    val uiState: StateFlow<AdminPatientsUiState> = combine(
        getPetsUseCase(),
        searchQuery
    ) { pets, q ->
        val clean = q.trim()
        val filtered = if (clean.isEmpty()) {
            pets
        } else {
            pets.filter {
                it.name.contains(clean, ignoreCase = true) ||
                    it.ownerName.contains(clean, ignoreCase = true) ||
                    it.breed.contains(clean, ignoreCase = true)
            }
        }
        AdminPatientsUiState(query = q, patients = filtered)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AdminPatientsUiState())

    fun onQueryChange(value: String) {
        searchQuery.value = value
    }
}
