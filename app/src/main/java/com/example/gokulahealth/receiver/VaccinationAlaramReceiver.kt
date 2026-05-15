package com.example.gokulahealth.receiver

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.example.gokulahealth.MainActivity

class VaccinationAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val cattleName = intent.getStringExtra("cattle_name") ?: "Your cattle"
        val vaccineName = intent.getStringExtra("vaccine_name") ?: "Vaccination"
        val notificationId = intent.getIntExtra("notification_id", 0)

        createNotificationChannel(context)

        val activityIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, notificationId, activityIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("💉 Vaccination Due!")
            .setContentText("$cattleName needs $vaccineName today")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("$cattleName is due for $vaccineName. Please contact your vet and administer the vaccine today."))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val notificationManager = context.getSystemService(NotificationManager::class.java)
        notificationManager.notify(notificationId, notification)
    }

    private fun createNotificationChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Vaccination Reminders",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Alerts for upcoming cattle vaccinations"
        }
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    companion object {
        const val CHANNEL_ID = "vaccination_channel"
    }
}