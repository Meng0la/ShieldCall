package com.personal.shieldcall.data.repository

import com.personal.shieldcall.core.time.TimeProvider
import com.personal.shieldcall.data.db.dao.BlacklistDao
import com.personal.shieldcall.data.db.dao.WhitelistDao
import com.personal.shieldcall.data.db.entity.BlacklistEntity
import com.personal.shieldcall.data.db.entity.WhitelistEntity
import com.personal.shieldcall.domain.model.EntryType
import com.personal.shieldcall.domain.model.ListEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ListRepository @Inject constructor(
    private val whitelistDao: WhitelistDao,
    private val blacklistDao: BlacklistDao,
    private val timeProvider: TimeProvider
) {
    fun observeWhitelist(): Flow<List<ListEntry>> =
        whitelistDao.observeAll().map { list -> list.map { it.toListEntry() } }

    fun observeBlacklist(): Flow<List<ListEntry>> =
        blacklistDao.observeAll().map { list -> list.map { it.toListEntry() } }

    suspend fun whitelistOnce(): List<ListEntry> = whitelistDao.getAllOnce().map { it.toListEntry() }

    suspend fun blacklistOnce(): List<ListEntry> = blacklistDao.getAllOnce().map { it.toListEntry() }

    suspend fun addWhitelist(value: String, type: EntryType, note: String = "", neverBlock: Boolean = true) {
        if (value.isBlank()) return
        whitelistDao.upsert(
            WhitelistEntity(
                value = value.trim(),
                type = type.name,
                note = note.trim(),
                neverBlock = neverBlock,
                createdAtEpochMillis = timeProvider.nowMillis()
            )
        )
    }

    suspend fun addBlacklist(value: String, type: EntryType, note: String = "") {
        if (value.isBlank()) return
        blacklistDao.upsert(
            BlacklistEntity(
                value = value.trim(),
                type = type.name,
                note = note.trim(),
                createdAtEpochMillis = timeProvider.nowMillis()
            )
        )
    }

    suspend fun deleteWhitelist(id: Long) = whitelistDao.deleteById(id)
    suspend fun deleteBlacklist(id: Long) = blacklistDao.deleteById(id)
    suspend fun clearWhitelist() = whitelistDao.clear()
    suspend fun clearBlacklist() = blacklistDao.clear()
}
