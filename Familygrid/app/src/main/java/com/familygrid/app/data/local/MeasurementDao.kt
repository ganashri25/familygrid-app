package com.familygrid.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MeasurementDao {
    @Query("SELECT * FROM measurements WHERE memberId = :memberId ORDER BY id DESC")
    fun observeForMember(memberId: Int): Flow<List<MeasurementEntity>>

    @Query("SELECT * FROM measurements ORDER BY id DESC")
    fun observeAll(): Flow<List<MeasurementEntity>>

    @Query("SELECT COUNT(*) FROM measurements WHERE memberId = :memberId")
    suspend fun countForMember(memberId: Int): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(measurement: MeasurementEntity): Long

    @Update
    suspend fun update(measurement: MeasurementEntity)

    @Delete
    suspend fun delete(measurement: MeasurementEntity)

    @Query("DELETE FROM measurements WHERE memberId = :memberId")
    suspend fun deleteAllForMember(memberId: Int)
}
