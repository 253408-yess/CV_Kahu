package com.upchiapas.kahu.features.pets.presentation.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.ImageDecoder
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.kahu.features.medicalrecords.domain.model.RecordType
import com.upchiapas.kahu.features.medicalrecords.presentation.components.MedicalRecordCard
import com.upchiapas.kahu.features.pets.presentation.components.PetAvatarCircle
import com.upchiapas.kahu.features.pets.presentation.components.PetStatPill
import com.upchiapas.kahu.features.pets.presentation.viewmodels.EditPetFormState
import com.upchiapas.kahu.features.pets.presentation.viewmodels.PetDetailViewModel
import com.upchiapas.kahu.ui.components.BackHeaderRow
import com.upchiapas.kahu.ui.components.FormField
import com.upchiapas.kahu.ui.components.KahuCard
import com.upchiapas.kahu.ui.components.LoadingBox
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
fun PetDetailScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PetDetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.deleted) {
        if (state.deleted) onBackClick()
    }

    val pet = state.pet
    if (pet == null) {
        LoadingBox(modifier = modifier.background(KahuCream))
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Historial", "Vacunas", "Datos")
    val filteredRecords = when (selectedTab) {
        1 -> state.records.filter { it.type == RecordType.VACCINE || it.type == RecordType.DEWORMING }
        else -> state.records
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KahuCream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BackHeaderRow(onBackClick = onBackClick)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Surface(
                    onClick = viewModel::openEditSheet,
                    shape = CircleShape,
                    color = KahuSand
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Editar mascota",
                        tint = KahuTerracotta,
                        modifier = Modifier
                            .padding(10.dp)
                            .size(20.dp)
                    )
                }
                Surface(
                    onClick = viewModel::requestDelete,
                    shape = CircleShape,
                    color = KahuRed.copy(alpha = 0.12f)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Eliminar mascota",
                        tint = KahuRed,
                        modifier = Modifier
                            .padding(10.dp)
                            .size(20.dp)
                    )
                }
            }
        }

        Text(text = pet.name, style = MaterialTheme.typography.headlineMedium, color = KahuDarkCoffee)
        Text(text = pet.breed, style = MaterialTheme.typography.bodyMedium, color = KahuMutedText)

        state.actionError?.let { err ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = err, color = KahuRed, style = MaterialTheme.typography.bodyMedium)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = KahuTerracotta,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PetAvatarCircle(photoPath = pet.photoPath, sizeDp = 68)
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(text = pet.name, style = MaterialTheme.typography.titleLarge, color = KahuWhite)
                    Text(text = "${pet.species} · ${pet.breed}", style = MaterialTheme.typography.bodyMedium, color = KahuCream)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PetStatPill(pet.ageLabel)
                        PetStatPill(pet.weightKg)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
            shape = RoundedCornerShape(999.dp),
            color = KahuSand,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                tabs.forEachIndexed { idx, title ->
                    val active = idx == selectedTab
                    Surface(
                        onClick = { selectedTab = idx },
                        shape = RoundedCornerShape(999.dp),
                        color = if (active) KahuWhite else KahuSand,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) KahuTerracotta else KahuMutedText
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (selectedTab == 2) {
            KahuCard {
                DataRow("Especie", pet.species)
                DataRow("Raza", pet.breed)
                DataRow("Edad aproximada", pet.ageLabel)
                DataRow("Peso actual", pet.weightKg)
                DataRow("Cuidados", pet.careNotes)
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SecondaryButton(
                    text = "Editar datos",
                    icon = Icons.Default.Edit,
                    onClick = viewModel::openEditSheet,
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = "Eliminar",
                    icon = Icons.Default.DeleteOutline,
                    onClick = viewModel::requestDelete,
                    borderColor = KahuRed,
                    textColor = KahuRed,
                    modifier = Modifier.weight(1f)
                )
            }
        } else if (filteredRecords.isEmpty()) {
            KahuCard {
                Text(
                    text = "Aún no hay registros en esta sección.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = KahuMutedText
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                filteredRecords.forEach { rec -> MedicalRecordCard(record = rec) }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    if (state.editForm.isOpen) {
        EditPetSheet(
            form = state.editForm,
            onNameChange = viewModel::onEditNameChange,
            onSpeciesChange = viewModel::onEditSpeciesChange,
            onBreedChange = viewModel::onEditBreedChange,
            onBirthChange = viewModel::onEditBirthChange,
            onWeightChange = viewModel::onEditWeightChange,
            onCareNotesChange = viewModel::onEditCareNotesChange,
            onPhotoCaptured = viewModel::onEditPhotoCaptured,
            onSave = viewModel::saveEdit,
            onDismiss = viewModel::dismissEditSheet
        )
    }

    if (state.showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { if (!state.isDeleting) viewModel.dismissDelete() },
            containerColor = KahuWhite,
            title = {
                Text(
                    text = "¿Eliminar a ${pet.name}?",
                    color = KahuDarkCoffee,
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = "Se eliminará su perfil junto con sus citas y registros del expediente médico. Esta acción no se puede deshacer.",
                    color = KahuMutedText,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = viewModel::confirmDelete,
                    enabled = !state.isDeleting,
                    colors = ButtonDefaults.textButtonColors(contentColor = KahuRed)
                ) {
                    Text(if (state.isDeleting) "Eliminando..." else "Sí, eliminar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = viewModel::dismissDelete,
                    enabled = !state.isDeleting
                ) {
                    Text("Cancelar", color = KahuDarkCoffee)
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditPetSheet(
    form: EditPetFormState,
    onNameChange: (String) -> Unit,
    onSpeciesChange: (String) -> Unit,
    onBreedChange: (String) -> Unit,
    onBirthChange: (String) -> Unit,
    onWeightChange: (String) -> Unit,
    onCareNotesChange: (String) -> Unit,
    onPhotoCaptured: (android.graphics.Bitmap) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var cameraMessage by remember { mutableStateOf<String?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            cameraMessage = null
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
            cameraMessage = null
            cameraLauncher.launch(null)
        } else {
            cameraMessage = "Permiso de cámara negado. Puedes elegir una foto desde tu galería."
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
                Text(text = "Editar mascota", style = MaterialTheme.typography.titleLarge, color = KahuTerracotta)
                IconButton(onClick = onDismiss) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Cerrar", tint = KahuDarkCoffee)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (form.photoPath != null) {
                    PetAvatarCircle(photoPath = form.photoPath, sizeDp = 88)
                } else {
                    Surface(
                        onClick = { launchCameraWithPermission() },
                        shape = CircleShape,
                        color = KahuWhite.copy(alpha = 0.65f),
                        border = BorderStroke(1.5.dp, KahuBorder),
                        modifier = Modifier.size(88.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Cambiar foto",
                                tint = KahuMutedText,
                                modifier = Modifier.size(30.dp)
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

            FormField(label = "Nombre", value = form.name, onValueChange = onNameChange, error = form.errors["name"])
            Spacer(modifier = Modifier.height(6.dp))
            FormField(label = "Especie", value = form.species, onValueChange = onSpeciesChange, error = form.errors["species"])
            Spacer(modifier = Modifier.height(6.dp))
            FormField(label = "Raza", value = form.breed, onValueChange = onBreedChange, error = form.errors["breed"])
            Spacer(modifier = Modifier.height(6.dp))
            FormField(label = "Edad aproximada", value = form.birthDateApprox, onValueChange = onBirthChange)
            Spacer(modifier = Modifier.height(6.dp))
            FormField(label = "Peso actual", placeholder = "Ej. 12 kg", value = form.weightKg, onValueChange = onWeightChange)
            Spacer(modifier = Modifier.height(6.dp))
            FormField(label = "Notas de cuidado", value = form.careNotes, onValueChange = onCareNotesChange, singleLine = false)

            form.generalError?.let { err ->
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = err, color = KahuRed, style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(modifier = Modifier.height(16.dp))
            LoadingButton(
                text = "Guardar cambios",
                isLoading = form.isSaving,
                onClick = onSave
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun DataRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = KahuMutedText)
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = KahuDarkCoffee
        )
    }
}
