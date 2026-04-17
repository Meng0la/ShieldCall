package com.personal.shieldcall.domain.model

import java.time.LocalTime

data class CallEvaluationInput(
    val phoneNumber: String?,
    val normalizedNumber: String?,
    val isIncoming: Boolean,
    val isPrivate: Boolean,
    val isSavedContact: Boolean,
    val contactsAvailable: Boolean,
    val verificationStatus: VerificationStatus,
    val preferences: AppPreferences,
    val whitelist: List<ListEntry>,
    val blacklist: List<ListEntry>,
    val localTime: LocalTime
)
