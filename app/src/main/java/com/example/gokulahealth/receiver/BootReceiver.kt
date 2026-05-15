package com.example.gokulahealth.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.gokulahealth.GokulaApp
import com.example.gokulahealth.utils.AlarmScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            // Re-schedule all pending vaccinations after reboot
            val db = (context.applicationContext as GokulaApp).database
            CoroutineScope(Dispatchers.IO).launch {
                val upcoming = db.vaccinationDao()
                    .getUpcomingVaccinations(System.currentTimeMillis())
                upcoming.forEach { vaccination ->
                    val cattle = db.cattleDao().getCattleById(vaccination.cattleId)
                    AlarmScheduler.scheduleVaccinationAlarm(
                        context = context,
                        vaccinationId = vaccination.id,
                        cattleName = cattle?.name ?: "Cattle",
                        vaccineName = vaccination.vaccineName,
                        scheduledTimeMillis = vaccination.scheduledDate
                    )
                }
            }
        }
    }
}