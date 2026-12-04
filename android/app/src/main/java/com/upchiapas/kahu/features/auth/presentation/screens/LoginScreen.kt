package com.upchiapas.kahu.features.auth.presentation.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.upchiapas.kahu.core.ui.KahuPrimaryButton
import com.upchiapas.kahu.core.ui.KahuSecondaryButton
import com.upchiapas.kahu.core.ui.KahuTextField
import com.upchiapas.kahu.ui.theme.KahuBorder
import com.upchiapas.kahu.ui.theme.KahuCream
import com.upchiapas.kahu.ui.theme.KahuDarkCoffee
import com.upchiapas.kahu.ui.theme.KahuMutedText
import com.upchiapas.kahu.ui.theme.KahuRed
import com.upchiapas.kahu.ui.theme.KahuSandSoft
import com.upchiapas.kahu.ui.theme.KahuTerracotta
import com.upchiapas.kahu.ui.theme.KahuWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    uiState: LoginUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onLoginClick: () -> Unit,
    onBiometricClick: (android.content.Context) -> Unit,
    onConfirmBiometricFallback: () -> Unit,
    onDismissBiometricSheet: () -> Unit,
    onFillDemoCredentials: (String, String) -> Unit,
    onNavigateToRegister: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KahuCream)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Kahú",
            style = MaterialTheme.typography.displaySmall,
            color = KahuTerracotta
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Cuidamos a quien te acompaña",
            style = MaterialTheme.typography.bodyMedium,
            color = KahuMutedText
        )

        Spacer(modifier = Modifier.height(36.dp))

        KahuTextField(
            value = uiState.email,
            onValueChange = onEmailChange,
            placeholder = "Correo",
            enabled = !uiState.isLoading,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )

        Spacer(modifier = Modifier.height(14.dp))

        KahuTextField(
            value = uiState.password,
            onValueChange = onPasswordChange,
            placeholder = "Contraseña",
            enabled = !uiState.isLoading,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )

        uiState.error?.let { message ->
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = message,
                color = KahuRed,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        KahuPrimaryButton(
            text = "Iniciar sesión",
            onClick = onLoginClick,
            isLoading = uiState.isLoading
        )

        if (uiState.canUseBiometric) {
            Spacer(modifier = Modifier.height(12.dp))
            KahuSecondaryButton(
                text = "🔒 Entrar con huella",
                onClick = { onBiometricClick(context) },
                borderColor = KahuBorder,
                textColor = KahuDarkCoffee,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "¿No tienes una cuenta? ",
                style = MaterialTheme.typography.bodyMedium,
                color = KahuMutedText
            )
            Text(
                text = "Regístrate",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = KahuTerracotta,
                modifier = Modifier
                    .clickable(onClick = onNavigateToRegister)
                    .padding(vertical = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Accesos rápidos de prueba para demostración
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = KahuSandSoft,
            border = BorderStroke(1.dp, KahuBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Cuentas de prueba rápidas",
                    style = MaterialTheme.typography.labelSmall,
                    color = KahuMutedText
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    DemoAccountChip(
                        label = "Tutor",
                        onClick = { onFillDemoCredentials("tutor@kahu.com", "123456") },
                        modifier = Modifier.weight(1f)
                    )
                    DemoAccountChip(
                        label = "Admin (Veterinaria)",
                        onClick = { onFillDemoCredentials("admin@kahu.com", "123456") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    if (uiState.showBiometricSheet) {
        ModalBottomSheet(
            onDismissRequest = onDismissBiometricSheet,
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
                    onClick = onConfirmBiometricFallback,
                    shape = CircleShape,
                    color = KahuCream,
                    border = BorderStroke(2.dp, KahuTerracotta),
                    modifier = Modifier.size(72.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = "☝️", fontSize = 30.sp)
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
                KahuPrimaryButton(
                    text = "Confirmar huella",
                    onClick = onConfirmBiometricFallback
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Usar contraseña",
                    color = KahuTerracotta,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier
                        .clickable(onClick = onDismissBiometricSheet)
                        .padding(vertical = 8.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun DemoAccountChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = KahuWhite,
        border = BorderStroke(1.dp, KahuBorder),
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = KahuDarkCoffee
            )
        }
    }
}
