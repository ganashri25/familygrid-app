package com.familygrid.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wishlist_items")
data class WishlistItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val memberName: String = "",
    val brandName: String = "",
    val preferredSize: String,
    val estimatedPrice: Double = 0.0,
    val store: String = "",
    val notes: String = ""
)
