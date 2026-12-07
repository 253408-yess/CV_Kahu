package com.upchiapas.kahu.features.appointments.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kahu.features.appointments.domain.model.ClinicDateProvider
import com.upchiapas.kahu.features.appointments.domain.usecase.CreateAppointmentUseCase
import com.upchiapas.kahu.features.appointments.domain.usecase.GetAvailableSlotsUseCase
import com.upchiapas.kahu.features.auth.domain.repository.AuthRepository
import com.upchiapas.kahu.features.pets.domain.model.Pet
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

data class NewAppointmentUiState(
    val pets: List<Pet> = emptyList(),
    val dates: List<String> = ClinicDateProvider.upcomingOpenDates(),
    val selectedPetId: String = "",
    val selectedPetName: String = "",
    val selectedDate: String = ClinicDateProvider.upcomingOpenDates().first(),
    val availableSlots: List<String> = emptyList(),
    val selectedSlot: String = "",
    val reason: String = "",
    val errors: Map<String, String> = emptyMap(),
    val generalError: String? = null,
    val isSaving: Boolean = false
)

@HiltViewModel
class NewAppointmentViewModel @Inject constructor(
    getPetsUseCase: GetPetsUseCase,
    private val getAvailableSlotsUseCase: GetAvailableSlotsUseCase,
    private val createAppointmentUseCase: CreateAppointmentUseCase,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val openDates = ClinicDateProvider.upcomingOpenDates()
    private val form = MutableStateFlow(
        NewAppointmentUiState(dates = openDates, selectedDate = openDates.first())
    )

    val uiState: StateFlow<NewAppointmentUiState> = combine(
        getPetsUseCase(),
        form
    ) { pets, current ->
        val petId = current.selectedPetId.ifBlank { pets.firstOrNull()?.id.orEmpty() }
        val petName = current.selectedPetName.ifBlank { pets.firstOrNull()?.name.orEmpty() }
        current.copy(pets = pets, selectedPetId = petId, selectedPetName = petName)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), form.value)

    init {
        refreshSlots(openDates.first())
    }

    fun onSelectPet(petId: String, petName: String) {
        form.update { it.copy(selectedPetId = petId, selectedPetName = petName, generalError = null) }
    }

    fun onSelectDate(dateLabel: String) {
        form.update { it.copy(selectedDate = dateLabel, selectedSlot = "", generalError = null) }
        refreshSlots(dateLabel)
    }

    fun onSelectSlot(slot: String) {
        form.update { it.copy(selectedSlot = slot, generalError = null) }
    }

    fun onReasonChange(reason: String) {
        form.update { it.copy(reason = reason, errors = it.errors - "reason", generalError = null) }
    }

    fun save(onSuccess: () -> Unit) {
        val s = uiState.value
        if (s.reason.trim().length < 3) {
            form.update { it.copy(errors = mapOf("reason" to "Escribe el motivo de la consulta")) }
            return
        }
        val ownerName = authRepository.getCurrentSession()?.name ?: "Tutor Kahú"
        form.update { it.copy(isSaving = true, generalError = null) }
        viewModelScope.launch {
            createAppointmentUseCase(
                petId = s.selectedPetId,
                petName = s.selectedPetName,
                ownerName = ownerName,
                dateLabel = s.selectedDate,
                timeSlot = s.selectedSlot,
                reason = s.reason
            ).fold(
                onSuccess = {
                    val date = s.selectedDate
                    form.value = NewAppointmentUiState(selectedDate = date)
                    refreshSlots(date)
                    onSuccess()
                },
                onFailure = { err ->
                    form.update { it.copy(isSaving = false, generalError = err.message) }
                }
            )
        }
    }

    private fun refreshSlots(dateLabel: String) {
        viewModelScope.launch {
            val free = getAvailableSlotsUseCase(dateLabel)
            form.update { current ->
                current.copy(
                    availableSlots = free,
                    selectedSlot = if (current.selectedSlot in free) current.selectedSlot else free.firstOrNull().orEmpty()
                )
            }
        }
    }
}
