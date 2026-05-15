package com.example.gokulahealth.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.gokulahealth.GokulaApp
import com.example.gokulahealth.data.model.MilkEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

class MilkViewModel(
    application: Application,
    private val cattleId: Int
) : AndroidViewModel(application) {

    private val milkEntryDao = (application as GokulaApp).database.milkEntryDao()

    val milkEntries: StateFlow<List<MilkEntry>> = milkEntryDao
        .getMilkEntriesForCattle(cattleId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _monthlyAverage = MutableStateFlow(0f)
    val monthlyAverage: StateFlow<Float> = _monthlyAverage

    init {
        refreshMonthlyAverage()
    }

    private fun refreshMonthlyAverage() {
        viewModelScope.launch {
            val startOfMonth = Calendar.getInstance().apply {
                set(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            _monthlyAverage.value = milkEntryDao
                .getMonthlyAverage(cattleId, startOfMonth) ?: 0f
        }
    }

    fun addMilkEntry(morningLiters: Float, eveningLiters: Float, notes: String) {
        viewModelScope.launch {
            milkEntryDao.insertMilkEntry(
                MilkEntry(
                    cattleId = cattleId,
                    date = System.currentTimeMillis(),
                    morningLiters = morningLiters,
                    eveningLiters = eveningLiters,
                    totalLiters = morningLiters + eveningLiters,
                    notes = notes
                )
            )
            refreshMonthlyAverage()
        }
    }

    // Factory needed because ViewModel takes a custom parameter (cattleId)
    class Factory(private val cattleId: Int) : ViewModelProvider.AndroidViewModelFactory() {
        override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
            throw UnsupportedOperationException("Use create(modelClass, extras) instead")
        }

        fun create(application: Application): MilkViewModel {
            return MilkViewModel(application, cattleId)
        }
    }
}