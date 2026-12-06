package com.upchiapas.kahu.features.appointments.presentation.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.kahu.features.appointments.presentation.components.SelectablePill
import com.upchiapas.kahu.features.appointments.presentation.viewmodels.NewAppointmentViewModel
import com.upchiapas.kahu.ui.components.FormField
import com.upchiapas.kahu.ui.components.LoadingButton
import com.upchiapas.kahu.ui.theme.KahuDarkCoffee
import com.upchiapas.kahu.ui.theme.KahuMutedText
import com.upchiapas.kahu.ui.theme.KahuRed
import com.upchiapas.kahu.ui.theme.KahuSand
import com.upchiapas.kahu.ui.theme.KahuTerracotta

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NewAppointmentSheet(
    onSaved: () -> Unit,
    onDismiss: () -> Unit,
    viewModel: NewAppointmentViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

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
                Text(text = "Nueva cita", style = MaterialTheme.typography.titleLarge, color = KahuTerracotta)
                IconButton(onClick = onDismiss) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Cerrar", tint = KahuDarkCoffee)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(text = "Elegir mascota", style = MaterialTheme.typography.labelSmall, color = KahuMutedText)
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.pets.forEach { pet ->
                    SelectablePill(
                        label = pet.name,
                        selected = pet.id == state.selectedPetId,
                        onClick = { viewModel.onSelectPet(pet.id, pet.name) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(text = "Fecha", style = MaterialTheme.typography.labelSmall, color = KahuMutedText)
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.dates.forEach { date ->
                    SelectablePill(
                        label = date,
                        selected = date == state.selectedDate,
                        onClick = { viewModel.onSelectDate(date) }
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
            if (state.availableSlots.isEmpty()) {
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
                    state.availableSlots.forEach { slot ->
                        SelectablePill(
                            label = slot,
                            selected = slot == state.selectedSlot,
                            onClick = { viewModel.onSelectSlot(slot) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            FormField(
                label = "Motivo de consulta",
                placeholder = "Ej. Vacunación, Estética",
                value = state.reason,
                onValueChange = viewModel::onReasonChange,
                error = state.errors["reason"],
                singleLine = false,
                minLines = 3
            )

            state.generalError?.let { err ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = err, color = KahuRed, style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(modifier = Modifier.height(16.dp))

            LoadingButton(
                text = "Agendar cita",
                isLoading = state.isSaving,
                enabled = state.availableSlots.isNotEmpty(),
                onClick = { viewModel.save(onSuccess = onSaved) }
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
