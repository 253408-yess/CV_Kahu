package com.upchiapas.kahu.core.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.upchiapas.kahu.core.ui.BottomNavItem
import com.upchiapas.kahu.core.ui.KahuBottomNavBar
import com.upchiapas.kahu.features.appointments.presentation.screens.AdminAgendaScreen
import com.upchiapas.kahu.features.appointments.presentation.screens.NewAppointmentSheet
import com.upchiapas.kahu.features.appointments.presentation.screens.TutorAppointmentsScreen
import com.upchiapas.kahu.features.appointments.presentation.viewmodels.AppointmentsViewModel
import com.upchiapas.kahu.features.auth.domain.model.UserRole
import com.upchiapas.kahu.features.auth.presentation.screens.LoginScreen
import com.upchiapas.kahu.features.auth.presentation.screens.ProfileScreen
import com.upchiapas.kahu.features.auth.presentation.screens.RegisterScreen
import com.upchiapas.kahu.features.auth.presentation.viewmodels.LoginViewModel
import com.upchiapas.kahu.features.contact.presentation.screens.ClinicScreen
import com.upchiapas.kahu.features.contact.presentation.screens.ContactScreen
import com.upchiapas.kahu.features.contact.presentation.viewmodels.ClinicViewModel
import com.upchiapas.kahu.features.home.presentation.screens.AdminPatientDetailScreen
import com.upchiapas.kahu.features.home.presentation.screens.AdminPatientsScreen
import com.upchiapas.kahu.features.medicalrecords.presentation.screens.NewConsultationSheet
import com.upchiapas.kahu.features.pets.presentation.screens.NewPetSheet
import com.upchiapas.kahu.features.pets.presentation.screens.PetDetailScreen
import com.upchiapas.kahu.features.pets.presentation.screens.TutorHomeScreen
import com.upchiapas.kahu.features.pets.presentation.viewmodels.PetsViewModel
import com.upchiapas.kahu.ui.theme.KahuCream

private enum class AuthScreenMode { LOGIN, REGISTER }
private enum class TutorDestination { HOME, APPOINTMENTS, CLINIC, PET_DETAIL, CONTACT, PROFILE }
private enum class AdminDestination { AGENDA, PATIENTS, PATIENT_DETAIL, PROFILE }

/**
 * Orquestador central de navegación por rol (CLIENT / ADMIN).
 */
@Composable
fun KahuNavHost(
    loginViewModel: LoginViewModel = hiltViewModel(),
    petsViewModel: PetsViewModel = hiltViewModel(),
    appointmentsViewModel: AppointmentsViewModel = hiltViewModel(),
    clinicViewModel: ClinicViewModel = hiltViewModel()
) {
    val loginState by loginViewModel.uiState.collectAsStateWithLifecycle()
    val registerState by loginViewModel.registerState.collectAsStateWithLifecycle()
    val profileState by loginViewModel.profileState.collectAsStateWithLifecycle()

    val pets by petsViewModel.pets.collectAsStateWithLifecycle()
    val selectedPetIndex by petsViewModel.selectedPetIndex.collectAsStateWithLifecycle()
    val allRecords by petsViewModel.allMedicalRecords.collectAsStateWithLifecycle()
    val isOfflineMode by petsViewModel.isOfflineMode.collectAsStateWithLifecycle()
    val newPetForm by petsViewModel.newPetForm.collectAsStateWithLifecycle()
    val consultationForm by petsViewModel.consultationForm.collectAsStateWithLifecycle()

    val appointments by appointmentsViewModel.appointments.collectAsStateWithLifecycle()
    val dateIndex by appointmentsViewModel.selectedDateIndex.collectAsStateWithLifecycle()
    val appointmentForm by appointmentsViewModel.formState.collectAsStateWithLifecycle()
    val appointmentToCancel by appointmentsViewModel.appointmentToCancel.collectAsStateWithLifecycle()

    val clinicState by clinicViewModel.clinicState.collectAsStateWithLifecycle()
    val contactState by clinicViewModel.contactState.collectAsStateWithLifecycle()

    var authMode by remember { mutableStateOf(AuthScreenMode.LOGIN) }
    var tutorDest by remember { mutableStateOf(TutorDestination.HOME) }
    var adminDest by remember { mutableStateOf(AdminDestination.AGENDA) }
    var selectedPetId by remember { mutableStateOf<String?>(null) }

    var showNewPetSheet by remember { mutableStateOf(false) }
    var showNewAppointmentSheet by remember { mutableStateOf(false) }
    var showNewConsultationSheet by remember { mutableStateOf(false) }

    val user = loginState.user

    if (user == null) {
        Scaffold(containerColor = KahuCream) { innerPadding ->
            when (authMode) {
                AuthScreenMode.LOGIN -> LoginScreen(
                    uiState = loginState,
                    onEmailChange = loginViewModel::onEmailChange,
                    onPasswordChange = loginViewModel::onPasswordChange,
                    onLoginClick = loginViewModel::onLoginClick,
                    onBiometricClick = loginViewModel::onBiometricClick,
                    onConfirmBiometricFallback = loginViewModel::onConfirmBiometricFallback,
                    onDismissBiometricSheet = loginViewModel::onDismissBiometricSheet,
                    onFillDemoCredentials = loginViewModel::fillDemoCredentials,
                    onNavigateToRegister = { authMode = AuthScreenMode.REGISTER },
                    modifier = Modifier.padding(innerPadding)
                )

                AuthScreenMode.REGISTER -> RegisterScreen(
                    uiState = registerState,
                    onNameChange = loginViewModel::onRegisterNameChange,
                    onEmailChange = loginViewModel::onRegisterEmailChange,
                    onPhoneChange = loginViewModel::onRegisterPhoneChange,
                    onPasswordChange = loginViewModel::onRegisterPasswordChange,
                    onConfirmPasswordChange = loginViewModel::onRegisterConfirmChange,
                    onRegisterClick = {
                        loginViewModel.onRegisterSubmit(onRegistered = {
                            authMode = AuthScreenMode.LOGIN
                            tutorDest = TutorDestination.HOME
                        })
                    },
                    onBackToLogin = { authMode = AuthScreenMode.LOGIN },
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
        return
    }

    val currentDateLabel = appointmentsViewModel.dates[dateIndex]

    if (user.role == UserRole.CLIENT) {
        val tutorTabs = remember {
            listOf(
                BottomNavItem("HOME", "Inicio", "🐾"),
                BottomNavItem("APPOINTMENTS", "Mis Citas", "📅"),
                BottomNavItem("CLINIC", "Clínica", "📍")
            )
        }
        val activeTabId = when (tutorDest) {
            TutorDestination.HOME, TutorDestination.PET_DETAIL -> "HOME"
            TutorDestination.APPOINTMENTS -> "APPOINTMENTS"
            TutorDestination.CLINIC, TutorDestination.CONTACT -> "CLINIC"
            TutorDestination.PROFILE -> "HOME"
        }

        Scaffold(
            containerColor = KahuCream,
            bottomBar = {
                if (tutorDest != TutorDestination.CONTACT) {
                    KahuBottomNavBar(
                        items = tutorTabs,
                        selectedId = activeTabId,
                        onSelect = { id ->
                            tutorDest = when (id) {
                                "APPOINTMENTS" -> TutorDestination.APPOINTMENTS
                                "CLINIC" -> TutorDestination.CLINIC
                                else -> TutorDestination.HOME
                            }
                        }
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (tutorDest) {
                    TutorDestination.HOME -> TutorHomeScreen(
                        userName = user.name,
                        pets = pets,
                        selectedPetIndex = selectedPetIndex,
                        allRecords = allRecords,
                        isOfflineMode = isOfflineMode,
                        onSelectPetIndex = petsViewModel::selectPetIndex,
                        onOpenPetDetail = { pet ->
                            selectedPetId = pet.id
                            tutorDest = TutorDestination.PET_DETAIL
                        },
                        onOpenNewPet = { showNewPetSheet = true },
                        onOpenNewAppointment = {
                            val first = pets.getOrNull(selectedPetIndex) ?: pets.firstOrNull()
                            appointmentsViewModel.prepareNewAppointment(
                                defaultPetId = first?.id.orEmpty(),
                                defaultPetName = first?.name.orEmpty()
                            )
                            showNewAppointmentSheet = true
                        },
                        onOpenProfile = { tutorDest = TutorDestination.PROFILE },
                        onToggleOfflinePreview = petsViewModel::toggleOfflinePreview,
                        onRetryConnection = petsViewModel::retryConnection
                    )

                    TutorDestination.PET_DETAIL -> {
                        val pet = pets.firstOrNull { it.id == selectedPetId } ?: pets.firstOrNull()
                        if (pet != null) {
                            PetDetailScreen(
                                pet = pet,
                                records = allRecords.filter { it.petId == pet.id },
                                onBackClick = { tutorDest = TutorDestination.HOME }
                            )
                        } else {
                            tutorDest = TutorDestination.HOME
                        }
                    }

                    TutorDestination.APPOINTMENTS -> TutorAppointmentsScreen(
                        currentDateLabel = currentDateLabel,
                        appointments = appointments,
                        appointmentToCancel = appointmentToCancel,
                        onPreviousDate = appointmentsViewModel::previousDate,
                        onNextDate = appointmentsViewModel::nextDate,
                        onRequestCancel = appointmentsViewModel::requestCancelAppointment,
                        onConfirmCancel = appointmentsViewModel::confirmCancelAppointment,
                        onDismissCancel = appointmentsViewModel::dismissCancelDialog,
                        onOpenNewAppointment = {
                            val first = pets.firstOrNull()
                            appointmentsViewModel.prepareNewAppointment(
                                defaultPetId = first?.id.orEmpty(),
                                defaultPetName = first?.name.orEmpty()
                            )
                            showNewAppointmentSheet = true
                        },
                        onOpenProfile = { tutorDest = TutorDestination.PROFILE }
                    )

                    TutorDestination.CLINIC -> ClinicScreen(
                        uiState = clinicState,
                        onRequestLocationRationale = clinicViewModel::openPermissionRationale,
                        onLocationPermissionResult = clinicViewModel::onPermissionResult,
                        onDismissRationale = clinicViewModel::onDismissPermissionRationale,
                        onOpenContactForm = {
                            clinicViewModel.prefillContact(user.name, user.email)
                            tutorDest = TutorDestination.CONTACT
                        },
                        onOpenProfile = { tutorDest = TutorDestination.PROFILE }
                    )

                    TutorDestination.CONTACT -> ContactScreen(
                        formState = contactState,
                        clinicPhone = clinicState.clinicInfo.phone,
                        onNameChange = clinicViewModel::onContactNameChange,
                        onEmailChange = clinicViewModel::onContactEmailChange,
                        onSubjectChange = clinicViewModel::onContactSubjectChange,
                        onMessageChange = clinicViewModel::onContactMessageChange,
                        onSendClick = clinicViewModel::submitContactMessage,
                        onBackClick = { tutorDest = TutorDestination.CLINIC }
                    )

                    TutorDestination.PROFILE -> ProfileScreen(
                        uiState = profileState,
                        onBackClick = { tutorDest = TutorDestination.HOME },
                        onToggleBiometric = loginViewModel::onToggleBiometric,
                        onToggleNotifications = loginViewModel::onToggleNotifications,
                        onLogoutClick = {
                            loginViewModel.onLogoutClick()
                            tutorDest = TutorDestination.HOME
                        }
                    )
                }
            }
        }

        if (showNewPetSheet) {
            NewPetSheet(
                formState = newPetForm,
                onNameChange = petsViewModel::onPetNameChange,
                onSpeciesChange = petsViewModel::onPetSpeciesChange,
                onBreedChange = petsViewModel::onPetBreedChange,
                onBirthChange = petsViewModel::onPetBirthChange,
                onPhotoCaptured = petsViewModel::onPhotoCaptured,
                onSaveClick = {
                    petsViewModel.submitNewPet(
                        ownerName = user.name,
                        ownerPhone = user.phone,
                        onSuccess = { showNewPetSheet = false }
                    )
                },
                onDismiss = { showNewPetSheet = false }
            )
        }

        if (showNewAppointmentSheet) {
            NewAppointmentSheet(
                pets = pets,
                dates = appointmentsViewModel.dates,
                formState = appointmentForm,
                onSelectPet = appointmentsViewModel::onSelectPet,
                onSelectDate = appointmentsViewModel::onSelectDate,
                onSelectSlot = appointmentsViewModel::onSelectSlot,
                onReasonChange = appointmentsViewModel::onReasonChange,
                onSaveClick = {
                    appointmentsViewModel.submitAppointment(
                        ownerName = user.name,
                        onSuccess = {
                            showNewAppointmentSheet = false
                            tutorDest = TutorDestination.APPOINTMENTS
                        }
                    )
                },
                onDismiss = { showNewAppointmentSheet = false }
            )
        }
    } else {
        // Navegación del ADMINISTRADOR (Médico veterinario)
        val adminTabs = remember {
            listOf(
                BottomNavItem("AGENDA", "Citas", "📅"),
                BottomNavItem("PATIENTS", "Pacientes", "🩺")
            )
        }
        val activeAdminTab = when (adminDest) {
            AdminDestination.AGENDA -> "AGENDA"
            AdminDestination.PATIENTS, AdminDestination.PATIENT_DETAIL -> "PATIENTS"
            AdminDestination.PROFILE -> "AGENDA"
        }

        Scaffold(
            containerColor = KahuCream,
            bottomBar = {
                KahuBottomNavBar(
                    items = adminTabs,
                    selectedId = activeAdminTab,
                    onSelect = { id ->
                        adminDest = when (id) {
                            "PATIENTS" -> AdminDestination.PATIENTS
                            else -> AdminDestination.AGENDA
                        }
                    }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (adminDest) {
                    AdminDestination.AGENDA -> AdminAgendaScreen(
                        currentDateLabel = currentDateLabel,
                        appointments = appointments,
                        onPreviousDate = appointmentsViewModel::previousDate,
                        onNextDate = appointmentsViewModel::nextDate,
                        onConfirmAppointment = appointmentsViewModel::confirmAppointmentAsAdmin,
                        onCancelAppointment = appointmentsViewModel::cancelAppointmentAsAdmin,
                        onOpenProfile = { adminDest = AdminDestination.PROFILE }
                    )

                    AdminDestination.PATIENTS -> AdminPatientsScreen(
                        pets = pets,
                        onSelectPatient = { pet ->
                            selectedPetId = pet.id
                            adminDest = AdminDestination.PATIENT_DETAIL
                        },
                        onOpenProfile = { adminDest = AdminDestination.PROFILE }
                    )

                    AdminDestination.PATIENT_DETAIL -> {
                        val pet = pets.firstOrNull { it.id == selectedPetId } ?: pets.firstOrNull()
                        if (pet != null) {
                            AdminPatientDetailScreen(
                                pet = pet,
                                records = allRecords.filter { it.petId == pet.id },
                                onBackClick = { adminDest = AdminDestination.PATIENTS },
                                onOpenNewConsultation = { showNewConsultationSheet = true }
                            )
                        } else {
                            adminDest = AdminDestination.PATIENTS
                        }
                    }

                    AdminDestination.PROFILE -> ProfileScreen(
                        uiState = profileState,
                        onBackClick = { adminDest = AdminDestination.AGENDA },
                        onToggleBiometric = loginViewModel::onToggleBiometric,
                        onToggleNotifications = loginViewModel::onToggleNotifications,
                        onLogoutClick = {
                            loginViewModel.onLogoutClick()
                            adminDest = AdminDestination.AGENDA
                        }
                    )
                }
            }
        }

        if (showNewConsultationSheet) {
            val pet = pets.firstOrNull { it.id == selectedPetId }
            if (pet != null) {
                NewConsultationSheet(
                    pet = pet,
                    formState = consultationForm,
                    onReasonChange = petsViewModel::onConsultReasonChange,
                    onDiagnosisChange = petsViewModel::onConsultDiagnosisChange,
                    onTreatmentChange = petsViewModel::onConsultTreatmentChange,
                    onWeightChange = petsViewModel::onConsultWeightChange,
                    onNextCheckupChange = petsViewModel::onConsultNextCheckupChange,
                    onSaveClick = {
                        petsViewModel.submitNewConsultation(
                            petId = pet.id,
                            onSaved = {
                                appointmentsViewModel.markLatestAppointmentAttended(pet.id)
                                showNewConsultationSheet = false
                            }
                        )
                    },
                    onDismiss = { showNewConsultationSheet = false }
                )
            }
        }
    }
}
