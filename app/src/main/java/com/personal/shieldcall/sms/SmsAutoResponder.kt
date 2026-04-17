package com.personal.shieldcall.sms

import com.personal.shieldcall.core.time.TimeProvider
import com.personal.shieldcall.data.repository.BlockedCallRepository
import com.personal.shieldcall.data.repository.SettingsRepository
import com.personal.shieldcall.data.repository.SmsHistoryRepository
import com.personal.shieldcall.domain.model.SmsMode
import com.personal.shieldcall.domain.model.SmsStatus
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SmsAutoResponder @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val smsHistoryRepository: SmsHistoryRepository,
    private val blockedCallRepository: BlockedCallRepository,
    private val templateRenderer: SmsTemplateRenderer,
    private val directSmsSender: DirectSmsSender,
    private val fallbackNotifier: SmsFallbackNotifier,
    private val timeProvider: TimeProvider
) {
    suspend fun handle(request: SmsAutoResponseRequest): SmsStatus {
        val prefs = settingsRepository.preferences.first()
        val number = request.phoneNumber
        val normalized = request.normalizedNumber
        val status = when {
            !prefs.autoSmsEnabled -> SmsSendResult(SmsStatus.DISABLED)
            number.isNullOrBlank() || normalized.isNullOrBlank() -> SmsSendResult(SmsStatus.SKIPPED_PRIVATE)
            request.isSavedContact -> SmsSendResult(SmsStatus.SKIPPED_CONTACT)
            request.isWhitelisted -> SmsSendResult(SmsStatus.SKIPPED_WHITELIST)
            isInsideAntiLoop(normalized, prefs.antiLoopHours) -> SmsSendResult(SmsStatus.SKIPPED_ANTI_LOOP)
            else -> sendOrPrepareFallback(
                phoneNumber = number,
                normalizedNumber = normalized,
                template = prefs.smsTemplate,
                mode = prefs.smsMode
            )
        }

        blockedCallRepository.updateSmsStatus(request.blockedCallId, status.status, status.errorMessage)
        return status.status
    }

    private suspend fun isInsideAntiLoop(normalizedNumber: String, hours: Int): Boolean {
        val latest = smsHistoryRepository.latestForNumber(normalizedNumber) ?: return false
        val windowMillis = hours.coerceAtLeast(1) * 60L * 60L * 1000L
        return timeProvider.nowMillis() - latest.attemptedAtEpochMillis < windowMillis
    }

    private suspend fun sendOrPrepareFallback(
        phoneNumber: String,
        normalizedNumber: String,
        template: String,
        mode: SmsMode
    ): SmsSendResult {
        val message = templateRenderer.render(template, phoneNumber, timeProvider.nowMillis())
        val result = when (mode) {
            SmsMode.DIRECT -> {
                val direct = directSmsSender.send(phoneNumber, message)
                if (direct.status == SmsStatus.SENT) direct else fallbackNotifier.notifyComposerReady(phoneNumber, message)
            }
            SmsMode.FALLBACK_COMPOSER -> fallbackNotifier.notifyComposerReady(phoneNumber, message)
        }
        smsHistoryRepository.insert(
            phoneNumber = phoneNumber,
            normalizedNumber = normalizedNumber,
            message = message,
            status = result.status,
            errorMessage = result.errorMessage
        )
        return result
    }
}
