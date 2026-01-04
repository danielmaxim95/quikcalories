package com.maxddev.quikcalories.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class WeightEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    var weight: Float,
    val timestamp: Long
)