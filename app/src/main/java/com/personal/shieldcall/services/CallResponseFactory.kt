package com.personal.shieldcall.services

import android.telecom.CallScreeningService
import com.personal.shieldcall.domain.model.CallDecision
import com.personal.shieldcall.domain.model.RuleAction
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CallResponseFactory @Inject constructor() {
    fun fromDecision(decision: CallDecision): CallScreeningService.CallResponse {
        val builder = CallScreeningService.CallResponse.Builder()
        when (decision.action) {
            RuleAction.ALLOW -> builder
                .setDisallowCall(false)
                .setRejectCall(false)
                .setSilenceCall(false)
                .setSkipCallLog(false)
                .setSkipNotification(false)

            RuleAction.SILENCE -> builder
                .setDisallowCall(false)
                .setRejectCall(false)
                .setSilenceCall(true)
                .setSkipCallLog(false)
                .setSkipNotification(false)

            RuleAction.REJECT -> builder
                .setDisallowCall(true)
                .setRejectCall(true)
                .setSilenceCall(false)
                .setSkipCallLog(decision.skipCallLog)
                .setSkipNotification(decision.skipNotification)

            RuleAction.BLOCK -> builder
                .setDisallowCall(true)
                .setRejectCall(false)
                .setSilenceCall(false)
                .setSkipCallLog(decision.skipCallLog)
                .setSkipNotification(decision.skipNotification)
        }
        return builder.build()
    }

    fun allow(): CallScreeningService.CallResponse = fromDecision(CallDecision.allow("Falha segura: permitir"))
}
