package com.upchiapas.kahu.features.home.presentation.screens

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.upchiapas.kahu.core.ui.KahuCard
import com.upchiapas.kahu.core.ui.KahuPrimaryButton
import com.upchiapas.kahu.core.ui.KahuSecondaryButton
import com.upchiapas.kahu.features.contact.presentation.screens.openDialer
import com.upchiapas.kahu.features.medicalrecords.domain.model.MedicalRecord
import com.upchiapas.kahu.features.pets.domain.model.Pet
import com.upchiapas.kahu.features.pets.presentation.screens.MedicalRecordCard
import com.upchiapas.kahu.ui.theme.KahuCream
import com.upchiapas.kahu.ui.theme.KahuDarkCoffee
import com.upchiapas.kahu.ui.theme.KahuMutedText

@Composable
fun AdminPatientDetailScreen(
    pet: Pet,
    records: List<MedicalRecord>,
    onBackClick: () -> Unit,
    onOpenNewConsultation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KahuCream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 16.dp)
    ) {
        Text(
            text = "← Volver",
            color = KahuDarkCoffee,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .clickable(onClick = onBackClick)
                .padding(vertical = 6.dp)
        )

        Text(
            text = pet.name,
            style = MaterialTheme.typography.headlineMedium,
            color = KahuDarkCoffee
        )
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
                    Text(
                        text = "TUTOR",
                        style = MaterialTheme.typography.labelSmall,
                        color = KahuMutedText
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = pet.ownerName,
                        style = MaterialTheme.typography.titleMedium,
                        color = KahuDarkCoffee
                    )
                    Text(
                        text = "Tel. ${pet.ownerPhone}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = KahuMutedText
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                KahuSecondaryButton(
                    text = "Llamar",
                    onClick = { openDialer(context, pet.ownerPhone) }
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Historial médico",
            style = MaterialTheme.typography.titleLarge,
            color = KahuDarkCoffee
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (records.isEmpty()) {
            KahuCard {
                Text(
                    text = "Sin consultas registradas todavía.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = KahuMutedText
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                records.forEach { rec ->
                    MedicalRecordCard(record = rec)
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        KahuPrimaryButton(
            text = "+ Nueva consulta",
            onClick = onOpenNewConsultation
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}
