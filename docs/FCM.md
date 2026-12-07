# Notificaciones con Firebase (FCM)

Lo que ya está en el código, sin Firebase:

- Canal de notificaciones propio (`kahu_citas`), creado al abrir la app.
- Permiso `POST_NOTIFICATIONS` pedido en contexto, al activar "Avisos de citas" en el Perfil (Android 13 o superior).
- Deep link: al tocar una notificación se abre la pantalla de citas según el rol.
- Registro y baja del dispositivo en la API (`POST /api/v1/devices` y `DELETE /api/v1/devices?token=...`).

Lo que falta necesita un proyecto de Firebase, que todavía no existe.

## 1. Crear el proyecto

1. En https://console.firebase.google.com crea un proyecto (por ejemplo "Kahu").
2. Agrega una app Android con el nombre de paquete `com.upchiapas.kahu`.
3. Descarga `google-services.json` y ponlo en `android/app/`. No lo subas si el repositorio es público.

## 2. Dependencias

En `android/gradle/libs.versions.toml` agrega el plugin `com.google.gms.google-services` y la librería `com.google.firebase:firebase-messaging` (con `firebase-bom`). Usa las versiones que indique la consola de Firebase. Aplica el plugin en `android/app/build.gradle.kts`.

## 3. Proveedor del token

Crea `features/notifications/data/repository/FirebaseFcmTokenProvider.kt`:

```kotlin
package com.upchiapas.kahu.features.notifications.data.repository

import com.google.firebase.messaging.FirebaseMessaging
import com.upchiapas.kahu.features.notifications.domain.repository.FcmTokenProvider
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

@Singleton
class FirebaseFcmTokenProvider @Inject constructor() : FcmTokenProvider {
    override suspend fun currentToken(): String? = suspendCancellableCoroutine { cont ->
        FirebaseMessaging.getInstance().token
            .addOnSuccessListener { cont.resume(it) }
            .addOnFailureListener { cont.resume(null) }
    }
}
```

Y en `NotificationsModule` cambia `NoopFcmTokenProvider` por `FirebaseFcmTokenProvider`.

## 4. Servicio que recibe los avisos

Crea `core/notifications/KahuMessagingService.kt`:

```kotlin
package com.upchiapas.kahu.core.notifications

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class KahuMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(message: RemoteMessage) {
        val title = message.data["title"] ?: "Kahú"
        val body = message.data["body"] ?: return
        val screen = message.data["screen"]
        KahuNotifications.show(this, message.messageId.hashCode(), title, body, screen)
    }
}
```

Y regístralo dentro de `<application>` en `AndroidManifest.xml`:

```xml
<service
    android:name=".core.notifications.KahuMessagingService"
    android:exported="false">
    <intent-filter>
        <action android:name="com.google.firebase.MESSAGING_EVENT" />
    </intent-filter>
</service>
```

El servidor debe enviar mensajes solo de datos (`data`), no de tipo `notification`. Así `onMessageReceived` se ejecuta siempre y se respeta el deep link. Campos esperados: `title`, `body` y `screen` (`appointments`).

## 5. Registrar y dar de baja el teléfono

- Al terminar el login (por ejemplo en `LoginViewModel`, después de guardar la sesión): `viewModelScope.launch { registerDeviceUseCase() }`.
- Al cerrar sesión (en `ProfileViewModel.logout`), ANTES de `authRepository.logout()`: `unregisterDeviceUseCase()`. La API necesita saber quién es el usuario para quitar el token.

## 6. Envío desde el servidor

Lo hace el backend de Lali con el Firebase Admin SDK, leyendo los tokens de la tabla `device_tokens`. Ejemplo de evento real: al confirmar una cita (`PATCH /appointments/{id}/status` con `CONFIRMED`), enviar un aviso al dueño con `data = {title, body, screen: "appointments"}`.
