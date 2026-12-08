package com.upchiapas.kahu.features.auth.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.kahu.features.auth.presentation.components.KahuLogoBadge
import com.upchiapas.kahu.features.auth.presentation.viewmodels.RegisterViewModel
import com.upchiapas.kahu.ui.components.FormField
import com.upchiapas.kahu.ui.components.LoadingButton
import com.upchiapas.kahu.ui.theme.KahuCream
import com.upchiapas.kahu.ui.theme.KahuMutedText
import com.upchiapas.kahu.ui.theme.KahuRed
import com.upchiapas.kahu.ui.theme.KahuSand
import com.upchiapas.kahu.ui.theme.KahuTerracotta
import com.upchiapas.kahu.ui.theme.KahuWhite

@Composable
fun RegisterScreen(
    onRegistered: () -> Unit,
    onBackToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RegisterViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.registered) {
        if (state.registered) onRegistered()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KahuCream)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        KahuLogoBadge(sizeDp = 64)
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Crear cuenta",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = KahuTerracotta
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Regístrate como tutor para cuidar a tus mascotas",
            style = MaterialTheme.typography.bodyMedium,
            color = KahuMutedText,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(18.dp))

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = KahuWhite,
            shadowElevation = 4.dp,
            border = BorderStroke(1.dp, KahuSand),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp)) {
                FormField(
                    label = "Nombre completo",
                    value = state.fullName,
                    onValueChange = viewModel::onNameChange,
                    error = state.errors["name"],
                    enabled = !state.isLoading
                )
                Spacer(modifier = Modifier.height(6.dp))

                FormField(
                    label = "Correo",
                    value = state.email,
                    onValueChange = viewModel::onEmailChange,
                    error = state.errors["email"],
                    enabled = !state.isLoading,
                    keyboardType = KeyboardType.Email
                )
                Spacer(modifier = Modifier.height(6.dp))

                FormField(
                    label = "Teléfono",
                    value = state.phone,
                    onValueChange = viewModel::onPhoneChange,
                    error = state.errors["phone"],
                    enabled = !state.isLoading,
                    keyboardType = KeyboardType.Phone
                )
                Spacer(modifier = Modifier.height(6.dp))

                FormField(
                    label = "Contraseña",
                    value = state.password,
                    onValueChange = viewModel::onPasswordChange,
                    error = state.errors["password"],
                    enabled = !state.isLoading,
                    keyboardType = KeyboardType.Password,
                    isPassword = true
                )
                Spacer(modifier = Modifier.height(6.dp))

                FormField(
                    label = "Confirmar contraseña",
                    value = state.confirmPassword,
                    onValueChange = viewModel::onConfirmChange,
                    error = state.errors["confirmPassword"],
                    enabled = !state.isLoading,
                    keyboardType = KeyboardType.Password,
                    isPassword = true
                )

                state.generalError?.let { err ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = err, color = KahuRed, style = MaterialTheme.typography.bodyMedium)
                }

                Spacer(modifier = Modifier.height(18.dp))

                LoadingButton(
                    text = "Registrarme",
                    isLoading = state.isLoading,
                    onClick = viewModel::register
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Ya tengo una cuenta · Iniciar sesión",
            color = KahuTerracotta,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .clickable(onClick = onBackToLogin)
                .padding(vertical = 8.dp)
        )
    }
}
