package com.upchiapas.kahu.features.pets.presentation.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.ImageDecoder
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.kahu.features.pets.presentation.components.PetAvatarCircle
import com.upchiapas.kahu.features.pets.presentation.viewmodels.NewPetViewModel
import com.upchiapas.kahu.ui.components.FormField
import com.upchiapas.kahu.ui.components.LoadingButton
import com.upchiapas.kahu.ui.components.SecondaryButton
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
    onSaved: () -> Unit,
    onDismiss: () -> Unit,
    viewModel: NewPetViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var cameraMessage by remember { mutableStateOf<String?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            cameraMessage = null
            viewModel.onPhotoCaptured(bitmap)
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
                viewModel.onPhotoCaptured(bmp)
            }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            cameraMessage = null
            cameraLauncher.launch(null)
        } else {
            cameraMessage = "Permiso de cámara negado. Puedes elegir una foto desde tu galería o guardar sin foto."
        }
    }

    fun launchCameraWithPermission() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) cameraLauncher.launch(null) else cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = KahuSand,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Nueva mascota", style = MaterialTheme.typography.titleLarge, color = KahuTerracotta)
                IconButton(onClick = onDismiss) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Cerrar", tint = KahuDarkCoffee)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (state.photoPath != null) {
                    PetAvatarCircle(photoPath = state.photoPath, sizeDp = 96)
                } else {
                    Surface(
                        onClick = { launchCameraWithPermission() },
                        shape = CircleShape,
                        color = KahuWhite.copy(alpha = 0.65f),
                        border = BorderStroke(1.5.dp, KahuBorder),
                        modifier = Modifier.size(96.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Tomar foto",
                                tint = KahuMutedText,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SecondaryButton(
                        text = "Cámara",
                        icon = Icons.Default.CameraAlt,
                        onClick = { launchCameraWithPermission() },
                        modifier = Modifier.width(136.dp)
                    )
                    SecondaryButton(
                        text = "Galería",
                        icon = Icons.Default.PhotoLibrary,
                        onClick = { galleryLauncher.launch("image/*") },
                        borderColor = KahuBorder,
                        textColor = KahuDarkCoffee,
                        modifier = Modifier.width(136.dp)
                    )
                }

                cameraMessage?.let { msg ->
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = msg, style = MaterialTheme.typography.bodyMedium, color = KahuMutedText)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            FormField(
                label = "Nombre",
                value = state.name,
                onValueChange = viewModel::onNameChange,
                error = state.errors["name"]
            )
            Spacer(modifier = Modifier.height(6.dp))
            FormField(
                label = "Especie",
                placeholder = "Ej. Perro, Gato",
                value = state.species,
                onValueChange = viewModel::onSpeciesChange,
                error = state.errors["species"]
            )
            Spacer(modifier = Modifier.height(6.dp))
            FormField(
                label = "Raza",
                value = state.breed,
                onValueChange = viewModel::onBreedChange,
                error = state.errors["breed"]
            )
            Spacer(modifier = Modifier.height(6.dp))
            FormField(
                label = "Edad aproximada",
                placeholder = "Ej. 2 años",
                value = state.birthDateApprox,
                onValueChange = viewModel::onBirthChange
            )

            state.generalError?.let { err ->
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = err, color = KahuRed, style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(modifier = Modifier.height(16.dp))
            LoadingButton(
                text = "Guardar",
                isLoading = state.isSaving,
                onClick = { viewModel.save(onSuccess = onSaved) }
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
