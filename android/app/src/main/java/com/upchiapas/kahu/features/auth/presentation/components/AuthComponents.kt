package com.upchiapas.kahu.features.auth.presentation.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.upchiapas.kahu.ui.components.LoadingButton
import com.upchiapas.kahu.ui.theme.KahuBorder
import com.upchiapas.kahu.ui.theme.KahuCream
import com.upchiapas.kahu.ui.theme.KahuDarkCoffee
import com.upchiapas.kahu.ui.theme.KahuMutedText
import com.upchiapas.kahu.ui.theme.KahuSand
import com.upchiapas.kahu.ui.theme.KahuSandSoft
import com.upchiapas.kahu.ui.theme.KahuTerracotta
import com.upchiapas.kahu.ui.theme.KahuWhite

/**
 * Logo oficial de Kahú: emblema terracota con halo animado suave,
 * huella veterinaria y acento de corazón.
 */
@Composable
fun KahuLogoBadge(
    modifier: Modifier = Modifier,
    sizeDp: Int = 92
) {
    val pulse = rememberInfiniteTransition(label = "kahu_logo_pulse")
    val ringScale by pulse.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ring_scale"
    )
    val ringAlpha by pulse.animateFloat(
        initialValue = 0.24f,
        targetValue = 0.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ring_alpha"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size((sizeDp + 24).dp)
    ) {
        // Halo animado exterior
        Box(
            modifier = Modifier
                .size((sizeDp + 16).dp)
                .scale(ringScale)
                .clip(CircleShape)
                .background(KahuTerracotta.copy(alpha = ringAlpha))
        )

        // Emblema principal con degradado cálido
        Surface(
            shape = CircleShape,
            shadowElevation = 6.dp,
            border = BorderStroke(2.5.dp, KahuWhite),
            modifier = Modifier.size(sizeDp.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFFC87453), KahuTerracotta, Color(0xFF964B30))
                    )
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Pets,
                    contentDescription = "Logo Kahú",
                    tint = KahuWhite,
                    modifier = Modifier.size((sizeDp * 0.50f).dp)
                )
            }
        }

        // Insignia pequeña de corazón veterinario
        Surface(
            shape = CircleShape,
            color = KahuWhite,
            shadowElevation = 3.dp,
            border = BorderStroke(1.5.dp, KahuSand),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (-10).dp, y = (-10).dp)
                .size((sizeDp * 0.30f).dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    tint = KahuTerracotta,
                    modifier = Modifier.size((sizeDp * 0.16f).dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BiometricFallbackSheet(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = KahuWhite,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                onClick = onConfirm,
                shape = CircleShape,
                color = KahuCream,
                border = BorderStroke(2.dp, KahuTerracotta),
                modifier = Modifier.size(72.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Fingerprint,
                        contentDescription = "Sensor de huella",
                        tint = KahuTerracotta,
                        modifier = Modifier.size(38.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Confirma tu identidad",
                style = MaterialTheme.typography.titleMedium,
                color = KahuDarkCoffee
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Toca el sensor de huella para entrar a Kahú",
                style = MaterialTheme.typography.bodyMedium,
                color = KahuMutedText,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(20.dp))
            LoadingButton(text = "Confirmar huella", isLoading = false, onClick = onConfirm)
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Usar contraseña",
                color = KahuTerracotta,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier
                    .clickable(onClick = onDismiss)
                    .padding(vertical = 8.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun DemoAccountsCard(
    onSelectTutor: () -> Unit,
    onSelectAdmin: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = KahuSandSoft,
        border = BorderStroke(1.dp, KahuBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Acceso rápido de prueba",
                style = MaterialTheme.typography.labelSmall,
                color = KahuMutedText,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                DemoAccountChip(
                    label = "Tutor",
                    icon = Icons.Default.Pets,
                    onClick = onSelectTutor,
                    modifier = Modifier.weight(1f)
                )
                DemoAccountChip(
                    label = "Admin",
                    icon = Icons.Default.MedicalServices,
                    onClick = onSelectAdmin,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun DemoAccountChip(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = KahuWhite,
        border = BorderStroke(1.dp, KahuBorder),
        shadowElevation = 1.dp,
        modifier = modifier
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = KahuTerracotta,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = KahuDarkCoffee
            )
        }
    }
}
