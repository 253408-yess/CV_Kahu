package com.upchiapas.kahu.features.appointments.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.kahu.features.appointments.domain.model.AppointmentStatus
import com.upchiapas.kahu.features.appointments.presentation.components.DateSwitcherBar
import com.upchiapas.kahu.features.appointments.presentation.viewmodels.AdminAgendaViewModel
import com.upchiapas.kahu.ui.components.KahuCard
import com.upchiapas.kahu.ui.components.ProfileAvatarButton
import com.upchiapas.kahu.ui.components.StatusChip
import com.upchiapas.kahu.ui.components.statusColorFor
import com.upchiapas.kahu.ui.theme.KahuCream
import com.upchiapas.kahu.ui.theme.KahuDarkCoffee
import com.upchiapas.kahu.ui.theme.KahuLightOrange
import com.upchiapas.kahu.ui.theme.KahuMutedText
import com.upchiapas.kahu.ui.theme.KahuRed

@Composable
fun AdminAgendaScreen(
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AdminAgendaViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KahuCream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = "Agenda del Día", style = MaterialTheme.typography.headlineMedium, color = KahuDarkCoffee)
                Text(text = "Agenda / Citas", style = MaterialTheme.typography.bodyMedium, color = KahuMutedText)
            }
            ProfileAvatarButton(onClick = onOpenProfile)
        }

        Spacer(modifier = Modifier.height(16.dp))

        DateSwitcherBar(
            dateLabel = state.currentDateLabel,
            onPrevious = viewModel::previousDate,
            onNext = viewModel::nextDate
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (state.appointments.isEmpty()) {
            KahuCard {
                Text(
                    text = "No hay citas registradas para ${state.currentDateLabel}.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = KahuMutedText
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                state.appointments.forEach { apt ->
                    KahuCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = apt.timeSlot, style = MaterialTheme.typography.titleMedium, color = KahuDarkCoffee)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                StatusChip(
                                    text = apt.status.displayLabel,
                                    backgroundColor = statusColorFor(apt.status.name)
                                )
                                if (apt.status == AppointmentStatus.PENDING) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    StatusChip(
                                        text = "Confirmar",
                                        backgroundColor = KahuLightOrange,
                                        onClick = { viewModel.confirmAppointment(apt.id) }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = apt.petName, style = MaterialTheme.typography.titleMedium, color = KahuDarkCoffee)
                        Text(text = "Dueño: ${apt.ownerName}", style = MaterialTheme.typography.bodyMedium, color = KahuMutedText)
                        Text(text = "Motivo: ${apt.reason}", style = MaterialTheme.typography.bodyMedium, color = KahuMutedText)

                        if (apt.status == AppointmentStatus.PENDING || apt.status == AppointmentStatus.CONFIRMED) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Cancelar cita",
                                style = MaterialTheme.typography.labelSmall,
                                color = KahuRed,
                                modifier = Modifier
                                    .clickable { viewModel.cancelAppointment(apt.id) }
                                    .padding(vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
