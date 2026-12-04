package com.upchiapas.kahu.features.pets.presentation.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.upchiapas.kahu.core.ui.KahuPrimaryButton
import com.upchiapas.kahu.core.ui.KahuSecondaryButton
import com.upchiapas.kahu.core.ui.KahuTextField
import com.upchiapas.kahu.features.pets.presentation.viewmodels.NewPetFormState
import com.upchiapas.kahu.ui.theme.KahuBorder
import com.upchiapas.kahu.ui.theme.KahuDarkCoffee
import com.upchiapas.kahu.ui.theme.KahuMutedText
import com.upchiapas.kahu.ui.theme.KahuRed
import com.upchiapas.kahu.ui.theme.KahuSand
import com.upchiapas.kahu.ui.theme.KahuTerracotta
import com.upchiapas.kahu.ui.theme.KahuWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewPetSheet(
    formState: NewPetFormState,
    onNameChange: (String) -> Unit,
    onSpeciesChange: (String) -> Unit,
    onBreedChange: (String) -> Unit,
    onBirthChange: (String) -> Unit,
    onPhotoCaptured: (Bitmap) -> Unit,
    onSaveClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var cameraPermissionMessage by remember { mutableStateOf<String?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            cameraPermissionMessage = null
            onPhotoCaptured(bitmap)
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val bmp = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val src = ImageDecoder.createSource(context.contentResolver, uri)
                    ImageDecoder.decodeBitmap(src)
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }
                onPhotoCaptured(bmp)
            }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            cameraPermissionMessage = null
            cameraLauncher.launch(null)
        } else {
            cameraPermissionMessage = "Permiso de cámara negado. Puedes elegir una foto desde tu galería o guardar sin foto."
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = KahuSand,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Nueva mascota",
                    style = MaterialTheme.typography.titleLarge,
                    color = KahuTerracotta
                )
                Text(
                    text = "✕",
                    fontSize = 20.sp,
                    color = KahuDarkCoffee,
                    modifier = Modifier
                        .clickable(onClick = onDismiss)
                        .padding(6.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (formState.photoPath != null) {
                    PetAvatarCircle(photoPath = formState.photoPath, sizeDp = 96)
                } else {
                    Surface(
                        onClick = {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.CAMERA
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                cameraLauncher.launch(null)
                            } else {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                        shape = CircleShape,
                        color = KahuWhite.copy(alpha = 0.65f),
                        border = BorderStroke(1.5.dp, KahuBorder),
                        modifier = Modifier.size(96.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "📷 Foto",
                                style = MaterialTheme.typography.bodyMedium,
                                color = KahuMutedText,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KahuSecondaryButton(
                        text = "Cámara",
                        onClick = {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.CAMERA
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                cameraLauncher.launch(null)
                            } else {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                        modifier = Modifier.width(120.dp)
                    )
                    KahuSecondaryButton(
                        text = "Galería",
                        onClick = { galleryLauncher.launch("image/*") },
                        borderColor = KahuBorder,
                        textColor = KahuDarkCoffee,
                        modifier = Modifier.width(120.dp)
                    )
                }

                cameraPermissionMessage?.let { msg ->
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodyMedium,
                        color = KahuMutedText
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            KahuTextField(
                value = formState.name,
                onValueChange = onNameChange,
                placeholder = "Nombre"
            )
            Spacer(modifier = Modifier.height(10.dp))
            KahuTextField(
                value = formState.species,
                onValueChange = onSpeciesChange,
                placeholder = "Especie (ej. Perro, Gato)"
            )
            Spacer(modifier = Modifier.height(10.dp))
            KahuTextField(
                value = formState.breed,
                onValueChange = onBreedChange,
                placeholder = "Raza"
            )
            Spacer(modifier = Modifier.height(10.dp))
            KahuTextField(
                value = formState.birthDateApprox,
                onValueChange = onBirthChange,
                placeholder = "Edad o fecha aproximada (ej. 2 años)"
            )

            formState.error?.let { err ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = err, color = KahuRed, style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(modifier = Modifier.height(18.dp))

            KahuPrimaryButton(
                text = "Guardar",
                onClick = onSaveClick
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
