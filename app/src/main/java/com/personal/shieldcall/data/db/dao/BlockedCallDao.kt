package com.personal.shieldcall.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.personal.shieldcall.data.db.entity.BlockedCallEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BlockedCallDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: BlockedCallEntity): Long

    @Query(
        """
        UPDATE blocked_calls
        SET smsStatus = :smsStatus, errorMessage = :errorMessage
        WHERE id = :id
        """
    )
    suspend fun updateSmsStatus(id: Long, smsStatus: String, errorMessage: String?)

    @Query("SELECT * FROM blocked_calls ORDER BY occurredAtEpochMillis DESC")
    fun observeAll(): Flow<List<BlockedCallEntity>>

    @Query(
        """
        SELECT * FROM blocked_calls
        WHERE (:query IS NULL OR :query = '' OR phoneNumber LIKE '%' || :query || '%' OR normalizedNumber LIKE '%' || :query || '%')
          AND (:reason IS NULL OR :reason = '' OR reason = :reason)
          AND occurredAtEpochMillis BETWEEN :fromEpochMillis AND :toEpochMillis
        ORDER BY occurredAtEpochMillis DESC
        """
    )
    fun observeFiltered(
        query: String?,
        reason: String?,
        fromEpochMillis: Long,
        toEpochMillis: Long
    ): Flow<List<BlockedCallEntity>>

    @Query("SELECT COUNT(*) FROM blocked_calls WHERE occurredAtEpochMillis >= :sinceEpochMillis")
    fun observeCountSince(sinceEpochMillis: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM blocked_calls")
    suspend fun count(): Int

    @Query("SELECT * FROM blocked_calls ORDER BY occurredAtEpochMillis DESC")
    suspend fun getAllOnce(): List<BlockedCallEntity>

    @Query("DELETE FROM blocked_calls")
    suspend fun clear()
}
