package com.familygrid.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SizeNoteDao {
    @Query("SELECT * FROM size_notes ORDER BY updatedDate DESC, id DESC")
    fun observeAll(): Flow<List<SizeNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: SizeNoteEntity): Long

    @Update
    suspend fun update(note: SizeNoteEntity)

    @Delete
    suspend fun delete(note: SizeNoteEntity)
}
