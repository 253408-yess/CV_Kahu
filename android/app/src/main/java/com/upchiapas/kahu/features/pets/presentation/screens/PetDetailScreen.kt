package com.upchiapas.kahu.features.pets.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.kahu.features.medicalrecords.domain.model.RecordType
import com.upchiapas.kahu.features.medicalrecords.presentation.components.MedicalRecordCard
import com.upchiapas.kahu.features.pets.presentation.components.PetAvatarCircle
import com.upchiapas.kahu.features.pets.presentation.components.PetStatPill
import com.upchiapas.kahu.features.pets.presentation.viewmodels.PetDetailViewModel
import com.upchiapas.kahu.ui.components.BackHeaderRow
import com.upchiapas.kahu.ui.components.KahuCard
import com.upchiapas.kahu.ui.components.LoadingBox
import com.upchiapas.kahu.ui.theme.KahuCream
import com.upchiapas.kahu.ui.theme.KahuDarkCoffee
import com.upchiapas.kahu.ui.theme.KahuMutedText
import com.upchiapas.kahu.ui.theme.KahuSand
import com.upchiapas.kahu.ui.theme.KahuTerracotta
import com.upchiapas.kahu.ui.theme.KahuWhite

@Composable
fun PetDetailScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PetDetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val pet = state.pet

    if (pet == null) {
        LoadingBox(modifier = modifier.background(KahuCream))
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Historial", "Vacunas", "Datos")
    val filteredRecords = when (selectedTab) {
        1 -> state.records.filter { it.type == RecordType.VACCINE || it.type == RecordType.DEWORMING }
        else -> state.records
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KahuCream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 12.dp)
    ) {
        BackHeaderRow(onBackClick = onBackClick)

        Text(text = pet.name, style = MaterialTheme.typography.headlineMedium, color = KahuDarkCoffee)
        Text(text = pet.breed, style = MaterialTheme.typography.bodyMedium, color = KahuMutedText)

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = KahuTerracotta,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PetAvatarCircle(photoPath = pet.photoPath, sizeDp = 68)
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(text = pet.name, style = MaterialTheme.typography.titleLarge, color = KahuWhite)
                    Text(text = "${pet.species} · ${pet.breed}", style = MaterialTheme.typography.bodyMedium, color = KahuCream)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PetStatPill(pet.ageLabel)
                        PetStatPill(pet.weightKg)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
            shape = RoundedCornerShape(999.dp),
            color = KahuSand,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                tabs.forEachIndexed { idx, title ->
                    val active = idx == selectedTab
                    Surface(
                        onClick = { selectedTab = idx },
                        shape = RoundedCornerShape(999.dp),
                        color = if (active) KahuWhite else KahuSand,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) KahuTerracotta else KahuMutedText
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (selectedTab == 2) {
            KahuCard {
                DataRow("Especie", pet.species)
                DataRow("Raza", pet.breed)
                DataRow("Edad aproximada", pet.ageLabel)
                DataRow("Peso actual", pet.weightKg)
                DataRow("Cuidados", pet.careNotes)
            }
        } else if (filteredRecords.isEmpty()) {
            KahuCard {
                Text(
                    text = "Aún no hay registros en esta sección.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = KahuMutedText
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                filteredRecords.forEach { rec -> MedicalRecordCard(record = rec) }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun DataRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = KahuMutedText)
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = KahuDarkCoffee
        )
    }
}
