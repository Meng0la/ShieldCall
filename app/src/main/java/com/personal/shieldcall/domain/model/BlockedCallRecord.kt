package com.personal.shieldcall.domain.model

data class BlockedCallRecord(
    val id: Long,
    val phoneNumber: String?,
    val normalizedNumber: String?,
    val occurredAtEpochMillis: Long,
    val reason: BlockReason,
    val appliedRule: String,
    val action: RuleAction,
    val smsStatus: SmsStatus,
    val errorMessage: String?
)
