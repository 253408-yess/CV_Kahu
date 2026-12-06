package com.upchiapas.kahu.features.contact.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.kahu.features.contact.presentation.viewmodels.ContactViewModel
import com.upchiapas.kahu.ui.components.BackHeaderRow
import com.upchiapas.kahu.ui.components.FormField
import com.upchiapas.kahu.ui.components.LoadingButton
import com.upchiapas.kahu.ui.theme.KahuCream
import com.upchiapas.kahu.ui.theme.KahuDarkCoffee
import com.upchiapas.kahu.ui.theme.KahuGreen
import com.upchiapas.kahu.ui.theme.KahuMutedText
import com.upchiapas.kahu.ui.theme.KahuRed
import com.upchiapas.kahu.ui.theme.KahuSand

@Composable
fun ContactScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ContactViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KahuCream)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 12.dp)
    ) {
        BackHeaderRow(onBackClick = onBackClick)

        Text(text = "Contáctanos", style = MaterialTheme.typography.headlineMedium, color = KahuDarkCoffee)
        Text(text = "Te respondemos por correo", style = MaterialTheme.typography.bodyMedium, color = KahuMutedText)

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = KahuSand,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                FormField(
                    label = "Nombre",
                    value = state.name,
                    onValueChange = viewModel::onNameChange,
                    error = state.errors["name"]
                )
                Spacer(modifier = Modifier.height(6.dp))

                FormField(
                    label = "Correo",
                    value = state.email,
                    onValueChange = viewModel::onEmailChange,
                    error = state.errors["email"],
                    keyboardType = KeyboardType.Email
                )
                Spacer(modifier = Modifier.height(6.dp))

                FormField(
                    label = "Asunto",
                    value = state.subject,
                    onValueChange = viewModel::onSubjectChange,
                    error = state.errors["subject"]
                )
                Spacer(modifier = Modifier.height(6.dp))

                FormField(
                    label = "Mensaje",
                    placeholder = "Escribe tu mensaje...",
                    value = state.message,
                    onValueChange = viewModel::onMessageChange,
                    error = state.errors["message"],
                    singleLine = false,
                    minLines = 4
                )

                state.generalError?.let { err ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = err, color = KahuRed, style = MaterialTheme.typography.bodyMedium)
                }

                if (state.sentSuccess) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "¡Mensaje enviado! La clínica te responderá pronto.",
                        color = KahuGreen,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                LoadingButton(
                    text = "Enviar mensaje",
                    isLoading = state.isSending,
                    onClick = viewModel::submit
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Mínimo 10 caracteres",
                    style = MaterialTheme.typography.labelSmall,
                    color = KahuMutedText,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "También puedes llamar a la clínica",
            color = KahuMutedText,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .clickable { openDialer(context, state.clinicPhone) }
                .padding(vertical = 8.dp)
        )
    }
}
