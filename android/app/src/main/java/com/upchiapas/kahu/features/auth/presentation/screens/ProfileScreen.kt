package com.upchiapas.kahu.features.auth.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.upchiapas.kahu.core.ui.KahuCard
import com.upchiapas.kahu.core.ui.KahuSecondaryButton
import com.upchiapas.kahu.core.ui.StatusChip
import com.upchiapas.kahu.features.auth.domain.model.UserRole
import com.upchiapas.kahu.ui.theme.KahuCream
import com.upchiapas.kahu.ui.theme.KahuDarkCoffee
import com.upchiapas.kahu.ui.theme.KahuMutedText
import com.upchiapas.kahu.ui.theme.KahuRed
import com.upchiapas.kahu.ui.theme.KahuSand
import com.upchiapas.kahu.ui.theme.KahuTerracotta
import com.upchiapas.kahu.ui.theme.KahuWhite

@Composable
fun ProfileScreen(
    uiState: ProfileUiState,
    onBackClick: () -> Unit,
    onToggleBiometric: (Boolean) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val user = uiState.user
    val roleLabel = if (user?.role == UserRole.ADMIN) "Admin" else "Tutor"

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KahuCream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        Text(
            text = "← Volver",
            color = KahuDarkCoffee,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .clickable(onClick = onBackClick)
                .padding(vertical = 8.dp)
        )

        Text(
            text = "Mi perfil",
            style = MaterialTheme.typography.headlineMedium,
            color = KahuDarkCoffee
        )

        Spacer(modifier = Modifier.height(24.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = CircleShape,
                color = KahuSand,
                modifier = Modifier.size(84.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = "👤", fontSize = 36.sp)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = user?.name ?: "Usuario Kahú",
                style = MaterialTheme.typography.titleLarge,
                color = KahuDarkCoffee
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = user?.email ?: "",
                style = MaterialTheme.typography.bodyMedium,
                color = KahuMutedText
            )
            Spacer(modifier = Modifier.height(8.dp))
            StatusChip(text = roleLabel, backgroundColor = KahuTerracotta)
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "SEGURIDAD",
            style = MaterialTheme.typography.labelSmall,
            color = KahuMutedText
        )
        Spacer(modifier = Modifier.height(8.dp))
        PreferenceSwitchCard(
            title = "Entrar con huella",
            subtitle = "Úsala en lugar de la contraseña",
            checked = uiState.biometricEnabled,
            onCheckedChange = onToggleBiometric
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "NOTIFICACIONES",
            style = MaterialTheme.typography.labelSmall,
            color = KahuMutedText
        )
        Spacer(modifier = Modifier.height(8.dp))
        PreferenceSwitchCard(
            title = "Avisos de citas",
            subtitle = "Confirmaciones y recordatorios",
            checked = uiState.notificationsEnabled,
            onCheckedChange = onToggleNotifications
        )

        Spacer(modifier = Modifier.height(32.dp))

        KahuSecondaryButton(
            text = "Cerrar sesión",
            onClick = onLogoutClick,
            borderColor = KahuRed,
            textColor = KahuRed,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Kahú 1.0",
            style = MaterialTheme.typography.bodyMedium,
            color = KahuMutedText,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

@Composable
private fun PreferenceSwitchCard(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    KahuCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = KahuDarkCoffee
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = KahuMutedText
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = KahuWhite,
                    checkedTrackColor = KahuTerracotta
                )
            )
        }
    }
}
