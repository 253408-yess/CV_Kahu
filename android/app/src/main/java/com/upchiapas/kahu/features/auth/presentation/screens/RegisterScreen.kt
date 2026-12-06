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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.kahu.features.auth.presentation.viewmodels.RegisterViewModel
import com.upchiapas.kahu.ui.components.FormField
import com.upchiapas.kahu.ui.components.LoadingButton
import com.upchiapas.kahu.ui.theme.KahuCream
import com.upchiapas.kahu.ui.theme.KahuMutedText
import com.upchiapas.kahu.ui.theme.KahuRed
import com.upchiapas.kahu.ui.theme.KahuTerracotta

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

        Spacer(modifier = Modifier.height(20.dp))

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

        Spacer(modifier = Modifier.height(20.dp))

        LoadingButton(
            text = "Registrarme",
            isLoading = state.isLoading,
            onClick = viewModel::register
        )

        Spacer(modifier = Modifier.height(16.dp))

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
