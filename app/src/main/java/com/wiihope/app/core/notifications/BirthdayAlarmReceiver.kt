package com.cumplewii.app.core.notifications

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.cumplewii.app.MainActivity
import com.cumplewii.app.R

class BirthdayAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val name = intent.getStringExtra(EXTRA_NAME).orEmpty().ifBlank { "alguien especial" }
        val days = intent.getLongExtra(EXTRA_DAYS, 0L)
        val title = if (days == 0L) "Hoy cumple $name" else "$name cumple en $days dias"
        val body = if (days == 0L) "Prepara un saludo bonito desde CumpleWii." else "Aun tienes tiempo para preparar un detalle."
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("screen", "cumples")
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            name.hashCode(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, "cumplewii_updates")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        context.getSystemService(android.app.NotificationManager::class.java)
            .notify((name + days).hashCode(), notification)
    }

    companion object {
        const val EXTRA_NAME = "name"
        const val EXTRA_DAYS = "days"
    }
}
