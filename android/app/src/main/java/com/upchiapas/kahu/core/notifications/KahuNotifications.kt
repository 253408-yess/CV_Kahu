package com.upchiapas.kahu.core.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.upchiapas.kahu.MainActivity

/**
 * Notificaciones locales de Kahú: canal propio, permiso POST_NOTIFICATIONS y deep link.
 *
 * Al tocar una notificación se abre MainActivity con el extra EXTRA_SCREEN.
 * KahuNavHost lo convierte en la pantalla correcta según el rol (cliente o administrador).
 */
object KahuNotifications {

    const val CHANNEL_ID = "kahu_citas"
    const val EXTRA_SCREEN = "kahu_screen"

    /** Valor de EXTRA_SCREEN que abre las citas (agenda para el admin, "Mis Citas" para el cliente). */
    const val SCREEN_APPOINTMENTS = "appointments"

    /** Se llama una vez al iniciar la app (KahuApp). Crear un canal que ya existe no hace nada. */
    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Citas y avisos de Kahú",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Confirmaciones y recordatorios de tus citas"
        }
        manager.createNotificationChannel(channel)
    }

    /** En Android 13 o superior el permiso se pide en ejecución; antes de eso siempre está concedido. */
    fun hasPermission(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    /** Muestra una notificación. Si no hay permiso, no hace nada. */
    @SuppressLint("MissingPermission")
    fun show(context: Context, notificationId: Int, title: String, body: String, screen: String?) {
        if (!hasPermission(context)) return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_SINGLE_TOP or
                Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (screen != null) putExtra(EXTRA_SCREEN, screen)
        }
        val pending = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pending)
            .build()
        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }
}
