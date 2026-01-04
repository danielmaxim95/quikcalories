package com.maxddev.quikcalories.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WeightEntryDao {
    @Insert
    suspend fun insert(weightEntry: WeightEntry)

    @Query("SELECT * FROM WeightEntry ORDER BY timestamp DESC")
    fun getAll(): Flow<List<WeightEntry>>
}
