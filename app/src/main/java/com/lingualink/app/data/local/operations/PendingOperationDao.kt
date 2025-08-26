package com.lingualink.app.data.local.operations

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface PendingOperationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(operation: PendingOperation)

    @Query("SELECT * FROM pending_operations")
    suspend fun getAll(): List<PendingOperation>

    @Delete
    suspend fun delete(operation: PendingOperation)

    @Query("DELETE FROM pending_operations")
    suspend fun deleteAll()
}