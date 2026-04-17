package com.personal.shieldcall.services

import android.telecom.Call
import android.telecom.Connection
import android.os.Build
import com.personal.shieldcall.contacts.ContactRepository
import com.personal.shieldcall.data.repository.BlockedCallRepository
import com.personal.shieldcall.data.repository.ListRepository
import com.personal.shieldcall.data.repository.SettingsRepository
import com.personal.shieldcall.domain.model.CallEvaluationInput
import com.personal.shieldcall.domain.model.RuleAction
import com.personal.shieldcall.domain.model.SmsStatus
import com.personal.shieldcall.domain.model.VerificationStatus
import com.personal.shieldcall.domain.rules.PhoneNumberNormalizer
import com.personal.shieldcall.domain.rules.RuleEngine
import com.personal.shieldcall.sms.SmsAutoResponseRequest
import kotlinx.coroutines.flow.first
import java.time.LocalTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CallScreeningProcessor @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val listRepository: ListRepository,
    private val contactRepository: ContactRepository,
    private val blockedCallRepository: BlockedCallRepository,
    private val ruleEngine: RuleEngine,
    private val normalizer: PhoneNumberNormalizer,
    private val responseFactory: CallResponseFactory
) {
    suspend fun process(details: Call.Details): ScreeningResult {
        val incoming = details.callDirection == Call.Details.DIRECTION_INCOMING
        if (!incoming) {
            return ScreeningResult(responseFactory.allow())
        }

        val rawNumber = details.handle?.schemeSpecificPart
        val normalized = normalizer.normalize(rawNumber)
        val privateNumber = isPrivateNumber(rawNumber, normalized)
        val contacts = contactRepository.isSavedContact(rawNumber)
        val whitelist = listRepository.whitelistOnce()
        val blacklist = listRepository.blacklistOnce()
        val prefs = settingsRepository.preferences.first()

        val decision = ruleEngine.evaluate(
            CallEvaluationInput(
                phoneNumber = rawNumber,
                normalizedNumber = normalized,
                isIncoming = true,
                isPrivate = privateNumber,
                isSavedContact = contacts.isSaved,
                contactsAvailable = contacts.available,
                verificationStatus = verificationStatus(details),
                preferences = prefs,
                whitelist = whitelist,
                blacklist = blacklist,
                localTime = LocalTime.now()
            )
        )

        if (decision.action == RuleAction.ALLOW) {
            return ScreeningResult(responseFactory.fromDecision(decision))
        }

        val initialSmsStatus = if (decision.action == RuleAction.SILENCE) {
            SmsStatus.NOT_APPLICABLE
        } else {
            SmsStatus.DISABLED
        }
        val blockedCallId = blockedCallRepository.insertBlockedCall(
            phoneNumber = rawNumber,
            normalizedNumber = normalized,
            reason = decision.reason,
            appliedRule = decision.appliedRule,
            action = decision.action,
            smsStatus = initialSmsStatus
        )
        val shouldAttemptSms = decision.action == RuleAction.REJECT || decision.action == RuleAction.BLOCK
        val smsRequest = if (shouldAttemptSms) {
            SmsAutoResponseRequest(
                blockedCallId = blockedCallId,
                phoneNumber = rawNumber,
                normalizedNumber = normalized,
                isSavedContact = contacts.isSaved,
                isWhitelisted = false,
                reason = decision.reason
            )
        } else {
            null
        }

        return ScreeningResult(
            response = responseFactory.fromDecision(decision),
            smsRequest = smsRequest
        )
    }

    private fun verificationStatus(details: Call.Details): VerificationStatus {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return VerificationStatus.UNAVAILABLE
        return when (details.callerNumberVerificationStatus) {
            Connection.VERIFICATION_STATUS_PASSED -> VerificationStatus.PASSED
            Connection.VERIFICATION_STATUS_FAILED -> VerificationStatus.FAILED
            Connection.VERIFICATION_STATUS_NOT_VERIFIED -> VerificationStatus.NOT_VERIFIED
            else -> VerificationStatus.UNAVAILABLE
        }
    }

    private fun isPrivateNumber(rawNumber: String?, normalized: String?): Boolean {
        if (normalized.isNullOrBlank()) return true
        val lowered = rawNumber.orEmpty().lowercase()
        return lowered.contains("private") ||
            lowered.contains("unknown") ||
            lowered.contains("anonymous") ||
            lowered.contains("restricted")
    }
}
