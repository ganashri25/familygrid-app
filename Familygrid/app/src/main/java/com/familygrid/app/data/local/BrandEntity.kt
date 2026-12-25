package com.familygrid.app.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "brands",
    indices = [Index(value = ["name"], unique = true)]
)
data class BrandEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String = "Casual",
    val description: String = "",
    val sizeSystem: String = "International",
    val notes: String = "",
    val savedSizeCount: Int = 0,
    val accentColorIndex: Int = 0
)
