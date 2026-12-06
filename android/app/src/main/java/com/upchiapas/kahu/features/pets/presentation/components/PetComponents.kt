package com.upchiapas.kahu.features.pets.presentation.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.upchiapas.kahu.features.pets.domain.model.Pet
import com.upchiapas.kahu.ui.components.LoadingButton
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
fun PetCarouselCard(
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
            Text(text = pet.name, style = MaterialTheme.typography.titleLarge, color = KahuWhite)
            Text(text = pet.breed, style = MaterialTheme.typography.bodyMedium, color = KahuCream)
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
                Icon(
                    imageVector = Icons.Default.Pets,
                    contentDescription = null,
                    tint = KahuWhite,
                    modifier = Modifier.size((sizeDp * 0.45f).dp)
                )
            }
        }
    }
}

@Composable
fun PetStatPill(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(KahuTerracottaDark)
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Text(text = text, style = MaterialTheme.typography.labelSmall, color = KahuWhite)
    }
}

@Composable
fun FabMiniAction(
    icon: ImageVector,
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
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = KahuTerracotta,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = KahuDarkCoffee)
        }
    }
}

@Composable
fun EmptyPetsState(onRegisterPet: () -> Unit) {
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
                Icon(
                    imageVector = Icons.Default.Pets,
                    contentDescription = null,
                    tint = KahuTerracotta,
                    modifier = Modifier.size(48.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(text = "Aún no tienes mascotas", style = MaterialTheme.typography.titleLarge, color = KahuDarkCoffee)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Registra a tu primera mascota para ver su historial y agendar citas.",
            style = MaterialTheme.typography.bodyMedium,
            color = KahuMutedText,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(22.dp))
        LoadingButton(
            text = "Registrar mascota",
            isLoading = false,
            onClick = onRegisterPet,
            modifier = Modifier.width(220.dp)
        )
    }
}
