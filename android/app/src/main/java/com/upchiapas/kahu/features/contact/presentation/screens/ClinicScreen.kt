package com.upchiapas.kahu.features.contact.presentation.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.kahu.features.contact.presentation.viewmodels.ClinicViewModel
import com.upchiapas.kahu.ui.components.KahuCard
import com.upchiapas.kahu.ui.components.LoadingButton
import com.upchiapas.kahu.ui.components.ProfileAvatarButton
import com.upchiapas.kahu.ui.components.SecondaryButton
import com.upchiapas.kahu.ui.components.StatusChip
import com.upchiapas.kahu.ui.theme.KahuCream
import com.upchiapas.kahu.ui.theme.KahuDarkCoffee
import com.upchiapas.kahu.ui.theme.KahuGreen
import com.upchiapas.kahu.ui.theme.KahuMutedText
import com.upchiapas.kahu.ui.theme.KahuSand
import com.upchiapas.kahu.ui.theme.KahuSandSoft
import com.upchiapas.kahu.ui.theme.KahuTerracotta

@Composable
fun ClinicScreen(
    onOpenContactForm: () -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ClinicViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val clinic = state.clinicInfo

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val granted = results.values.any { it }
        viewModel.onPermissionResult(granted)
        if (granted) {
            openGoogleMapsRoute(context, clinic.location.latitude, clinic.location.longitude, clinic.name)
        }
    }

    if (state.showPermissionRationale) {
        LocationPermissionScreen(
            onAllowClick = {
                locationPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            },
            onSkipClick = viewModel::onDismissPermissionRationale,
            modifier = modifier
        )
        return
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
                Text(text = "Clínica", style = MaterialTheme.typography.headlineMedium, color = KahuDarkCoffee)
                Text(text = "Cómo llegar y datos de contacto", style = MaterialTheme.typography.bodyMedium, color = KahuMutedText)
            }
            ProfileAvatarButton(onClick = onOpenProfile)
        }

        Spacer(modifier = Modifier.height(16.dp))

        MiniMapPreviewCard(
            onClick = {
                if (state.hasLocationPermission) {
                    openGoogleMapsRoute(context, clinic.location.latitude, clinic.location.longitude, clinic.name)
                } else {
                    viewModel.openPermissionRationale()
                }
            }
        )

        Spacer(modifier = Modifier.height(14.dp))

        KahuCard {
            Text(text = clinic.name, style = MaterialTheme.typography.titleMedium, color = KahuDarkCoffee)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = clinic.address, style = MaterialTheme.typography.bodyMedium, color = KahuMutedText)
            Spacer(modifier = Modifier.height(10.dp))
            StatusChip(
                text = state.distanceLabel,
                backgroundColor = if (state.hasLocationPermission) KahuGreen else KahuTerracotta
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Horario: ${clinic.schedule}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = KahuDarkCoffee
            )
            Text(text = "Tel. ${clinic.phone}", style = MaterialTheme.typography.bodyMedium, color = KahuMutedText)
        }

        state.manualFallbackNote?.let { note ->
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = KahuSandSoft,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = note,
                    style = MaterialTheme.typography.bodyMedium,
                    color = KahuDarkCoffee,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LoadingButton(
            text = "Cómo llegar",
            isLoading = false,
            onClick = {
                if (state.hasLocationPermission) {
                    openGoogleMapsRoute(context, clinic.location.latitude, clinic.location.longitude, clinic.name)
                } else {
                    viewModel.openPermissionRationale()
                }
            }
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            SecondaryButton(
                text = "Llamar",
                icon = Icons.Default.Phone,
                onClick = { openDialer(context, clinic.phone) },
                modifier = Modifier.weight(1f)
            )
            SecondaryButton(
                text = "Correo",
                icon = Icons.Default.Email,
                onClick = { openEmail(context, clinic.email) },
                modifier = Modifier.weight(1f)
            )
            SecondaryButton(
                text = "WhatsApp",
                icon = Icons.Default.Chat,
                onClick = { openWhatsApp(context, clinic.phone) },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = KahuSand,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "¿Tienes dudas?", style = MaterialTheme.typography.titleMedium, color = KahuDarkCoffee)
                    Text(text = "Escríbenos desde la app", style = MaterialTheme.typography.bodyMedium, color = KahuMutedText)
                }
                StatusChip(text = "Contáctanos", backgroundColor = KahuTerracotta, onClick = onOpenContactForm)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun LocationPermissionScreen(
    onAllowClick: () -> Unit,
    onSkipClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KahuCream)
            .padding(horizontal = 28.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = CircleShape,
            color = KahuSand,
            modifier = Modifier.size(110.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = KahuTerracotta,
                    modifier = Modifier.size(50.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Permite tu ubicación",
            style = MaterialTheme.typography.headlineMedium,
            color = KahuDarkCoffee,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "La usamos solo para calcular la distancia a la clínica y trazar tu ruta.",
            style = MaterialTheme.typography.bodyLarge,
            color = KahuMutedText,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))
        KahuCard {
            Text(text = "Si no la permites", style = MaterialTheme.typography.titleMedium, color = KahuDarkCoffee)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Puedes abrir Google Maps y escribir la dirección de la clínica a mano.",
                style = MaterialTheme.typography.bodyMedium,
                color = KahuMutedText
            )
        }
        Spacer(modifier = Modifier.height(32.dp))
        LoadingButton(text = "Permitir ubicación", isLoading = false, onClick = onAllowClick)
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Ahora no",
            color = KahuTerracotta,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier
                .clickable(onClick = onSkipClick)
                .padding(vertical = 8.dp)
        )
    }
}

@Composable
private fun MiniMapPreviewCard(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFEDE2D6))
            .clickable(onClick = onClick)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val gridColor = Color(0xFFDCCBB9)
            for (i in 1 until 6) {
                val x = size.width * i / 6
                drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 2f)
            }
            for (j in 1 until 4) {
                val y = size.height * j / 4
                drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 2f)
            }
            val route = Path().apply {
                moveTo(size.width * 0.14f, size.height * 0.78f)
                lineTo(size.width * 0.42f, size.height * 0.56f)
                lineTo(size.width * 0.74f, size.height * 0.32f)
            }
            drawPath(route, color = Color(0xFFB5A393), style = Stroke(width = 10f, cap = StrokeCap.Round))
            drawCircle(Color(0xFF3B82F6), radius = 14f, center = Offset(size.width * 0.24f, size.height * 0.70f))
            drawCircle(Color(0xFFB56547), radius = 18f, center = Offset(size.width * 0.74f, size.height * 0.30f))
        }
        Text(
            text = "Toca el mapa para ver la ruta",
            style = MaterialTheme.typography.labelSmall,
            color = KahuMutedText,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
        )
    }
}

fun openGoogleMapsRoute(context: Context, lat: Double, lng: Double, label: String) {
    val uri = Uri.parse("geo:$lat,$lng?q=$lat,$lng(${Uri.encode(label)})")
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
}

fun openDialer(context: Context, phone: String) {
    val clean = phone.filter { it.isDigit() || it == '+' }
    runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean"))) }
}

/** Abre el chat de WhatsApp con la clínica. Si el teléfono tiene 10 dígitos se le antepone la lada de México (52). */
fun openWhatsApp(context: Context, phone: String, message: String = "Hola, quiero información de Kahú") {
    val digits = phone.filter { it.isDigit() }
    val international = if (digits.length == 10) "52$digits" else digits
    val uri = Uri.parse("https://wa.me/$international?text=${Uri.encode(message)}")
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
}

fun openEmail(context: Context, email: String) {
    runCatching { context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$email"))) }
}
