package com.upchiapas.kahu.features.auth.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.upchiapas.kahu.core.ui.KahuPrimaryButton
import com.upchiapas.kahu.core.ui.KahuTextField
import com.upchiapas.kahu.ui.theme.KahuCream
import com.upchiapas.kahu.ui.theme.KahuMutedText
import com.upchiapas.kahu.ui.theme.KahuRed
import com.upchiapas.kahu.ui.theme.KahuTerracotta

@Composable
fun RegisterScreen(
    uiState: RegisterUiState,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onRegisterClick: () -> Unit,
    onBackToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KahuCream)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Regístrate",
            style = MaterialTheme.typography.headlineMedium,
            color = KahuTerracotta
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Crea tu cuenta de tutor para gestionar a tus mascotas",
            style = MaterialTheme.typography.bodyMedium,
            color = KahuMutedText
        )

        Spacer(modifier = Modifier.height(24.dp))

        KahuTextField(
            value = uiState.fullName,
            onValueChange = onNameChange,
            placeholder = "Nombre completo",
            enabled = !uiState.isLoading
        )
        Spacer(modifier = Modifier.height(12.dp))

        KahuTextField(
            value = uiState.email,
            onValueChange = onEmailChange,
            placeholder = "Correo",
            enabled = !uiState.isLoading,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )
        Spacer(modifier = Modifier.height(12.dp))

        KahuTextField(
            value = uiState.phone,
            onValueChange = onPhoneChange,
            placeholder = "Teléfono",
            enabled = !uiState.isLoading,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
        )
        Spacer(modifier = Modifier.height(12.dp))

        KahuTextField(
            value = uiState.password,
            onValueChange = onPasswordChange,
            placeholder = "Contraseña",
            enabled = !uiState.isLoading,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )
        Spacer(modifier = Modifier.height(12.dp))

        KahuTextField(
            value = uiState.confirmPassword,
            onValueChange = onConfirmPasswordChange,
            placeholder = "Confirmar contraseña",
            enabled = !uiState.isLoading,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )

        uiState.error?.let { err ->
            Spacer(modifier = Modifier.height(10.dp))
            Text(text = err, color = KahuRed, style = MaterialTheme.typography.bodyMedium)
        }

        Spacer(modifier = Modifier.height(24.dp))

        KahuPrimaryButton(
            text = "Registrarme",
            onClick = onRegisterClick,
            isLoading = uiState.isLoading
        )

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Ya tengo una cuenta",
            color = KahuMutedText,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .clickable(onClick = onBackToLogin)
                .padding(vertical = 8.dp)
        )
    }
}
