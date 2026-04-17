package com.personal.shieldcall.domain.model

data class SmsHistoryRecord(
    val id: Long,
    val phoneNumber: String,
    val normalizedNumber: String,
    val message: String,
    val attemptedAtEpochMillis: Long,
    val status: SmsStatus,
    val errorMessage: String?
)
