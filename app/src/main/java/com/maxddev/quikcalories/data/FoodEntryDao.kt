package com.maxddev.quikcalories.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodEntryDao {
    @Insert
    suspend fun insert(foodEntry: FoodEntry)

    @Query("""
        SELECT
            date,
            SUM(food_calories) as foodCalories,
            SUM(activity_calories) as activityCalories
        FROM (
            SELECT
                STRFTIME('%Y-%m-%d', timestamp / 1000, 'unixepoch') as date,
                calories as food_calories,
                0 as activity_calories
            FROM FoodEntry
            UNION ALL
            SELECT
                STRFTIME('%Y-%m-%d', timestamp / 1000, 'unixepoch') as date,
                0 as food_calories,
                calories as activity_calories
            FROM ActivityEntry
        )
        GROUP BY date
        ORDER BY date DESC
    """)
    fun getDailySummary(): Flow<List<DailyFoodSummary>>
}
