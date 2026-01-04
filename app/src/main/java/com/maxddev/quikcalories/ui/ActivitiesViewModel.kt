package com.maxddev.quikcalories.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.maxddev.quikcalories.data.ActivityEntry
import com.maxddev.quikcalories.data.ActivityEntryDao
import com.maxddev.quikcalories.data.DatedValue
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ActivitiesViewModel(private val activityEntryDao: ActivityEntryDao) : ViewModel() {

    val weeklyCalories: StateFlow<List<DatedValue>> = activityEntryDao.getWeeklyCalories()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addActivity(calories: Int) {
        viewModelScope.launch {
            activityEntryDao.insert(
                ActivityEntry(
                    timestamp = System.currentTimeMillis(),
                    calories = calories
                )
            )
        }
    }
}

class ActivitiesViewModelFactory(private val activityEntryDao: ActivityEntryDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ActivitiesViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ActivitiesViewModel(activityEntryDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
