package com.personal.shieldcall.sms

import com.personal.shieldcall.domain.model.BlockReason

data class SmsAutoResponseRequest(
    val blockedCallId: Long,
    val phoneNumber: String?,
    val normalizedNumber: String?,
    val isSavedContact: Boolean,
    val isWhitelisted: Boolean,
    val reason: BlockReason
)
