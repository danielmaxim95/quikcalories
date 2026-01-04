package com.maxddev.quikcalories.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ActivityEntryDao {
    @Insert
    suspend fun insert(activityEntry: ActivityEntry)

    @Query("SELECT * FROM ActivityEntry ORDER BY timestamp DESC")
    fun getAll(): Flow<List<ActivityEntry>>

    @Query("""
        SELECT STRFTIME('%Y-%W', timestamp / 1000, 'unixepoch') as date, SUM(calories) as value
        FROM ActivityEntry
        GROUP BY date
        ORDER BY date DESC
    """)
    fun getWeeklyCalories(): Flow<List<DatedValue>>
}
