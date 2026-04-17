package com.personal.shieldcall.data.repository

import com.personal.shieldcall.core.time.TimeProvider
import com.personal.shieldcall.data.db.dao.BlockedCallDao
import com.personal.shieldcall.data.db.entity.BlockedCallEntity
import com.personal.shieldcall.domain.model.BlockReason
import com.personal.shieldcall.domain.model.BlockedCallRecord
import com.personal.shieldcall.domain.model.DashboardStats
import com.personal.shieldcall.domain.model.RuleAction
import com.personal.shieldcall.domain.model.SmsStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BlockedCallRepository @Inject constructor(
    private val blockedCallDao: BlockedCallDao,
    private val smsHistoryRepository: SmsHistoryRepository,
    private val timeProvider: TimeProvider
) {
    fun observeAll(): Flow<List<BlockedCallRecord>> =
        blockedCallDao.observeAll().map { list -> list.map { it.toRecord() } }

    fun observeFiltered(
        query: String?,
        reason: BlockReason?,
        fromEpochMillis: Long,
        toEpochMillis: Long
    ): Flow<List<BlockedCallRecord>> =
        blockedCallDao.observeFiltered(query, reason?.name, fromEpochMillis, toEpochMillis)
            .map { list -> list.map { it.toRecord() } }

    fun observeDashboardStats(): Flow<DashboardStats> {
        val today = blockedCallDao.observeCountSince(timeProvider.todayStartMillis())
        val week = blockedCallDao.observeCountSince(timeProvider.weekStartMillis())
        val sms = smsHistoryRepository.observeSentCount()
        return combine(today, week, sms) { todayCount, weekCount, smsCount ->
            DashboardStats(todayCount, weekCount, smsCount)
        }
    }

    suspend fun insertBlockedCall(
        phoneNumber: String?,
        normalizedNumber: String?,
        reason: BlockReason,
        appliedRule: String,
        action: RuleAction,
        smsStatus: SmsStatus,
        errorMessage: String? = null
    ): Long {
        return blockedCallDao.insert(
            BlockedCallEntity(
                phoneNumber = phoneNumber,
                normalizedNumber = normalizedNumber,
                occurredAtEpochMillis = timeProvider.nowMillis(),
                reason = reason.name,
                appliedRule = appliedRule,
                action = action.name,
                smsStatus = smsStatus.name,
                errorMessage = errorMessage
            )
        )
    }

    suspend fun updateSmsStatus(id: Long, status: SmsStatus, errorMessage: String?) {
        blockedCallDao.updateSmsStatus(id, status.name, errorMessage)
    }

    suspend fun getAllOnce(): List<BlockedCallRecord> = blockedCallDao.getAllOnce().map { it.toRecord() }

    suspend fun clear() = blockedCallDao.clear()
}
