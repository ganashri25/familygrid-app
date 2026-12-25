package com.familygrid.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MeasurementReminderDao {
    @Query("SELECT * FROM measurement_reminders ORDER BY isCompleted ASC, date ASC, time ASC")
    fun observeAll(): Flow<List<MeasurementReminderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reminder: MeasurementReminderEntity): Long

    @Update
    suspend fun update(reminder: MeasurementReminderEntity)

    @Delete
    suspend fun delete(reminder: MeasurementReminderEntity)
}
