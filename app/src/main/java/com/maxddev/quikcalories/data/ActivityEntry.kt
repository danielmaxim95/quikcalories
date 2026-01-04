package com.maxddev.quikcalories.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class ActivityEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    var calories: Int,
    val timestamp: Long
)