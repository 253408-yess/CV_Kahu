package com.upchiapas.kahu.features.home.presentation.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.kahu.features.contact.presentation.screens.openDialer
import com.upchiapas.kahu.features.home.presentation.viewmodels.AdminPatientDetailViewModel
import com.upchiapas.kahu.features.medicalrecords.presentation.components.MedicalRecordCard
import com.upchiapas.kahu.features.medicalrecords.presentation.screens.NewConsultationSheet
import com.upchiapas.kahu.ui.components.BackHeaderRow
import com.upchiapas.kahu.ui.components.KahuCard
import com.upchiapas.kahu.ui.components.LoadingBox
import com.upchiapas.kahu.ui.components.LoadingButton
import com.upchiapas.kahu.ui.components.SecondaryButton
import com.upchiapas.kahu.ui.theme.KahuCream
import com.upchiapas.kahu.ui.theme.KahuDarkCoffee
import com.upchiapas.kahu.ui.theme.KahuMutedText

@Composable
fun AdminPatientDetailScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AdminPatientDetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val pet = state.pet
    var showNewConsultation by remember { mutableStateOf(false) }

    if (pet == null) {
        LoadingBox(modifier = modifier.background(KahuCream))
        return
    }

    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KahuCream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 12.dp)
    ) {
        BackHeaderRow(onBackClick = onBackClick)

        Text(text = pet.name, style = MaterialTheme.typography.headlineMedium, color = KahuDarkCoffee)
        Text(
            text = "${pet.breed} · ${pet.ageLabel} · ${pet.weightKg}",
            style = MaterialTheme.typography.bodyMedium,
            color = KahuMutedText
        )

        Spacer(modifier = Modifier.height(16.dp))

        KahuCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "TUTOR", style = MaterialTheme.typography.labelSmall, color = KahuMutedText)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(text = pet.ownerName, style = MaterialTheme.typography.titleMedium, color = KahuDarkCoffee)
                    Text(text = "Tel. ${pet.ownerPhone}", style = MaterialTheme.typography.bodyMedium, color = KahuMutedText)
                }
                Spacer(modifier = Modifier.width(10.dp))
                SecondaryButton(
                    text = "Llamar",
                    icon = Icons.Default.Phone,
                    onClick = { openDialer(context, pet.ownerPhone) }
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
        Text(text = "Historial médico", style = MaterialTheme.typography.titleLarge, color = KahuDarkCoffee)
        Spacer(modifier = Modifier.height(10.dp))

        if (state.records.isEmpty()) {
            KahuCard {
                Text(
                    text = "Sin consultas registradas todavía.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = KahuMutedText
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                state.records.forEach { rec -> MedicalRecordCard(record = rec) }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))
        LoadingButton(
            text = "+ Nueva consulta",
            isLoading = false,
            onClick = { showNewConsultation = true }
        )
        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showNewConsultation) {
        NewConsultationSheet(
            pet = pet,
            onSaved = { showNewConsultation = false },
            onDismiss = { showNewConsultation = false }
        )
    }
}
