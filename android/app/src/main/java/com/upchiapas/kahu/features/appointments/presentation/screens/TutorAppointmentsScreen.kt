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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.upchiapas.kahu.core.ui.KahuCard
import com.upchiapas.kahu.core.ui.KahuPrimaryButton
import com.upchiapas.kahu.core.ui.KahuProfileAvatarButton
import com.upchiapas.kahu.core.ui.StatusChip
import com.upchiapas.kahu.core.ui.statusColorFor
import com.upchiapas.kahu.features.appointments.domain.model.Appointment
import com.upchiapas.kahu.features.appointments.domain.model.AppointmentStatus
import com.upchiapas.kahu.ui.theme.KahuCream
import com.upchiapas.kahu.ui.theme.KahuDarkCoffee
import com.upchiapas.kahu.ui.theme.KahuMutedText
import com.upchiapas.kahu.ui.theme.KahuRed
import com.upchiapas.kahu.ui.theme.KahuRedSoft
import com.upchiapas.kahu.ui.theme.KahuTerracotta
import com.upchiapas.kahu.ui.theme.KahuWhite

@Composable
fun TutorAppointmentsScreen(
    currentDateLabel: String,
    appointments: List<Appointment>,
    appointmentToCancel: Appointment?,
    onPreviousDate: () -> Unit,
    onNextDate: () -> Unit,
    onRequestCancel: (Appointment) -> Unit,
    onConfirmCancel: () -> Unit,
    onDismissCancel: () -> Unit,
    onOpenNewAppointment: () -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dayAppointments = appointments.filter { it.dateLabel == currentDateLabel }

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
                Text(
                    text = "Mis citas",
                    style = MaterialTheme.typography.headlineMedium,
                    color = KahuDarkCoffee
                )
                KahuProfileAvatarButton(onClick = onOpenProfile)
            }

            Spacer(modifier = Modifier.height(16.dp))

            DateSwitcherBar(
                dateLabel = currentDateLabel,
                onPrevious = onPreviousDate,
                onNext = onNextDate
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (dayAppointments.isEmpty()) {
                KahuCard {
                    Text(
                        text = "No tienes citas programadas para $currentDateLabel.",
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
                    dayAppointments.forEach { apt ->
                        KahuCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = apt.timeSlot,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = KahuDarkCoffee
                                )
                                StatusChip(
                                    text = apt.status.displayLabel,
                                    backgroundColor = statusColorFor(apt.status.name)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = apt.petName,
                                style = MaterialTheme.typography.titleMedium,
                                color = KahuDarkCoffee
                            )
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
                                        .clickable { onRequestCancel(apt) }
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
            Text(text = "+", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
    }

    // Diálogo de confirmación de cancelación (igual que Figma 03.3)
    if (appointmentToCancel != null) {
        AlertDialog(
            onDismissRequest = onDismissCancel,
            containerColor = KahuWhite,
            shape = RoundedCornerShape(22.dp),
            icon = {
                Surface(
                    shape = CircleShape,
                    color = KahuRedSoft,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "!",
                            color = KahuRed,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            },
            title = {
                Text(
                    text = "¿Cancelar la cita?",
                    style = MaterialTheme.typography.titleLarge,
                    color = KahuDarkCoffee,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${appointmentToCancel.petName} · ${appointmentToCancel.timeSlot} · ${appointmentToCancel.reason}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = KahuMutedText,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    KahuPrimaryButton(
                        text = "Sí, cancelar",
                        onClick = onConfirmCancel,
                        containerColor = KahuRed
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Volver",
                        color = KahuTerracotta,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier
                            .clickable(onClick = onDismissCancel)
                            .padding(vertical = 8.dp)
                    )
                }
            },
            confirmButton = {}
        )
    }
}

@Composable
fun DateSwitcherBar(
    dateLabel: String,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = KahuWhite,
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "‹",
                fontSize = 22.sp,
                color = KahuMutedText,
                modifier = Modifier
                    .clickable(onClick = onPrevious)
                    .padding(horizontal = 8.dp)
            )
            Text(
                text = dateLabel,
                style = MaterialTheme.typography.titleMedium,
                color = KahuDarkCoffee
            )
            Text(
                text = "›",
                fontSize = 22.sp,
                color = KahuMutedText,
                modifier = Modifier
                    .clickable(onClick = onNext)
                    .padding(horizontal = 8.dp)
            )
        }
    }
}
