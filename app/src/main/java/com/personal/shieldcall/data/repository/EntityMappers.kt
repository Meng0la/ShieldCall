package com.personal.shieldcall.data.repository

import com.personal.shieldcall.data.db.entity.BlacklistEntity
import com.personal.shieldcall.data.db.entity.BlockedCallEntity
import com.personal.shieldcall.data.db.entity.SmsHistoryEntity
import com.personal.shieldcall.data.db.entity.WhitelistEntity
import com.personal.shieldcall.domain.model.BlockReason
import com.personal.shieldcall.domain.model.BlockedCallRecord
import com.personal.shieldcall.domain.model.EntryType
import com.personal.shieldcall.domain.model.ListEntry
import com.personal.shieldcall.domain.model.RuleAction
import com.personal.shieldcall.domain.model.SmsHistoryRecord
import com.personal.shieldcall.domain.model.SmsStatus

private inline fun <reified T : Enum<T>> enumOrDefault(value: String, fallback: T): T {
    return runCatching { enumValueOf<T>(value) }.getOrDefault(fallback)
}

fun BlockedCallEntity.toRecord() = BlockedCallRecord(
    id = id,
    phoneNumber = phoneNumber,
    normalizedNumber = normalizedNumber,
    occurredAtEpochMillis = occurredAtEpochMillis,
    reason = enumOrDefault(reason, BlockReason.NONE),
    appliedRule = appliedRule,
    action = enumOrDefault(action, RuleAction.ALLOW),
    smsStatus = enumOrDefault(smsStatus, SmsStatus.NOT_APPLICABLE),
    errorMessage = errorMessage
)

fun SmsHistoryEntity.toRecord() = SmsHistoryRecord(
    id = id,
    phoneNumber = phoneNumber,
    normalizedNumber = normalizedNumber,
    message = message,
    attemptedAtEpochMillis = attemptedAtEpochMillis,
    status = enumOrDefault(status, SmsStatus.NOT_APPLICABLE),
    errorMessage = errorMessage
)

fun WhitelistEntity.toListEntry() = ListEntry(
    id = id,
    value = value,
    type = enumOrDefault(type, EntryType.NUMBER),
    note = note,
    neverBlock = neverBlock
)

fun BlacklistEntity.toListEntry() = ListEntry(
    id = id,
    value = value,
    type = enumOrDefault(type, EntryType.NUMBER),
    note = note,
    neverBlock = false
)
