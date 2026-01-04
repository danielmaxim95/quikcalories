package com.maxddev.quikcalories.data

import androidx.room.ColumnInfo

data class DatedValue(
    val date: String,
    @ColumnInfo(name = "value") val value: Int
)
data class DatedFValue(
    val date: String,
    @ColumnInfo(name = "value") val value: Float
)
