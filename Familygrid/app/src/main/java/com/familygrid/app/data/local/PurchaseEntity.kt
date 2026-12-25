package com.familygrid.app.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "purchases",
    foreignKeys = [
        ForeignKey(
            entity = BrandEntity::class,
            parentColumns = ["id"],
            childColumns = ["brandId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("brandId")]
)
data class PurchaseEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val brandId: Int? = null,
    val brandName: String,
    val memberName: String,
    val itemName: String,
    val category: String = "Casual",
    val size: String,
    val price: Double = 0.0,
    val store: String = "",
    val date: String,
    val fitStatus: String = "Perfect fit"
)
