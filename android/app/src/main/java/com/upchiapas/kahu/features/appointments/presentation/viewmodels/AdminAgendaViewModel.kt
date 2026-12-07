package com.upchiapas.kahu.features.appointments.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.kahu.features.appointments.domain.model.Appointment
import com.upchiapas.kahu.features.appointments.domain.model.AppointmentStatus
import com.upchiapas.kahu.features.appointments.domain.model.ClinicDateProvider
import com.upchiapas.kahu.features.appointments.domain.usecase.GetAppointmentsUseCase
import com.upchiapas.kahu.features.appointments.domain.usecase.UpdateAppointmentStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminAgendaUiState(
    val currentDateLabel: String = ClinicDateProvider.upcomingOpenDates().first(),
    val appointments: List<Appointment> = emptyList()
)

@HiltViewModel
class AdminAgendaViewModel @Inject constructor(
    getAppointmentsUseCase: GetAppointmentsUseCase,
    private val updateAppointmentStatusUseCase: UpdateAppointmentStatusUseCase
) : ViewModel() {

    private val dates = ClinicDateProvider.upcomingOpenDates()
    private val selectedDateIndex = MutableStateFlow(0)

    val uiState: StateFlow<AdminAgendaUiState> = combine(
        getAppointmentsUseCase(),
        selectedDateIndex
    ) { allAppointments, dateIdx ->
        val dateLabel = dates[dateIdx]
        AdminAgendaUiState(
            currentDateLabel = dateLabel,
            appointments = allAppointments.filter { it.dateLabel == dateLabel }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AdminAgendaUiState())

    fun previousDate() = selectedDateIndex.update { (it - 1).coerceAtLeast(0) }
    fun nextDate() = selectedDateIndex.update { (it + 1).coerceAtMost(dates.lastIndex) }

    fun confirmAppointment(appointmentId: String) {
        viewModelScope.launch {
            updateAppointmentStatusUseCase(appointmentId, AppointmentStatus.CONFIRMED)
        }
    }

    fun cancelAppointment(appointmentId: String) {
        viewModelScope.launch {
            updateAppointmentStatusUseCase(appointmentId, AppointmentStatus.CANCELLED)
        }
    }
}
