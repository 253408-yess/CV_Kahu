package com.upchiapas.kahu.features.home.presentation.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.upchiapas.kahu.core.ui.KahuCard
import com.upchiapas.kahu.core.ui.KahuProfileAvatarButton
import com.upchiapas.kahu.core.ui.KahuTextField
import com.upchiapas.kahu.features.pets.domain.model.Pet
import com.upchiapas.kahu.ui.theme.KahuAvatarTan
import com.upchiapas.kahu.ui.theme.KahuCream
import com.upchiapas.kahu.ui.theme.KahuDarkCoffee
import com.upchiapas.kahu.ui.theme.KahuMutedText
import com.upchiapas.kahu.ui.theme.KahuWhite

@Composable
fun AdminPatientsScreen(
    pets: List<Pet>,
    onSelectPatient: (Pet) -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(pets, query) {
        val q = query.trim()
        if (q.isEmpty()) pets
        else pets.filter {
            it.name.contains(q, ignoreCase = true) ||
                it.ownerName.contains(q, ignoreCase = true) ||
                it.breed.contains(q, ignoreCase = true)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KahuCream)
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
                    text = "Pacientes",
                    style = MaterialTheme.typography.headlineMedium,
                    color = KahuDarkCoffee
                )
                Text(
                    text = "Mascotas registradas",
                    style = MaterialTheme.typography.bodyMedium,
                    color = KahuMutedText
                )
            }
            KahuProfileAvatarButton(onClick = onOpenProfile)
        }

        Spacer(modifier = Modifier.height(14.dp))

        KahuTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = "Buscar por mascota o dueño"
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (filtered.isEmpty()) {
            KahuCard {
                Text(
                    text = "No se encontraron pacientes con \"$query\".",
                    style = MaterialTheme.typography.bodyLarge,
                    color = KahuMutedText
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                filtered.forEach { pet ->
                    KahuCard(onClick = { onSelectPatient(pet) }) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = KahuAvatarTan,
                                modifier = Modifier.size(46.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = pet.name.firstOrNull()?.uppercase() ?: "M",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = KahuWhite
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = pet.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = KahuDarkCoffee
                                )
                                Text(
                                    text = "${pet.breed} · Dueño: ${pet.ownerName}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = KahuMutedText
                                )
                            }
                            Text(text = "›", fontSize = 22.sp, color = KahuMutedText)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
