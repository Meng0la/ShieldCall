package com.personal.shieldcall.sms

import com.personal.shieldcall.domain.model.SmsStatus

data class SmsSendResult(
    val status: SmsStatus,
    val errorMessage: String? = null
)
