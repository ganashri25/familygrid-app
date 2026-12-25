package com.familygrid.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_brands")
data class FavoriteBrandEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String = "Casual",
    val preferredSize: String = "",
    val notes: String = "",
    val accentColorIndex: Int = 0
)
