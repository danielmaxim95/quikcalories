package com.maxddev.quikcalories.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.maxddev.quikcalories.data.DailyFoodSummary
import com.maxddev.quikcalories.data.FoodEntry
import com.maxddev.quikcalories.data.FoodEntryDao
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FoodViewModel(private val foodEntryDao: FoodEntryDao) : ViewModel() {

    val dailySummary: StateFlow<List<DailyFoodSummary>> = foodEntryDao.getDailySummary()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addMeal(calories: Int) {
        viewModelScope.launch {
            foodEntryDao.insert(
                FoodEntry(
                    timestamp = System.currentTimeMillis(),
                    calories = calories
                )
            )
        }
    }
}

class FoodViewModelFactory(private val foodEntryDao: FoodEntryDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FoodViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FoodViewModel(foodEntryDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
