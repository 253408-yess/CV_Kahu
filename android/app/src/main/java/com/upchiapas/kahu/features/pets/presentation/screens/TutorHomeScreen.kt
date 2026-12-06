package com.upchiapas.kahu.features.pets.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.kahu.features.pets.presentation.components.EmptyPetsState
import com.upchiapas.kahu.features.pets.presentation.components.FabMiniAction
import com.upchiapas.kahu.features.pets.presentation.components.PetCarouselCard
import com.upchiapas.kahu.features.pets.presentation.viewmodels.TutorHomeViewModel
import com.upchiapas.kahu.ui.components.KahuCard
import com.upchiapas.kahu.ui.components.OfflineBanner
import com.upchiapas.kahu.ui.components.ProfileAvatarButton
import com.upchiapas.kahu.ui.theme.KahuCream
import com.upchiapas.kahu.ui.theme.KahuDarkCoffee
import com.upchiapas.kahu.ui.theme.KahuMutedText
import com.upchiapas.kahu.ui.theme.KahuSand
import com.upchiapas.kahu.ui.theme.KahuTerracotta
import com.upchiapas.kahu.ui.theme.KahuWhite

@Composable
fun TutorHomeScreen(
    onOpenPetDetail: (String) -> Unit,
    onOpenNewPet: () -> Unit,
    onOpenNewAppointment: () -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TutorHomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var fabExpanded by remember { mutableStateOf(false) }

    val firstName = state.userName.substringBefore(" ").ifBlank { "Tutor" }
    val currentPet = state.pets.getOrNull(state.selectedPetIndex)
    val latestRecord = currentPet?.let { pet -> state.allRecords.firstOrNull { it.petId == pet.id } }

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
                Column {
                    Text(
                        text = "¡Hola, $firstName!",
                        style = MaterialTheme.typography.headlineMedium,
                        color = KahuDarkCoffee
                    )
                    Text(
                        text = if (state.isOfflineMode) "Modo sin conexión activo" else "Tus mascotas al día",
                        style = MaterialTheme.typography.bodyMedium,
                        color = KahuMutedText,
                        modifier = Modifier.clickable(onClick = viewModel::toggleOfflinePreview)
                    )
                }
                ProfileAvatarButton(onClick = onOpenProfile)
            }

            if (state.isOfflineMode) {
                Spacer(modifier = Modifier.height(12.dp))
                OfflineBanner(onRetryClick = viewModel::retryConnection)
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (state.pets.isEmpty()) {
                EmptyPetsState(onRegisterPet = onOpenNewPet)
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    itemsIndexed(state.pets, key = { _, p -> p.id }) { index, pet ->
                        PetCarouselCard(
                            pet = pet,
                            isSelected = index == state.selectedPetIndex,
                            onClick = {
                                if (index == state.selectedPetIndex) {
                                    onOpenPetDetail(pet.id)
                                } else {
                                    viewModel.selectPetIndex(index)
                                }
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = "Cartilla Rápida",
                    style = MaterialTheme.typography.titleLarge,
                    color = KahuDarkCoffee
                )
                Spacer(modifier = Modifier.height(10.dp))

                if (currentPet != null) {
                    KahuCard(onClick = { onOpenPetDetail(currentPet.id) }) {
                        Text(
                            text = "Última nota médica: ${currentPet.name}",
                            style = MaterialTheme.typography.labelSmall,
                            color = KahuMutedText
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = latestRecord?.let { "${it.title}. ${it.summary}." }
                                ?: "Sin consultas registradas todavía.",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            color = KahuDarkCoffee
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Ver historial completo",
                            style = MaterialTheme.typography.labelSmall,
                            color = KahuTerracotta
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    KahuCard(onClick = { onOpenPetDetail(currentPet.id) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(KahuSand),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Pets,
                                    contentDescription = null,
                                    tint = KahuTerracotta,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Peso y Cuidados",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = KahuDarkCoffee
                                )
                                Text(
                                    text = "${currentPet.weightKg} · ${currentPet.careNotes}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = KahuMutedText
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(96.dp))
        }

        Column(
            horizontalAlignment = Alignment.End,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 16.dp)
        ) {
            if (fabExpanded) {
                FabMiniAction(
                    icon = Icons.Default.Pets,
                    label = "Nueva Mascota",
                    onClick = {
                        fabExpanded = false
                        onOpenNewPet()
                    }
                )
                Spacer(modifier = Modifier.height(10.dp))
                FabMiniAction(
                    icon = Icons.Default.CalendarMonth,
                    label = "Agendar Cita",
                    onClick = {
                        fabExpanded = false
                        onOpenNewAppointment()
                    }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
            FloatingActionButton(
                onClick = { fabExpanded = !fabExpanded },
                shape = CircleShape,
                containerColor = KahuTerracotta,
                contentColor = KahuWhite
            ) {
                Icon(
                    imageVector = if (fabExpanded) Icons.Default.Close else Icons.Default.Add,
                    contentDescription = "Acciones rápidas"
                )
            }
        }
    }
}
