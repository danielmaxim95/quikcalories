package com.maxddev.quikcalories.data

data class DailyFoodSummary(
    val date: String,
    val foodCalories: Int,
    val activityCalories: Int
) {
    val netCalories: Int
        get() = foodCalories - activityCalories
}
