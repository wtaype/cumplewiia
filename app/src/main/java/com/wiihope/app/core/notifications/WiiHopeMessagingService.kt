package com.cumplewii.app.core.notifications

import android.app.PendingIntent
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.cumplewii.app.MainActivity
import com.cumplewii.app.R
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class CumpleWiiMessagingService : FirebaseMessagingService() {
    override fun onMessageReceived(message: RemoteMessage) {
        val title = message.notification?.title ?: message.data["title"] ?: "CumpleWii"
        val body = message.notification?.body ?: message.data["body"] ?: "Tienes una nueva novedad"
        val screen = message.data["screen"] ?: "home"
        val type = message.data["type"] ?: screen.ifBlank { "esperanza" }
        LocalMessageStore.saveMessage(
            this,
            LocalMessage(
                id = message.messageId ?: System.currentTimeMillis().toString(),
                title = title,
                body = body,
                type = type,
                screen = screen,
            ),
        )
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("screen", screen)
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            screen.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(this, "cumplewii_updates")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        getSystemService(android.app.NotificationManager::class.java).notify(System.currentTimeMillis().toInt(), notification)
    }
}
