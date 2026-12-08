package com.upchiapas.kahu.features.pets.presentation.viewmodels

import android.graphics.Bitmap
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kahu.core.hardware.camera.domain.usecase.SavePetPhotoUseCase
import com.upchiapas.kahu.features.medicalrecords.domain.model.MedicalRecord
import com.upchiapas.kahu.features.medicalrecords.domain.usecase.GetMedicalRecordsUseCase
import com.upchiapas.kahu.features.pets.domain.model.Pet
import com.upchiapas.kahu.features.pets.domain.usecase.DeletePetUseCase
import com.upchiapas.kahu.features.pets.domain.usecase.GetPetsUseCase
import com.upchiapas.kahu.features.pets.domain.usecase.UpdatePetUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditPetFormState(
    val isOpen: Boolean = false,
    val name: String = "",
    val species: String = "",
    val breed: String = "",
    val birthDateApprox: String = "",
    val weightKg: String = "",
    val careNotes: String = "",
    val photoPath: String? = null,
    val errors: Map<String, String> = emptyMap(),
    val generalError: String? = null,
    val isSaving: Boolean = false
)

data class PetDetailUiState(
    val pet: Pet? = null,
    val records: List<MedicalRecord> = emptyList(),
    val editForm: EditPetFormState = EditPetFormState(),
    val showDeleteDialog: Boolean = false,
    val isDeleting: Boolean = false,
    val deleted: Boolean = false,
    val actionError: String? = null
)

private data class DetailInteractionState(
    val editForm: EditPetFormState = EditPetFormState(),
    val showDeleteDialog: Boolean = false,
    val isDeleting: Boolean = false,
    val deleted: Boolean = false,
    val actionError: String? = null
)

@HiltViewModel
class PetDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    getPetsUseCase: GetPetsUseCase,
    getMedicalRecordsUseCase: GetMedicalRecordsUseCase,
    private val updatePetUseCase: UpdatePetUseCase,
    private val deletePetUseCase: DeletePetUseCase,
    private val savePetPhotoUseCase: SavePetPhotoUseCase
) : ViewModel() {

    private val petId: String = savedStateHandle["petId"] ?: ""
    private val interaction = MutableStateFlow(DetailInteractionState())

    val uiState: StateFlow<PetDetailUiState> = combine(
        getPetsUseCase(),
        getMedicalRecordsUseCase(petId),
        interaction
    ) { pets, records, ui ->
        PetDetailUiState(
            pet = pets.firstOrNull { it.id == petId },
            records = records,
            editForm = ui.editForm,
            showDeleteDialog = ui.showDeleteDialog,
            isDeleting = ui.isDeleting,
            deleted = ui.deleted,
            actionError = ui.actionError
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PetDetailUiState())

    fun openEditSheet() {
        val current = uiState.value.pet ?: return
        interaction.update {
            it.copy(
                actionError = null,
                editForm = EditPetFormState(
                    isOpen = true,
                    name = current.name,
                    species = current.species,
                    breed = current.breed,
                    birthDateApprox = current.birthDateApprox,
                    weightKg = current.weightKg,
                    careNotes = current.careNotes,
                    photoPath = current.photoPath
                )
            )
        }
    }

    fun dismissEditSheet() {
        interaction.update { it.copy(editForm = it.editForm.copy(isOpen = false, generalError = null)) }
    }

    fun onEditNameChange(v: String) = updateForm { copy(name = v, errors = errors - "name", generalError = null) }
    fun onEditSpeciesChange(v: String) = updateForm { copy(species = v, errors = errors - "species", generalError = null) }
    fun onEditBreedChange(v: String) = updateForm { copy(breed = v, errors = errors - "breed", generalError = null) }
    fun onEditBirthChange(v: String) = updateForm { copy(birthDateApprox = v, generalError = null) }
    fun onEditWeightChange(v: String) = updateForm { copy(weightKg = v, generalError = null) }
    fun onEditCareNotesChange(v: String) = updateForm { copy(careNotes = v, generalError = null) }

    fun onEditPhotoCaptured(bitmap: Bitmap) {
        viewModelScope.launch {
            savePetPhotoUseCase(bitmap).onSuccess { saved ->
                updateForm { copy(photoPath = saved.filePath, generalError = null) }
            }
        }
    }

    fun saveEdit() {
        val currentPet = uiState.value.pet ?: return
        val form = interaction.value.editForm
        val errors = buildMap {
            if (form.name.isBlank()) put("name", "Escribe el nombre de tu mascota")
            if (form.species.isBlank()) put("species", "Escribe la especie (ej. Perro, Gato)")
            if (form.breed.isBlank()) put("breed", "Escribe la raza o Mestizo")
        }
        if (errors.isNotEmpty()) {
            updateForm { copy(errors = errors) }
            return
        }

        updateForm { copy(isSaving = true, generalError = null) }
        viewModelScope.launch {
            updatePetUseCase(
                current = currentPet,
                name = form.name,
                species = form.species,
                breed = form.breed,
                birthDateApprox = form.birthDateApprox,
                weightKg = form.weightKg,
                careNotes = form.careNotes,
                photoPath = form.photoPath
            ).fold(
                onSuccess = {
                    interaction.update { it.copy(editForm = EditPetFormState(isOpen = false)) }
                },
                onFailure = { err ->
                    updateForm { copy(isSaving = false, generalError = err.message ?: "No se pudo actualizar") }
                }
            )
        }
    }

    fun requestDelete() {
        interaction.update { it.copy(showDeleteDialog = true, actionError = null) }
    }

    fun dismissDelete() {
        interaction.update { it.copy(showDeleteDialog = false) }
    }

    fun confirmDelete() {
        if (interaction.value.isDeleting) return
        interaction.update { it.copy(isDeleting = true, actionError = null) }
        viewModelScope.launch {
            deletePetUseCase(petId).fold(
                onSuccess = {
                    interaction.update {
                        it.copy(isDeleting = false, showDeleteDialog = false, deleted = true)
                    }
                },
                onFailure = { err ->
                    interaction.update {
                        it.copy(
                            isDeleting = false,
                            showDeleteDialog = false,
                            actionError = err.message ?: "No se pudo eliminar la mascota"
                        )
                    }
                }
            )
        }
    }

    private fun updateForm(transform: EditPetFormState.() -> EditPetFormState) {
        interaction.update { it.copy(editForm = it.editForm.transform()) }
    }
}
