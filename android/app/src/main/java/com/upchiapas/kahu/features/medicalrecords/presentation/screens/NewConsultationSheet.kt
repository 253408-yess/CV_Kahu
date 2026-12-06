package com.upchiapas.kahu.features.medicalrecords.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.kahu.features.medicalrecords.presentation.viewmodels.NewConsultationViewModel
import com.upchiapas.kahu.features.pets.domain.model.Pet
import com.upchiapas.kahu.ui.components.FormField
import com.upchiapas.kahu.ui.components.LoadingButton
import com.upchiapas.kahu.ui.components.StatusChip
import com.upchiapas.kahu.ui.theme.KahuDarkCoffee
import com.upchiapas.kahu.ui.theme.KahuGreen
import com.upchiapas.kahu.ui.theme.KahuMutedText
import com.upchiapas.kahu.ui.theme.KahuRed
import com.upchiapas.kahu.ui.theme.KahuSand
import com.upchiapas.kahu.ui.theme.KahuTerracotta
import com.upchiapas.kahu.ui.theme.KahuWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewConsultationSheet(
    pet: Pet,
    onSaved: () -> Unit,
    onDismiss: () -> Unit,
    viewModel: NewConsultationViewModel = hiltViewModel()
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
                Text(text = "Nueva consulta", style = MaterialTheme.typography.titleLarge, color = KahuTerracotta)
                IconButton(onClick = onDismiss) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Cerrar", tint = KahuDarkCoffee)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = KahuWhite.copy(alpha = 0.72f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Paciente: ${pet.name} · ${pet.ownerName}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = KahuDarkCoffee,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            FormField(
                label = "Motivo de la consulta",
                value = state.reason,
                onValueChange = viewModel::onReasonChange,
                error = state.errors["reason"]
            )
            Spacer(modifier = Modifier.height(6.dp))
            FormField(
                label = "Diagnóstico",
                value = state.diagnosis,
                onValueChange = viewModel::onDiagnosisChange,
                error = state.errors["diagnosis"]
            )
            Spacer(modifier = Modifier.height(6.dp))
            FormField(
                label = "Tratamiento / indicaciones",
                value = state.treatment,
                onValueChange = viewModel::onTreatmentChange,
                error = state.errors["treatment"],
                singleLine = false,
                minLines = 3
            )
            Spacer(modifier = Modifier.height(6.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FormField(
                    label = "Peso (kg)",
                    value = state.weightKg,
                    onValueChange = viewModel::onWeightChange,
                    modifier = Modifier.weight(1f)
                )
                FormField(
                    label = "Próxima revisión",
                    value = state.nextCheckup,
                    onValueChange = viewModel::onNextCheckupChange,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusChip(text = "Atendida", backgroundColor = KahuGreen)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Se marca al guardar y se agrega al historial",
                    style = MaterialTheme.typography.bodyMedium,
                    color = KahuMutedText
                )
            }

            state.generalError?.let { err ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = err, color = KahuRed, style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(modifier = Modifier.height(16.dp))
            LoadingButton(
                text = "Guardar consulta",
                isLoading = state.isSaving,
                onClick = { viewModel.save(petId = pet.id, onSaved = onSaved) }
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
