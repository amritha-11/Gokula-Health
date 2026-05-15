package com.example.gokulahealth.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.gokulahealth.GokulaApp
import com.example.gokulahealth.data.model.Vaccination
import com.example.gokulahealth.utils.AlarmScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class VaccinationViewModel(
    application: Application,
    private val cattleId: Int,
    private val cattleName: String
) : AndroidViewModel(application) {

    private val db = (application as GokulaApp).database
    private val vaccinationDao = db.vaccinationDao()

    val vaccinations: StateFlow<List<Vaccination>> = vaccinationDao
        .getVaccinationsForCattle(cattleId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addVaccination(vaccineName: String, scheduledDateMillis: Long, context: Context) {
        viewModelScope.launch {
            val vaccination = Vaccination(
                cattleId = cattleId,
                vaccineName = vaccineName,
                scheduledDate = scheduledDateMillis
            )
            val id = vaccinationDao.insertVaccination(vaccination)

            AlarmScheduler.scheduleVaccinationAlarm(
                context = context,
                vaccinationId = id.toInt(),
                cattleName = cattleName,
                vaccineName = vaccineName,
                scheduledTimeMillis = scheduledDateMillis
            )
        }
    }

    fun markAsCompleted(vaccination: Vaccination, context: Context) {
        viewModelScope.launch {
            vaccinationDao.updateVaccination(
                vaccination.copy(
                    isCompleted = true,
                    administeredDate = System.currentTimeMillis()
                )
            )
            // Cancel the alarm since it's done
            AlarmScheduler.cancelVaccinationAlarm(context, vaccination.id)
        }
    }

    class Factory(
        private val cattleId: Int,
        private val cattleName: String
    ) : ViewModelProvider.AndroidViewModelFactory() {
        fun create(application: Application): VaccinationViewModel {
            return VaccinationViewModel(application, cattleId, cattleName)
        }
    }
}