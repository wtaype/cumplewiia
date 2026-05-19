package com.cumplewii.app.core.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.cumplewii.app.core.model.Birthday
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

class BirthdayNotificationScheduler(private val context: Context) {
    private val alarmManager = context.getSystemService(AlarmManager::class.java)
    private val zone = ZoneId.systemDefault()

    fun scheduleAll(birthdays: List<Birthday>) {
        birthdays.forEach(::schedule)
    }

    fun schedule(birthday: Birthday) {
        if (birthday.id.isBlank()) return
        val nextDate = birthday.nextDate()
        scheduleAt(birthday, nextDate.minusDays(2), LocalTime.of(9, 0), 2)
        scheduleAt(birthday, nextDate, LocalTime.of(8, 0), 0)
    }

    private fun scheduleAt(birthday: Birthday, date: LocalDate, time: LocalTime, days: Long) {
        val trigger = LocalDateTime.of(date, time)
        if (trigger.isBefore(LocalDateTime.now().plusMinutes(1))) return
        val millis = trigger.atZone(zone).toInstant().toEpochMilli()
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            (birthday.id + "-$days").hashCode(),
            Intent(context, BirthdayAlarmReceiver::class.java).apply {
                putExtra(BirthdayAlarmReceiver.EXTRA_NAME, birthday.nombre)
                putExtra(BirthdayAlarmReceiver.EXTRA_DAYS, days)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pendingIntent)
    }
}
