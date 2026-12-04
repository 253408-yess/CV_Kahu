package com.upchiapas.kahu.features.appointments.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kahu.features.appointments.domain.model.Appointment
import com.upchiapas.kahu.features.appointments.domain.model.AppointmentStatus
import com.upchiapas.kahu.features.appointments.domain.usecase.CreateAppointmentUseCase
import com.upchiapas.kahu.features.appointments.domain.usecase.GetAppointmentsUseCase
import com.upchiapas.kahu.features.appointments.domain.usecase.GetAvailableSlotsUseCase
import com.upchiapas.kahu.features.appointments.domain.usecase.UpdateAppointmentStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NewAppointmentFormState(
    val selectedPetId: String = "",
    val selectedPetName: String = "",
    val selectedDate: String = "Hoy, 15 Nov",
    val availableSlots: List<String> = emptyList(),
    val selectedSlot: String = "",
    val reason: String = "",
    val error: String? = null
)

@HiltViewModel
class AppointmentsViewModel @Inject constructor(
    getAppointmentsUseCase: GetAppointmentsUseCase,
    private val getAvailableSlotsUseCase: GetAvailableSlotsUseCase,
    private val createAppointmentUseCase: CreateAppointmentUseCase,
    private val updateAppointmentStatusUseCase: UpdateAppointmentStatusUseCase
) : ViewModel() {

    val dates = listOf("Hoy, 15 Nov", "Mañana, 16 Nov", "Mar, 17 Nov", "Mié, 18 Nov")

    val appointments: StateFlow<List<Appointment>> = getAppointmentsUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _selectedDateIndex = MutableStateFlow(0)
    val selectedDateIndex = _selectedDateIndex.asStateFlow()

    private val _formState = MutableStateFlow(NewAppointmentFormState())
    val formState = _formState.asStateFlow()

    private val _appointmentToCancel = MutableStateFlow<Appointment?>(null)
    val appointmentToCancel = _appointmentToCancel.asStateFlow()

    init {
        refreshSlotsForDate(dates.first())
    }

    fun previousDate() {
        _selectedDateIndex.update { idx -> (idx - 1).coerceAtLeast(0) }
    }

    fun nextDate() {
        _selectedDateIndex.update { idx -> (idx + 1).coerceAtMost(dates.lastIndex) }
    }

    fun prepareNewAppointment(defaultPetId: String, defaultPetName: String) {
        val currentDate = dates[_selectedDateIndex.value]
        _formState.value = NewAppointmentFormState(
            selectedPetId = defaultPetId,
            selectedPetName = defaultPetName,
            selectedDate = currentDate
        )
        refreshSlotsForDate(currentDate)
    }

    fun onSelectPet(petId: String, petName: String) {
        _formState.update { it.copy(selectedPetId = petId, selectedPetName = petName, error = null) }
    }

    fun onSelectDate(dateLabel: String) {
        _formState.update { it.copy(selectedDate = dateLabel, selectedSlot = "", error = null) }
        refreshSlotsForDate(dateLabel)
    }

    fun onSelectSlot(slot: String) {
        _formState.update { it.copy(selectedSlot = slot, error = null) }
    }

    fun onReasonChange(reason: String) {
        _formState.update { it.copy(reason = reason, error = null) }
    }

    fun submitAppointment(ownerName: String, onSuccess: () -> Unit) {
        val f = _formState.value
        viewModelScope.launch {
            createAppointmentUseCase(
                petId = f.selectedPetId,
                petName = f.selectedPetName,
                ownerName = ownerName,
                dateLabel = f.selectedDate,
                timeSlot = f.selectedSlot,
                reason = f.reason
            ).fold(
                onSuccess = {
                    val idx = dates.indexOf(f.selectedDate)
                    if (idx >= 0) _selectedDateIndex.value = idx
                    refreshSlotsForDate(f.selectedDate)
                    onSuccess()
                },
                onFailure = { err ->
                    _formState.update { it.copy(error = err.message) }
                }
            )
        }
    }

    fun requestCancelAppointment(appointment: Appointment) {
        _appointmentToCancel.value = appointment
    }

    fun dismissCancelDialog() {
        _appointmentToCancel.value = null
    }

    fun confirmCancelAppointment() {
        val target = _appointmentToCancel.value ?: return
        viewModelScope.launch {
            updateAppointmentStatusUseCase(target.id, AppointmentStatus.CANCELLED)
            _appointmentToCancel.value = null
            refreshSlotsForDate(target.dateLabel)
        }
    }

    fun confirmAppointmentAsAdmin(appointmentId: String) {
        viewModelScope.launch {
            updateAppointmentStatusUseCase(appointmentId, AppointmentStatus.CONFIRMED)
        }
    }

    fun cancelAppointmentAsAdmin(appointmentId: String) {
        viewModelScope.launch {
            updateAppointmentStatusUseCase(appointmentId, AppointmentStatus.CANCELLED)
            refreshSlotsForDate(_formState.value.selectedDate)
        }
    }

    fun markLatestAppointmentAttended(petId: String) {
        val match = appointments.value.firstOrNull {
            it.petId == petId &&
                (it.status == AppointmentStatus.CONFIRMED || it.status == AppointmentStatus.PENDING)
        } ?: return
        viewModelScope.launch {
            updateAppointmentStatusUseCase(match.id, AppointmentStatus.ATTENDED)
        }
    }

    private fun refreshSlotsForDate(dateLabel: String) {
        viewModelScope.launch {
            val free = getAvailableSlotsUseCase(dateLabel)
            _formState.update { current ->
                current.copy(
                    availableSlots = free,
                    selectedSlot = if (current.selectedSlot in free) current.selectedSlot else free.firstOrNull().orEmpty()
                )
            }
        }
    }
}
