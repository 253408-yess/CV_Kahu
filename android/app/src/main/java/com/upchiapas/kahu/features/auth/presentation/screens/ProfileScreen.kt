package com.upchiapas.kahu.features.auth.presentation.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.kahu.features.auth.domain.model.UserRole
import com.upchiapas.kahu.features.auth.presentation.viewmodels.ProfileViewModel
import com.upchiapas.kahu.ui.components.BackHeaderRow
import com.upchiapas.kahu.ui.components.KahuCard
import com.upchiapas.kahu.ui.components.SecondaryButton
import com.upchiapas.kahu.ui.components.StatusChip
import com.upchiapas.kahu.ui.theme.KahuCream
import com.upchiapas.kahu.ui.theme.KahuDarkCoffee
import com.upchiapas.kahu.ui.theme.KahuMutedText
import com.upchiapas.kahu.ui.theme.KahuRed
import com.upchiapas.kahu.ui.theme.KahuSand
import com.upchiapas.kahu.ui.theme.KahuTerracotta
import com.upchiapas.kahu.ui.theme.KahuWhite

@Composable
fun ProfileScreen(
    onBackClick: () -> Unit,
    onLoggedOut: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Android 13+: el permiso de notificaciones se pide aquí, justo cuando el usuario activa los avisos.
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> viewModel.onToggleNotifications(granted) }

    LaunchedEffect(state.loggedOut) {
        if (state.loggedOut) onLoggedOut()
    }

    val user = state.user
    val roleLabel = if (user?.role == UserRole.ADMIN) "Admin" else "Tutor"

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KahuCream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        BackHeaderRow(onBackClick = onBackClick)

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
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = KahuTerracotta,
                        modifier = Modifier.size(44.dp)
                    )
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
                text = user?.email.orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
                color = KahuMutedText
            )
            Spacer(modifier = Modifier.height(8.dp))
            StatusChip(text = roleLabel, backgroundColor = KahuTerracotta)
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(text = "SEGURIDAD", style = MaterialTheme.typography.labelSmall, color = KahuMutedText)
        Spacer(modifier = Modifier.height(8.dp))
        PreferenceSwitchCard(
            title = "Entrar con huella",
            subtitle = "Úsala en lugar de la contraseña",
            checked = state.biometricEnabled,
            onCheckedChange = viewModel::onToggleBiometric
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(text = "NOTIFICACIONES", style = MaterialTheme.typography.labelSmall, color = KahuMutedText)
        Spacer(modifier = Modifier.height(8.dp))
        PreferenceSwitchCard(
            title = "Avisos de citas",
            subtitle = "Confirmaciones y recordatorios",
            checked = state.notificationsEnabled,
            onCheckedChange = { enabled ->
                val needsPermission = enabled &&
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                    PackageManager.PERMISSION_GRANTED
                if (needsPermission) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    viewModel.onToggleNotifications(enabled)
                }
            }
        )

        Spacer(modifier = Modifier.height(32.dp))

        SecondaryButton(
            text = "Cerrar sesión",
            icon = Icons.AutoMirrored.Filled.Logout,
            onClick = viewModel::logout,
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
                Text(text = title, style = MaterialTheme.typography.titleMedium, color = KahuDarkCoffee)
                Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = KahuMutedText)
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
