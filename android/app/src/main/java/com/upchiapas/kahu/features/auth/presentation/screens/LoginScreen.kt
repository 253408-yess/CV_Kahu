package com.upchiapas.kahu.features.auth.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.kahu.features.auth.domain.model.UserRole
import com.upchiapas.kahu.features.auth.presentation.components.BiometricFallbackSheet
import com.upchiapas.kahu.features.auth.presentation.components.DemoAccountsCard
import com.upchiapas.kahu.features.auth.presentation.viewmodels.LoginViewModel
import com.upchiapas.kahu.ui.components.FormField
import com.upchiapas.kahu.ui.components.LoadingButton
import com.upchiapas.kahu.ui.components.SecondaryButton
import com.upchiapas.kahu.ui.theme.KahuBorder
import com.upchiapas.kahu.ui.theme.KahuCream
import com.upchiapas.kahu.ui.theme.KahuDarkCoffee
import com.upchiapas.kahu.ui.theme.KahuMutedText
import com.upchiapas.kahu.ui.theme.KahuRed
import com.upchiapas.kahu.ui.theme.KahuTerracotta

@Composable
fun LoginScreen(
    onLoggedIn: (UserRole) -> Unit,
    onGoToRegister: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(state.loggedInUser) {
        state.loggedInUser?.let { onLoggedIn(it.role) }
    }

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

        Spacer(modifier = Modifier.height(32.dp))

        FormField(
            label = "Correo",
            value = state.email,
            onValueChange = viewModel::onEmailChange,
            error = state.errors["email"],
            enabled = !state.isLoading,
            keyboardType = KeyboardType.Email
        )
        Spacer(modifier = Modifier.height(8.dp))

        FormField(
            label = "Contraseña",
            value = state.password,
            onValueChange = viewModel::onPasswordChange,
            error = state.errors["password"],
            enabled = !state.isLoading,
            keyboardType = KeyboardType.Password,
            isPassword = true
        )

        state.generalError?.let { message ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = message,
                color = KahuRed,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        LoadingButton(
            text = "Iniciar sesión",
            isLoading = state.isLoading,
            onClick = viewModel::login
        )

        if (state.canUseBiometric) {
            Spacer(modifier = Modifier.height(12.dp))
            SecondaryButton(
                text = "Entrar con huella",
                icon = Icons.Default.Fingerprint,
                onClick = { viewModel.onBiometricClick(context) },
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
                    .clickable(onClick = onGoToRegister)
                    .padding(vertical = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        DemoAccountsCard(
            onSelectTutor = { viewModel.fillDemoCredentials("tutor@kahu.com", "123456") },
            onSelectAdmin = { viewModel.fillDemoCredentials("admin@kahu.com", "123456") }
        )
    }

    if (state.showBiometricSheet) {
        BiometricFallbackSheet(
            onConfirm = viewModel::onConfirmBiometricFallback,
            onDismiss = viewModel::onDismissBiometricSheet
        )
    }
}
