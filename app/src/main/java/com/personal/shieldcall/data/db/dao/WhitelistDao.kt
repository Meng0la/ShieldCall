package com.personal.shieldcall.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.personal.shieldcall.data.db.entity.WhitelistEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WhitelistDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: WhitelistEntity): Long

    @Delete
    suspend fun delete(entity: WhitelistEntity)

    @Query("SELECT * FROM whitelist ORDER BY createdAtEpochMillis DESC")
    fun observeAll(): Flow<List<WhitelistEntity>>

    @Query("SELECT * FROM whitelist ORDER BY createdAtEpochMillis DESC")
    suspend fun getAllOnce(): List<WhitelistEntity>

    @Query("DELETE FROM whitelist WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM whitelist")
    suspend fun clear()
}
