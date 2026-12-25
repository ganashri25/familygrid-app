package com.familygrid.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BrandSizeDao {
    @Query("SELECT * FROM brand_sizes ORDER BY id DESC")
    fun observeAll(): Flow<List<BrandSizeEntity>>

    @Query("SELECT * FROM brand_sizes WHERE brandId = :brandId ORDER BY id DESC")
    fun observeForBrand(brandId: Int): Flow<List<BrandSizeEntity>>

    @Query("SELECT COUNT(*) FROM brand_sizes WHERE brandId = :brandId")
    suspend fun countForBrand(brandId: Int): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(brandSize: BrandSizeEntity): Long

    @Update
    suspend fun update(brandSize: BrandSizeEntity)

    @Delete
    suspend fun delete(brandSize: BrandSizeEntity)

    @Query("DELETE FROM brand_sizes WHERE brandId = :brandId")
    suspend fun deleteAllForBrand(brandId: Int)
}
