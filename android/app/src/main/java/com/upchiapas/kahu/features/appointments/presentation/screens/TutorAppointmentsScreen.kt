package com.upchiapas.kahu.features.appointments.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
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
import com.upchiapas.kahu.features.appointments.presentation.components.CancelAppointmentDialog
import com.upchiapas.kahu.features.appointments.presentation.components.DateSwitcherBar
import com.upchiapas.kahu.features.appointments.presentation.viewmodels.TutorAppointmentsViewModel
import com.upchiapas.kahu.ui.components.KahuCard
import com.upchiapas.kahu.ui.components.ProfileAvatarButton
import com.upchiapas.kahu.ui.components.StatusChip
import com.upchiapas.kahu.ui.components.statusColorFor
import com.upchiapas.kahu.ui.theme.KahuCream
import com.upchiapas.kahu.ui.theme.KahuDarkCoffee
import com.upchiapas.kahu.ui.theme.KahuMutedText
import com.upchiapas.kahu.ui.theme.KahuRed
import com.upchiapas.kahu.ui.theme.KahuTerracotta
import com.upchiapas.kahu.ui.theme.KahuWhite

@Composable
fun TutorAppointmentsScreen(
    onOpenNewAppointment: () -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TutorAppointmentsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(KahuCream)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Mis citas", style = MaterialTheme.typography.headlineMedium, color = KahuDarkCoffee)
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
                        text = "No tienes citas programadas para ${state.currentDateLabel}.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = KahuMutedText
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Toca el botón + para agendar en un horario disponible.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = KahuTerracotta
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
                                StatusChip(
                                    text = apt.status.displayLabel,
                                    backgroundColor = statusColorFor(apt.status.name)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(text = apt.petName, style = MaterialTheme.typography.titleMedium, color = KahuDarkCoffee)
                            Text(
                                text = "Motivo de consulta: ${apt.reason}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = KahuMutedText
                            )
                            if (apt.status == AppointmentStatus.PENDING || apt.status == AppointmentStatus.CONFIRMED) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Cancelar cita",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = KahuRed,
                                    modifier = Modifier
                                        .clickable { viewModel.requestCancel(apt) }
                                        .padding(vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(92.dp))
        }

        FloatingActionButton(
            onClick = onOpenNewAppointment,
            shape = CircleShape,
            containerColor = KahuTerracotta,
            contentColor = KahuWhite,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 16.dp)
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = "Nueva cita")
        }
    }

    state.appointmentToCancel?.let { target ->
        CancelAppointmentDialog(
            appointment = target,
            onConfirmCancel = viewModel::confirmCancel,
            onDismiss = viewModel::dismissCancel
        )
    }
}
