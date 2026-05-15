package com.example.gokulahealth.utils

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.gokulahealth.receiver.VaccinationAlarmReceiver

object AlarmScheduler {

    fun scheduleVaccinationAlarm(
        context: Context,
        vaccinationId: Int,
        cattleName: String,
        vaccineName: String,
        scheduledTimeMillis: Long
    ) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)

        val intent = Intent(context, VaccinationAlarmReceiver::class.java).apply {
            putExtra("cattle_name", cattleName)
            putExtra("vaccine_name", vaccineName)
            putExtra("notification_id", vaccinationId)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            vaccinationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Use setAndAllowWhileIdle so it fires even in doze mode
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            scheduledTimeMillis,
            pendingIntent
        )
    }

    fun cancelVaccinationAlarm(context: Context, vaccinationId: Int) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        val intent = Intent(context, VaccinationAlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            vaccinationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
}