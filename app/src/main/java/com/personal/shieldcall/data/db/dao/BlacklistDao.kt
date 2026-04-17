package com.personal.shieldcall.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.personal.shieldcall.data.db.entity.BlacklistEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BlacklistDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: BlacklistEntity): Long

    @Delete
    suspend fun delete(entity: BlacklistEntity)

    @Query("SELECT * FROM blacklist ORDER BY createdAtEpochMillis DESC")
    fun observeAll(): Flow<List<BlacklistEntity>>

    @Query("SELECT * FROM blacklist ORDER BY createdAtEpochMillis DESC")
    suspend fun getAllOnce(): List<BlacklistEntity>

    @Query("DELETE FROM blacklist WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM blacklist")
    suspend fun clear()
}
