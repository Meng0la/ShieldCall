package com.personal.shieldcall.services

import android.telecom.CallScreeningService
import com.personal.shieldcall.sms.SmsAutoResponseRequest

data class ScreeningResult(
    val response: CallScreeningService.CallResponse,
    val smsRequest: SmsAutoResponseRequest? = null
)
