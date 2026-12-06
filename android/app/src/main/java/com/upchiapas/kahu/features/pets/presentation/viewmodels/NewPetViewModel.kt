package com.upchiapas.kahu.features.pets.presentation.viewmodels

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kahu.core.hardware.camera.domain.usecase.SavePetPhotoUseCase
import com.upchiapas.kahu.features.auth.domain.repository.AuthRepository
import com.upchiapas.kahu.features.pets.domain.usecase.CreatePetUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NewPetUiState(
    val name: String = "",
    val species: String = "",
    val breed: String = "",
    val birthDateApprox: String = "",
    val photoPath: String? = null,
    val errors: Map<String, String> = emptyMap(),
    val generalError: String? = null,
    val isSaving: Boolean = false
)

@HiltViewModel
class NewPetViewModel @Inject constructor(
    private val createPetUseCase: CreatePetUseCase,
    private val savePetPhotoUseCase: SavePetPhotoUseCase,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NewPetUiState())
    val uiState: StateFlow<NewPetUiState> = _uiState.asStateFlow()

    fun onNameChange(v: String) = _uiState.update { it.copy(name = v, errors = it.errors - "name", generalError = null) }
    fun onSpeciesChange(v: String) = _uiState.update { it.copy(species = v, errors = it.errors - "species", generalError = null) }
    fun onBreedChange(v: String) = _uiState.update { it.copy(breed = v, errors = it.errors - "breed", generalError = null) }
    fun onBirthChange(v: String) = _uiState.update { it.copy(birthDateApprox = v, generalError = null) }

    fun onPhotoCaptured(bitmap: Bitmap) {
        viewModelScope.launch {
            savePetPhotoUseCase(bitmap).onSuccess { saved ->
                _uiState.update { it.copy(photoPath = saved.filePath, generalError = null) }
            }
        }
    }

    fun save(onSuccess: () -> Unit) {
        val s = _uiState.value
        val errors = buildMap {
            if (s.name.isBlank()) put("name", "Escribe el nombre de tu mascota")
            if (s.species.isBlank()) put("species", "Escribe la especie (ej. Perro, Gato)")
            if (s.breed.isBlank()) put("breed", "Escribe la raza o Mestizo")
        }
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(errors = errors) }
            return
        }

        val currentUser = authRepository.getCurrentSession()
        _uiState.update { it.copy(isSaving = true, generalError = null) }
        viewModelScope.launch {
            createPetUseCase(
                name = s.name,
                species = s.species,
                breed = s.breed,
                birthDateApprox = s.birthDateApprox,
                ownerName = currentUser?.name.orEmpty(),
                ownerPhone = currentUser?.phone.orEmpty(),
                photoPath = s.photoPath
            ).fold(
                onSuccess = {
                    _uiState.value = NewPetUiState()
                    onSuccess()
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isSaving = false, generalError = err.message) }
                }
            )
        }
    }
}
