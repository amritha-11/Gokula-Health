package com.example.gokulahealth.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gokulahealth.GokulaApp
import com.example.gokulahealth.data.CattleRepository
import com.example.gokulahealth.data.model.Cattle
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CattleViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CattleRepository(
        (application as GokulaApp).database.cattleDao()
    )

    // All cattle as a StateFlow — UI observes this
    val allCattle: StateFlow<List<Cattle>> = repository.allCattle
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun insertCattle(cattle: Cattle) {
        viewModelScope.launch {
            repository.insertCattle(cattle)
        }
    }

    fun updateCattle(cattle: Cattle) {
        viewModelScope.launch {
            repository.updateCattle(cattle)
        }
    }

    fun deleteCattle(cattle: Cattle) {
        viewModelScope.launch {
            repository.deleteCattle(cattle)
        }
    }
}