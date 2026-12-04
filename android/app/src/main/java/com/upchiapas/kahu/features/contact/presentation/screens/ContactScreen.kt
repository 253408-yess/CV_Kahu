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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.upchiapas.kahu.core.ui.KahuPrimaryButton
import com.upchiapas.kahu.core.ui.KahuTextField
import com.upchiapas.kahu.features.contact.presentation.viewmodels.ContactFormState
import com.upchiapas.kahu.ui.theme.KahuCream
import com.upchiapas.kahu.ui.theme.KahuDarkCoffee
import com.upchiapas.kahu.ui.theme.KahuGreen
import com.upchiapas.kahu.ui.theme.KahuMutedText
import com.upchiapas.kahu.ui.theme.KahuRed
import com.upchiapas.kahu.ui.theme.KahuSand

@Composable
fun ContactScreen(
    formState: ContactFormState,
    clinicPhone: String,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onSubjectChange: (String) -> Unit,
    onMessageChange: (String) -> Unit,
    onSendClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KahuCream)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 16.dp)
    ) {
        Text(
            text = "← Volver",
            color = KahuDarkCoffee,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .clickable(onClick = onBackClick)
                .padding(vertical = 6.dp)
        )

        Text(
            text = "Contáctanos",
            style = MaterialTheme.typography.headlineMedium,
            color = KahuDarkCoffee
        )
        Text(
            text = "Te respondemos por correo",
            style = MaterialTheme.typography.bodyMedium,
            color = KahuMutedText
        )

        Spacer(modifier = Modifier.height(18.dp))

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = KahuSand,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("Nombre", style = MaterialTheme.typography.labelSmall, color = KahuMutedText)
                Spacer(modifier = Modifier.height(4.dp))
                KahuTextField(
                    value = formState.name,
                    onValueChange = onNameChange,
                    placeholder = "Tu nombre"
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text("Correo", style = MaterialTheme.typography.labelSmall, color = KahuMutedText)
                Spacer(modifier = Modifier.height(4.dp))
                KahuTextField(
                    value = formState.email,
                    onValueChange = onEmailChange,
                    placeholder = "tu@correo.com",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text("Asunto", style = MaterialTheme.typography.labelSmall, color = KahuMutedText)
                Spacer(modifier = Modifier.height(4.dp))
                KahuTextField(
                    value = formState.subject,
                    onValueChange = onSubjectChange,
                    placeholder = "Asunto"
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text("Mensaje", style = MaterialTheme.typography.labelSmall, color = KahuMutedText)
                Spacer(modifier = Modifier.height(4.dp))
                KahuTextField(
                    value = formState.message,
                    onValueChange = onMessageChange,
                    placeholder = "Escribe tu mensaje...",
                    singleLine = false,
                    minLines = 4
                )

                formState.error?.let { err ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = err, color = KahuRed, style = MaterialTheme.typography.bodyMedium)
                }

                if (formState.sentSuccess) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "¡Mensaje enviado! La clínica te responderá pronto.",
                        color = KahuGreen,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                KahuPrimaryButton(
                    text = "Enviar mensaje",
                    onClick = onSendClick,
                    isLoading = formState.isSending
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
                .clickable { openDialer(context, clinicPhone) }
                .padding(vertical = 8.dp)
        )
    }
}
