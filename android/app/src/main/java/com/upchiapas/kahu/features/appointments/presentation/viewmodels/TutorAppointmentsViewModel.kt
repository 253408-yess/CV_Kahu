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

data class TutorAppointmentsUiState(
    val currentDateLabel: String = ClinicDateProvider.upcomingOpenDates().first(),
    val appointments: List<Appointment> = emptyList(),
    val appointmentToCancel: Appointment? = null
)

@HiltViewModel
class TutorAppointmentsViewModel @Inject constructor(
    getAppointmentsUseCase: GetAppointmentsUseCase,
    private val updateAppointmentStatusUseCase: UpdateAppointmentStatusUseCase
) : ViewModel() {

    private val dates = ClinicDateProvider.upcomingOpenDates()
    private val selectedDateIndex = MutableStateFlow(0)
    private val pendingCancel = MutableStateFlow<Appointment?>(null)

    val uiState: StateFlow<TutorAppointmentsUiState> = combine(
        getAppointmentsUseCase(),
        selectedDateIndex,
        pendingCancel
    ) { allAppointments, dateIdx, cancelTarget ->
        val dateLabel = dates[dateIdx]
        TutorAppointmentsUiState(
            currentDateLabel = dateLabel,
            appointments = allAppointments.filter { it.dateLabel == dateLabel },
            appointmentToCancel = cancelTarget
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TutorAppointmentsUiState())

    fun previousDate() = selectedDateIndex.update { (it - 1).coerceAtLeast(0) }
    fun nextDate() = selectedDateIndex.update { (it + 1).coerceAtMost(dates.lastIndex) }
    fun requestCancel(appointment: Appointment) { pendingCancel.value = appointment }
    fun dismissCancel() { pendingCancel.value = null }

    fun confirmCancel() {
        val target = pendingCancel.value ?: return
        viewModelScope.launch {
            updateAppointmentStatusUseCase(target.id, AppointmentStatus.CANCELLED)
            pendingCancel.value = null
        }
    }
}
