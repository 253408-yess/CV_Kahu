package com.upchiapas.kahu.features.medicalrecords.presentation.screens

import androidx.compose.foundation.clickable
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
import com.upchiapas.kahu.core.ui.StatusChip
import com.upchiapas.kahu.features.pets.domain.model.Pet
import com.upchiapas.kahu.features.pets.presentation.viewmodels.NewConsultationFormState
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
    formState: NewConsultationFormState,
    onReasonChange: (String) -> Unit,
    onDiagnosisChange: (String) -> Unit,
    onTreatmentChange: (String) -> Unit,
    onWeightChange: (String) -> Unit,
    onNextCheckupChange: (String) -> Unit,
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
                    text = "Nueva consulta",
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

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = KahuWhite.copy(alpha = 0.7f),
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
            KahuTextField(
                value = formState.reason,
                onValueChange = onReasonChange,
                placeholder = "Motivo de la consulta"
            )
            Spacer(modifier = Modifier.height(10.dp))
            KahuTextField(
                value = formState.diagnosis,
                onValueChange = onDiagnosisChange,
                placeholder = "Diagnóstico"
            )
            Spacer(modifier = Modifier.height(10.dp))
            KahuTextField(
                value = formState.treatment,
                onValueChange = onTreatmentChange,
                placeholder = "Tratamiento / indicaciones",
                singleLine = false,
                minLines = 3
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KahuTextField(
                    value = formState.weightKg,
                    onValueChange = onWeightChange,
                    placeholder = "Peso (kg)",
                    modifier = Modifier.weight(1f)
                )
                KahuTextField(
                    value = formState.nextCheckup,
                    onValueChange = onNextCheckupChange,
                    placeholder = "Próxima revisión",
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

            formState.error?.let { err ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = err, color = KahuRed, style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(modifier = Modifier.height(18.dp))
            KahuPrimaryButton(
                text = "Guardar consulta",
                onClick = onSaveClick
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
