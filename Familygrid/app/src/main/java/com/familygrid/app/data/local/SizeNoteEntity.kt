package com.familygrid.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "size_notes")
data class SizeNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val memberName: String = "",
    val brandName: String = "",
    val fitPreference: String = "True to size",
    val content: String,
    val updatedDate: String
)
