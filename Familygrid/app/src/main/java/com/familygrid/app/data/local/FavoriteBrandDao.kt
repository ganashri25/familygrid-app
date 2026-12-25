package com.familygrid.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteBrandDao {
    @Query("SELECT * FROM favorite_brands ORDER BY name ASC")
    fun observeAll(): Flow<List<FavoriteBrandEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(brand: FavoriteBrandEntity): Long

    @Update
    suspend fun update(brand: FavoriteBrandEntity)

    @Delete
    suspend fun delete(brand: FavoriteBrandEntity)
}
