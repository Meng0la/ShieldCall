package com.personal.shieldcall.data.repository

import com.personal.shieldcall.core.time.TimeProvider
import com.personal.shieldcall.data.db.dao.SmsHistoryDao
import com.personal.shieldcall.data.db.entity.SmsHistoryEntity
import com.personal.shieldcall.domain.model.SmsHistoryRecord
import com.personal.shieldcall.domain.model.SmsStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SmsHistoryRepository @Inject constructor(
    private val smsHistoryDao: SmsHistoryDao,
    private val timeProvider: TimeProvider
) {
    fun observeAll(): Flow<List<SmsHistoryRecord>> =
        smsHistoryDao.observeAll().map { list -> list.map { it.toRecord() } }

    fun observeSentCount(): Flow<Int> = smsHistoryDao.observeCountByStatus(SmsStatus.SENT.name)

    suspend fun latestForNumber(normalizedNumber: String): SmsHistoryRecord? =
        smsHistoryDao.latestForNumber(normalizedNumber)?.toRecord()

    suspend fun insert(
        phoneNumber: String,
        normalizedNumber: String,
        message: String,
        status: SmsStatus,
        errorMessage: String? = null
    ): Long {
        return smsHistoryDao.insert(
            SmsHistoryEntity(
                phoneNumber = phoneNumber,
                normalizedNumber = normalizedNumber,
                message = message,
                attemptedAtEpochMillis = timeProvider.nowMillis(),
                status = status.name,
                errorMessage = errorMessage
            )
        )
    }

    suspend fun getAllOnce(): List<SmsHistoryRecord> = smsHistoryDao.getAllOnce().map { it.toRecord() }

    suspend fun clear() = smsHistoryDao.clear()
}
