package com.upchiapas.kahu

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.upchiapas.kahu.core.datastore.SessionPreferences
import com.upchiapas.kahu.core.navigation.KahuNavHost
import com.upchiapas.kahu.core.navigation.Routes
import com.upchiapas.kahu.core.network.SessionEventBus
import com.upchiapas.kahu.core.notifications.KahuNotifications
import com.upchiapas.kahu.features.auth.domain.model.UserRole
import com.upchiapas.kahu.features.notifications.domain.usecase.RegisterDeviceUseCase
import com.upchiapas.kahu.ui.theme.KahuTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var sessionPreferences: SessionPreferences

    @Inject
    lateinit var sessionEventBus: SessionEventBus

    @Inject
    lateinit var registerDeviceUseCase: RegisterDeviceUseCase

    /** Pantalla que pidió una notificación al tocarla. KahuNavHost la abre cuando hay sesión y la limpia. */
    private var pendingScreen by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pendingScreen = intent?.getStringExtra(KahuNotifications.EXTRA_SCREEN)
        val savedUser = sessionPreferences.getSavedUser()
        val hasToken = !sessionPreferences.getAccessToken().isNullOrBlank()
        val startDestination = if (savedUser != null && hasToken) {
            if (savedUser.role == UserRole.ADMIN) Routes.ADMIN_AGENDA else Routes.TUTOR_HOME
        } else {
            Routes.LOGIN
        }
        if (hasToken) {
            lifecycleScope.launch { runCatching { registerDeviceUseCase() } }
        }
        setContent {
            KahuTheme {
                KahuNavHost(
                    startDestination = startDestination,
                    unauthorizedEvents = sessionEventBus.unauthorizedEvents,
                    pendingScreen = pendingScreen,
                    onPendingScreenHandled = { pendingScreen = null }
                )
            }
        }
    }

    // La app ya estaba abierta y el usuario tocó una notificación.
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingScreen = intent.getStringExtra(KahuNotifications.EXTRA_SCREEN)
    }
}
