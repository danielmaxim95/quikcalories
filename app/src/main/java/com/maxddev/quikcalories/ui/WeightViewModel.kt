package com.maxddev.quikcalories.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.maxddev.quikcalories.data.DatedFValue
import com.maxddev.quikcalories.data.DatedValue
import com.maxddev.quikcalories.data.WeightEntry
import com.maxddev.quikcalories.data.WeightEntryDao
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

class WeightViewModel(private val weightEntryDao: WeightEntryDao) : ViewModel() {

    private val formatter = DateTimeFormatter
        .ofLocalizedDate(FormatStyle.LONG)
        .withZone(ZoneId.systemDefault())

    val weights: StateFlow<List<DatedFValue>> = weightEntryDao.getAll()
        .map { entries ->
            entries.map { entry ->
                DatedFValue(
                    date = formatter.format(Instant.ofEpochMilli(entry.timestamp)),
                    value = entry.weight
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addWeight(weight: Float) {
        viewModelScope.launch {
            weightEntryDao.insert(
                WeightEntry(
                    timestamp = System.currentTimeMillis(),
                    weight = weight
                )
            )
        }
    }
}

class WeightViewModelFactory(private val weightEntryDao: WeightEntryDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WeightViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return WeightViewModel(weightEntryDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
