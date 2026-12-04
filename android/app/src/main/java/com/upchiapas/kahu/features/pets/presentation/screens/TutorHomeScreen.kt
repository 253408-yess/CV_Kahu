package com.upchiapas.kahu.features.pets.presentation.screens

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.upchiapas.kahu.core.ui.KahuCard
import com.upchiapas.kahu.core.ui.KahuPrimaryButton
import com.upchiapas.kahu.core.ui.KahuProfileAvatarButton
import com.upchiapas.kahu.core.ui.OfflineBanner
import com.upchiapas.kahu.features.medicalrecords.domain.model.MedicalRecord
import com.upchiapas.kahu.features.pets.domain.model.Pet
import com.upchiapas.kahu.ui.theme.KahuAvatarTan
import com.upchiapas.kahu.ui.theme.KahuBorder
import com.upchiapas.kahu.ui.theme.KahuCream
import com.upchiapas.kahu.ui.theme.KahuDarkCoffee
import com.upchiapas.kahu.ui.theme.KahuMutedText
import com.upchiapas.kahu.ui.theme.KahuSand
import com.upchiapas.kahu.ui.theme.KahuTerracotta
import com.upchiapas.kahu.ui.theme.KahuTerracottaDark
import com.upchiapas.kahu.ui.theme.KahuWhite

@Composable
fun TutorHomeScreen(
    userName: String,
    pets: List<Pet>,
    selectedPetIndex: Int,
    allRecords: List<MedicalRecord>,
    isOfflineMode: Boolean,
    onSelectPetIndex: (Int) -> Unit,
    onOpenPetDetail: (Pet) -> Unit,
    onOpenNewPet: () -> Unit,
    onOpenNewAppointment: () -> Unit,
    onOpenProfile: () -> Unit,
    onToggleOfflinePreview: () -> Unit,
    onRetryConnection: () -> Unit,
    modifier: Modifier = Modifier
) {
    var fabExpanded by remember { mutableStateOf(false) }
    val firstName = userName.substringBefore(" ").ifBlank { "Tutor" }
    val safeIndex = selectedPetIndex.coerceIn(0, (pets.size - 1).coerceAtLeast(0))
    val currentPet = pets.getOrNull(safeIndex)
    val latestRecord = currentPet?.let { pet -> allRecords.firstOrNull { it.petId == pet.id } }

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
                        text = if (isOfflineMode) "Modo sin conexión activo" else "Tus mascotas al día",
                        style = MaterialTheme.typography.bodyMedium,
                        color = KahuMutedText,
                        modifier = Modifier.clickable(onClick = onToggleOfflinePreview)
                    )
                }
                KahuProfileAvatarButton(onClick = onOpenProfile)
            }

            if (isOfflineMode) {
                Spacer(modifier = Modifier.height(12.dp))
                OfflineBanner(onRetryClick = onRetryConnection)
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (pets.isEmpty()) {
                EmptyPetsCard(onRegisterPet = onOpenNewPet)
            } else {
                // Carrusel de mascotas (igual que Figma 02.1)
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    itemsIndexed(pets, key = { _, p -> p.id }) { index, pet ->
                        PetCarouselCard(
                            pet = pet,
                            isSelected = index == safeIndex,
                            onClick = {
                                if (index == safeIndex) {
                                    onOpenPetDetail(pet)
                                } else {
                                    onSelectPetIndex(index)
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
                    KahuCard(onClick = { onOpenPetDetail(currentPet) }) {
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
                            text = "Toca para ver el historial completo →",
                            style = MaterialTheme.typography.labelSmall,
                            color = KahuTerracotta
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    KahuCard(onClick = { onOpenPetDetail(currentPet) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(KahuSand),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "🐾", fontSize = 16.sp)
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

        // Botón + desplegable (Nueva Mascota / Agendar Cita) como en Figma 02.1
        Column(
            horizontalAlignment = Alignment.End,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 16.dp)
        ) {
            if (fabExpanded) {
                FabMiniAction(
                    emoji = "🐾",
                    label = "Nueva Mascota",
                    onClick = {
                        fabExpanded = false
                        onOpenNewPet()
                    }
                )
                Spacer(modifier = Modifier.height(10.dp))
                FabMiniAction(
                    emoji = "📅",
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
                Text(
                    text = if (fabExpanded) "✕" else "+",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun PetCarouselCard(
    pet: Pet,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bgColor = if (isSelected) KahuTerracotta else KahuTerracotta.copy(alpha = 0.72f)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = bgColor,
        shadowElevation = if (isSelected) 4.dp else 1.dp,
        modifier = Modifier
            .width(220.dp)
            .height(236.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            PetAvatarCircle(photoPath = pet.photoPath, sizeDp = 82)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = pet.name,
                style = MaterialTheme.typography.titleLarge,
                color = KahuWhite
            )
            Text(
                text = pet.breed,
                style = MaterialTheme.typography.bodyMedium,
                color = KahuCream
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PetStatPill(pet.ageLabel)
                PetStatPill(pet.weightKg)
            }
        }
    }
}

@Composable
fun PetAvatarCircle(
    photoPath: String?,
    sizeDp: Int,
    modifier: Modifier = Modifier
) {
    val bitmap = remember(photoPath) {
        photoPath?.let { runCatching { BitmapFactory.decodeFile(it) }.getOrNull() }
    }
    Surface(
        shape = CircleShape,
        color = KahuAvatarTan,
        border = BorderStroke(3.dp, KahuCream),
        modifier = modifier.size(sizeDp.dp)
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Foto de mascota",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(contentAlignment = Alignment.Center) {
                Text(text = "🐶", fontSize = (sizeDp / 2.5f).sp)
            }
        }
    }
}

@Composable
private fun PetStatPill(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(KahuTerracottaDark)
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = KahuWhite
        )
    }
}

@Composable
private fun FabMiniAction(
    emoji: String,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = KahuWhite,
        shadowElevation = 3.dp,
        border = BorderStroke(1.dp, KahuBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = emoji, fontSize = 16.sp)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = KahuDarkCoffee
            )
        }
    }
}

@Composable
private fun EmptyPetsCard(onRegisterPet: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = CircleShape,
            color = KahuSand,
            modifier = Modifier.size(110.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(text = "🐾", fontSize = 42.sp)
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Aún no tienes mascotas",
            style = MaterialTheme.typography.titleLarge,
            color = KahuDarkCoffee
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Registra a tu primera mascota para ver su historial y agendar citas.",
            style = MaterialTheme.typography.bodyMedium,
            color = KahuMutedText,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(22.dp))
        KahuPrimaryButton(
            text = "Registrar mascota",
            onClick = onRegisterPet,
            modifier = Modifier.width(220.dp)
        )
    }
}
