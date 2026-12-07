package com.upchiapas.kahu.core.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.upchiapas.kahu.core.notifications.KahuNotifications
import com.upchiapas.kahu.features.appointments.presentation.screens.AdminAgendaScreen
import com.upchiapas.kahu.features.appointments.presentation.screens.NewAppointmentSheet
import com.upchiapas.kahu.features.appointments.presentation.screens.TutorAppointmentsScreen
import com.upchiapas.kahu.features.auth.domain.model.UserRole
import com.upchiapas.kahu.features.auth.presentation.screens.LoginScreen
import com.upchiapas.kahu.features.auth.presentation.screens.ProfileScreen
import com.upchiapas.kahu.features.auth.presentation.screens.RegisterScreen
import com.upchiapas.kahu.features.contact.presentation.screens.ClinicScreen
import com.upchiapas.kahu.features.contact.presentation.screens.ContactScreen
import com.upchiapas.kahu.features.home.presentation.screens.AdminPatientDetailScreen
import com.upchiapas.kahu.features.home.presentation.screens.AdminPatientsScreen
import com.upchiapas.kahu.features.pets.presentation.screens.NewPetSheet
import com.upchiapas.kahu.features.pets.presentation.screens.PetDetailScreen
import com.upchiapas.kahu.features.pets.presentation.screens.TutorHomeScreen
import com.upchiapas.kahu.ui.components.BottomNavItem
import com.upchiapas.kahu.ui.components.KahuBottomNavBar
import com.upchiapas.kahu.ui.theme.KahuCream
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

/** Rutas tipadas de navegación (mismo patrón que AppNavHost en plantas). */
object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val PROFILE = "profile"

    const val TUTOR_HOME = "tutor/home"
    const val TUTOR_APPOINTMENTS = "tutor/appointments"
    const val TUTOR_CLINIC = "tutor/clinic"
    const val TUTOR_CONTACT = "tutor/contact"
    const val PET_DETAIL = "tutor/pet/{petId}"

    const val ADMIN_AGENDA = "admin/agenda"
    const val ADMIN_PATIENTS = "admin/patients"
    const val ADMIN_PATIENT_DETAIL = "admin/patient/{petId}"

    fun petDetail(petId: String) = "tutor/pet/$petId"
    fun adminPatientDetail(petId: String) = "admin/patient/$petId"
}

@Composable
fun KahuNavHost(
    navController: NavHostController = rememberNavController(),
    startDestination: String = Routes.LOGIN,
    unauthorizedEvents: Flow<Unit> = emptyFlow(),
    pendingScreen: String? = null,
    onPendingScreenHandled: () -> Unit = {}
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    var showNewPetSheet by remember { mutableStateOf(false) }
    var showNewAppointmentSheet by remember { mutableStateOf(false) }

    val tutorNavItems = remember {
        listOf(
            BottomNavItem(Routes.TUTOR_HOME, "Inicio", Icons.Default.Pets),
            BottomNavItem(Routes.TUTOR_APPOINTMENTS, "Mis Citas", Icons.Default.CalendarMonth),
            BottomNavItem(Routes.TUTOR_CLINIC, "Clínica", Icons.Default.LocationOn)
        )
    }

    val adminNavItems = remember {
        listOf(
            BottomNavItem(Routes.ADMIN_AGENDA, "Citas", Icons.Default.CalendarMonth),
            BottomNavItem(Routes.ADMIN_PATIENTS, "Pacientes", Icons.Default.MedicalServices)
        )
    }

    val tutorBarRoutes = setOf(Routes.TUTOR_HOME, Routes.TUTOR_APPOINTMENTS, Routes.TUTOR_CLINIC)
    val adminBarRoutes = setOf(Routes.ADMIN_AGENDA, Routes.ADMIN_PATIENTS)

    fun navigateClearingStack(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }

    fun navigateTab(route: String) {
        navController.navigate(route) {
            launchSingleTop = true
            restoreState = true
        }
    }

    // Un HTTP 401 en cualquier endpoint protegido limpia sesión y regresa al Login.
    LaunchedEffect(unauthorizedEvents) {
        unauthorizedEvents.collect {
            navigateClearingStack(Routes.LOGIN)
        }
    }

    // Deep link de notificaciones: espera a que haya una pantalla principal (sesión iniciada)
    // y entonces abre la pantalla pedida según el rol.
    LaunchedEffect(pendingScreen, currentRoute) {
        if (pendingScreen == null) return@LaunchedEffect
        val isAdminHome = currentRoute in adminBarRoutes
        val isTutorHome = currentRoute in tutorBarRoutes
        if (!isAdminHome && !isTutorHome) return@LaunchedEffect
        val target = when (pendingScreen) {
            KahuNotifications.SCREEN_APPOINTMENTS ->
                if (isAdminHome) Routes.ADMIN_AGENDA else Routes.TUTOR_APPOINTMENTS
            else -> null
        }
        if (target != null) navigateTab(target)
        onPendingScreenHandled()
    }

    Scaffold(
        containerColor = KahuCream,
        bottomBar = {
            when (currentRoute) {
                in tutorBarRoutes -> KahuBottomNavBar(
                    items = tutorNavItems,
                    selectedRoute = currentRoute.orEmpty(),
                    onSelect = ::navigateTab
                )
                in adminBarRoutes -> KahuBottomNavBar(
                    items = adminNavItems,
                    selectedRoute = currentRoute.orEmpty(),
                    onSelect = ::navigateTab
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.LOGIN) {
                LoginScreen(
                    onLoggedIn = { role ->
                        val home = if (role == UserRole.ADMIN) Routes.ADMIN_AGENDA else Routes.TUTOR_HOME
                        navigateClearingStack(home)
                    },
                    onGoToRegister = { navController.navigate(Routes.REGISTER) }
                )
            }

            composable(Routes.REGISTER) {
                RegisterScreen(
                    onRegistered = { navigateClearingStack(Routes.TUTOR_HOME) },
                    onBackToLogin = { navController.popBackStack() }
                )
            }

            composable(Routes.PROFILE) {
                ProfileScreen(
                    onBackClick = { navController.popBackStack() },
                    onLoggedOut = { navigateClearingStack(Routes.LOGIN) }
                )
            }

            // ===================== FLUJO TUTOR (CLIENT) =====================
            composable(Routes.TUTOR_HOME) {
                TutorHomeScreen(
                    onOpenPetDetail = { petId -> navController.navigate(Routes.petDetail(petId)) },
                    onOpenNewPet = { showNewPetSheet = true },
                    onOpenNewAppointment = { showNewAppointmentSheet = true },
                    onOpenProfile = { navController.navigate(Routes.PROFILE) }
                )
            }

            composable(
                route = Routes.PET_DETAIL,
                arguments = listOf(navArgument("petId") { type = NavType.StringType })
            ) {
                PetDetailScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(Routes.TUTOR_APPOINTMENTS) {
                TutorAppointmentsScreen(
                    onOpenNewAppointment = { showNewAppointmentSheet = true },
                    onOpenProfile = { navController.navigate(Routes.PROFILE) }
                )
            }

            composable(Routes.TUTOR_CLINIC) {
                ClinicScreen(
                    onOpenContactForm = { navController.navigate(Routes.TUTOR_CONTACT) },
                    onOpenProfile = { navController.navigate(Routes.PROFILE) }
                )
            }

            composable(Routes.TUTOR_CONTACT) {
                ContactScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }

            // ===================== FLUJO ADMINISTRADOR (ADMIN) =====================
            composable(Routes.ADMIN_AGENDA) {
                AdminAgendaScreen(
                    onOpenProfile = { navController.navigate(Routes.PROFILE) }
                )
            }

            composable(Routes.ADMIN_PATIENTS) {
                AdminPatientsScreen(
                    onSelectPatient = { petId -> navController.navigate(Routes.adminPatientDetail(petId)) },
                    onOpenProfile = { navController.navigate(Routes.PROFILE) }
                )
            }

            composable(
                route = Routes.ADMIN_PATIENT_DETAIL,
                arguments = listOf(navArgument("petId") { type = NavType.StringType })
            ) {
                AdminPatientDetailScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }

    if (showNewPetSheet) {
        NewPetSheet(
            onSaved = { showNewPetSheet = false },
            onDismiss = { showNewPetSheet = false }
        )
    }

    if (showNewAppointmentSheet) {
        NewAppointmentSheet(
            onSaved = {
                showNewAppointmentSheet = false
                navigateTab(Routes.TUTOR_APPOINTMENTS)
            },
            onDismiss = { showNewAppointmentSheet = false }
        )
    }
}
