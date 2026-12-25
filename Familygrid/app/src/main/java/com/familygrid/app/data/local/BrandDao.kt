package com.familygrid.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BrandDao {
    @Query("SELECT * FROM brands ORDER BY name ASC")
    fun observeAll(): Flow<List<BrandEntity>>

    @Query("SELECT * FROM brands WHERE LOWER(TRIM(name)) = LOWER(TRIM(:name)) LIMIT 1")
    suspend fun findByNameIgnoreCase(name: String): BrandEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(brand: BrandEntity): Long

    @Update
    suspend fun update(brand: BrandEntity)

    @Delete
    suspend fun delete(brand: BrandEntity)
}
