package com.familygrid.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "measurement_reminders")
data class MeasurementReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val memberName: String,
    val message: String,
    val date: String,
    val time: String,
    val isCompleted: Boolean = false
)
