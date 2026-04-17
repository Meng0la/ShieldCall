package com.personal.shieldcall.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.personal.shieldcall.data.db.entity.SmsHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SmsHistoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: SmsHistoryEntity): Long

    @Query("SELECT * FROM sms_history ORDER BY attemptedAtEpochMillis DESC")
    fun observeAll(): Flow<List<SmsHistoryEntity>>

    @Query("SELECT * FROM sms_history WHERE normalizedNumber = :normalizedNumber ORDER BY attemptedAtEpochMillis DESC LIMIT 1")
    suspend fun latestForNumber(normalizedNumber: String): SmsHistoryEntity?

    @Query("SELECT COUNT(*) FROM sms_history WHERE status = :status")
    fun observeCountByStatus(status: String): Flow<Int>

    @Query("SELECT * FROM sms_history ORDER BY attemptedAtEpochMillis DESC")
    suspend fun getAllOnce(): List<SmsHistoryEntity>

    @Query("DELETE FROM sms_history")
    suspend fun clear()
}
