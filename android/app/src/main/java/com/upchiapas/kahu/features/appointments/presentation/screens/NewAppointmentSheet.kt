package com.upchiapas.kahu.features.appointments.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.upchiapas.kahu.core.ui.KahuPrimaryButton
import com.upchiapas.kahu.core.ui.KahuTextField
import com.upchiapas.kahu.features.appointments.presentation.viewmodels.NewAppointmentFormState
import com.upchiapas.kahu.features.pets.domain.model.Pet
import com.upchiapas.kahu.ui.theme.KahuBorder
import com.upchiapas.kahu.ui.theme.KahuDarkCoffee
import com.upchiapas.kahu.ui.theme.KahuMutedText
import com.upchiapas.kahu.ui.theme.KahuRed
import com.upchiapas.kahu.ui.theme.KahuSand
import com.upchiapas.kahu.ui.theme.KahuTerracotta
import com.upchiapas.kahu.ui.theme.KahuWhite

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NewAppointmentSheet(
    pets: List<Pet>,
    dates: List<String>,
    formState: NewAppointmentFormState,
    onSelectPet: (String, String) -> Unit,
    onSelectDate: (String) -> Unit,
    onSelectSlot: (String) -> Unit,
    onReasonChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = KahuSand,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Nueva cita",
                    style = MaterialTheme.typography.titleLarge,
                    color = KahuTerracotta
                )
                Text(
                    text = "✕",
                    fontSize = 20.sp,
                    color = KahuDarkCoffee,
                    modifier = Modifier
                        .clickable(onClick = onDismiss)
                        .padding(6.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Elegir mascota",
                style = MaterialTheme.typography.labelSmall,
                color = KahuMutedText
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                pets.forEach { pet ->
                    val selected = pet.id == formState.selectedPetId
                    SelectablePill(
                        label = pet.name,
                        selected = selected,
                        onClick = { onSelectPet(pet.id, pet.name) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Fecha",
                style = MaterialTheme.typography.labelSmall,
                color = KahuMutedText
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                dates.forEach { date ->
                    SelectablePill(
                        label = date,
                        selected = date == formState.selectedDate,
                        onClick = { onSelectDate(date) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Horarios disponibles (sin choques)",
                style = MaterialTheme.typography.labelSmall,
                color = KahuMutedText
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (formState.availableSlots.isEmpty()) {
                Text(
                    text = "No hay horarios libres para esta fecha. Elige otro día.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = KahuRed
                )
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    formState.availableSlots.forEach { slot ->
                        SelectablePill(
                            label = slot,
                            selected = slot == formState.selectedSlot,
                            onClick = { onSelectSlot(slot) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            KahuTextField(
                value = formState.reason,
                onValueChange = onReasonChange,
                placeholder = "Motivo de consulta (ej. Vacunación, Estética)",
                singleLine = false,
                minLines = 3
            )

            formState.error?.let { err ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = err, color = KahuRed, style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(modifier = Modifier.height(18.dp))

            KahuPrimaryButton(
                text = "Agendar cita",
                onClick = onSaveClick,
                enabled = formState.availableSlots.isNotEmpty()
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SelectablePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = if (selected) KahuTerracotta else KahuWhite,
        border = BorderStroke(1.dp, if (selected) KahuTerracotta else KahuBorder)
    ) {
        Text(
            text = label,
            color = if (selected) KahuWhite else KahuDarkCoffee,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}
