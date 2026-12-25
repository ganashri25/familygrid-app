package com.familygrid.app.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "brand_sizes",
    foreignKeys = [
        ForeignKey(
            entity = BrandEntity::class,
            parentColumns = ["id"],
            childColumns = ["brandId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = FamilyMemberEntity::class,
            parentColumns = ["id"],
            childColumns = ["memberId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("brandId"), Index("memberId")]
)
data class BrandSizeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val brandId: Int,
    val memberId: Int,
    val category: String,
    val sizeLabel: String,
    val fitNote: String = ""
)
