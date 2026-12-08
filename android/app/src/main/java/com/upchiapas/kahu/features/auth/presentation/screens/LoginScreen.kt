package com.upchiapas.kahu.features.auth.presentation.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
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
import com.upchiapas.kahu.features.auth.presentation.components.KahuLogoBadge
import com.upchiapas.kahu.features.auth.presentation.viewmodels.LoginViewModel
import com.upchiapas.kahu.ui.components.FormField
import com.upchiapas.kahu.ui.components.LoadingButton
import com.upchiapas.kahu.ui.components.SecondaryButton
import com.upchiapas.kahu.ui.theme.KahuBorder
import com.upchiapas.kahu.ui.theme.KahuCream
import com.upchiapas.kahu.ui.theme.KahuDarkCoffee
import com.upchiapas.kahu.ui.theme.KahuMutedText
import com.upchiapas.kahu.ui.theme.KahuRed
import com.upchiapas.kahu.ui.theme.KahuSand
import com.upchiapas.kahu.ui.theme.KahuTerracotta
import com.upchiapas.kahu.ui.theme.KahuWhite

@Composable
fun LoginScreen(
    onLoggedIn: (UserRole) -> Unit,
    onGoToRegister: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { visible = true }

    LaunchedEffect(state.loggedInUser) {
        state.loggedInUser?.let { onLoggedIn(it.role) }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(KahuCream)
    ) {
        // Fondo orgánico superior cálido
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(270.dp)
        ) {
            val w = size.width
            val h = size.height
            val wave = Path().apply {
                moveTo(0f, 0f)
                lineTo(w, 0f)
                lineTo(w, h * 0.72f)
                quadraticTo(w * 0.5f, h * 1.06f, 0f, h * 0.78f)
                close()
            }
            drawPath(
                path = wave,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFEDD9CA), KahuSand.copy(alpha = 0.65f))
                )
            )
            drawCircle(
                color = KahuTerracotta.copy(alpha = 0.08f),
                radius = w * 0.34f,
                center = Offset(w * 0.92f, h * 0.14f)
            )
            drawCircle(
                color = KahuWhite.copy(alpha = 0.40f),
                radius = w * 0.22f,
                center = Offset(w * 0.08f, h * 0.32f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(450)) + slideInVertically(tween(450)) { -it / 3 }
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    KahuLogoBadge(sizeDp = 88)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Kahú",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = KahuTerracotta
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = KahuWhite.copy(alpha = 0.75f),
                        border = BorderStroke(1.dp, KahuSand)
                    ) {
                        Text(
                            text = "Cuidamos a quien te acompaña",
                            style = MaterialTheme.typography.bodyMedium,
                            color = KahuDarkCoffee,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Tarjeta elevada del formulario
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(550, delayMillis = 100)) + slideInVertically(tween(550, delayMillis = 100)) { it / 6 }
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = KahuWhite,
                    shadowElevation = 4.dp,
                    border = BorderStroke(1.dp, KahuSand),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Inicia sesión",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = KahuDarkCoffee
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Accede a tus mascotas, citas y expediente",
                            style = MaterialTheme.typography.bodyMedium,
                            color = KahuMutedText,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(18.dp))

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

                        AnimatedVisibility(visible = state.generalError != null) {
                            state.generalError?.let { message ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = KahuRed.copy(alpha = 0.10f),
                                    border = BorderStroke(1.dp, KahuRed.copy(alpha = 0.35f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ErrorOutline,
                                            contentDescription = null,
                                            tint = KahuRed,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = message,
                                            color = KahuRed,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        LoadingButton(
                            text = "Iniciar sesión",
                            isLoading = state.isLoading,
                            onClick = viewModel::login
                        )

                        if (state.canUseBiometric) {
                            Spacer(modifier = Modifier.height(10.dp))
                            SecondaryButton(
                                text = "Entrar con huella",
                                icon = Icons.Default.Fingerprint,
                                onClick = { viewModel.onBiometricClick(context) },
                                borderColor = KahuBorder,
                                textColor = KahuDarkCoffee,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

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

            Spacer(modifier = Modifier.height(18.dp))

            DemoAccountsCard(
                onSelectTutor = { viewModel.fillDemoCredentials("tutor@kahu.com", "123456") },
                onSelectAdmin = { viewModel.fillDemoCredentials("admin@kahu.com", "123456") }
            )
        }
    }

    if (state.showBiometricSheet) {
        BiometricFallbackSheet(
            onConfirm = viewModel::onConfirmBiometricFallback,
            onDismiss = viewModel::onDismissBiometricSheet
        )
    }
}
