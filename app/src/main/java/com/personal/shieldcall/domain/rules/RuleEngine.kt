package com.personal.shieldcall.domain.rules

import com.personal.shieldcall.domain.model.BlockReason
import com.personal.shieldcall.domain.model.CallDecision
import com.personal.shieldcall.domain.model.CallEvaluationInput
import com.personal.shieldcall.domain.model.EntryType
import com.personal.shieldcall.domain.model.ListEntry
import com.personal.shieldcall.domain.model.RuleAction
import com.personal.shieldcall.domain.model.VerificationStatus
import java.time.LocalTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RuleEngine @Inject constructor(
    private val normalizer: PhoneNumberNormalizer
) {
    fun evaluate(input: CallEvaluationInput): CallDecision {
        val prefs = input.preferences
        if (!input.isIncoming || !prefs.protectionEnabled) {
            return CallDecision.allow("Proteção inativa ou chamada não recebida")
        }

        val normalized = input.normalizedNumber
        if (normalized != null && input.whitelist.any { it.matches(normalized, normalizer) }) {
            return CallDecision(
                action = RuleAction.ALLOW,
                reason = BlockReason.WHITELISTED,
                appliedRule = "Número presente na whitelist",
                skipCallLog = false,
                skipNotification = false
            )
        }

        if (prefs.blockManualBlacklist && normalized != null && input.blacklist.any { it.matches(normalized, normalizer) }) {
            return blocked(
                action = prefs.blacklistAction,
                reason = BlockReason.BLACKLIST,
                rule = "Lista manual de bloqueio",
                prefs = prefs
            )
        }

        if (input.isPrivate && prefs.blockPrivateNumbers) {
            return blocked(
                action = prefs.privateAction,
                reason = BlockReason.PRIVATE_NUMBER,
                rule = "Número privado/oculto",
                prefs = prefs
            )
        }

        if (prefs.blockUnknownNumbers && input.contactsAvailable && !input.isSavedContact && !input.isPrivate) {
            return blocked(
                action = prefs.unknownAction,
                reason = BlockReason.UNKNOWN_NOT_CONTACT,
                rule = "Número não salvo nos contatos",
                prefs = prefs
            )
        }

        if (prefs.blockVerificationFailed && input.verificationStatus == VerificationStatus.FAILED) {
            return blocked(
                action = prefs.verificationFailedAction,
                reason = BlockReason.VERIFICATION_FAILED,
                rule = "Falha de verificação da operadora",
                prefs = prefs
            )
        }

        if (prefs.blockPrefixes && normalized != null && prefs.prefixList.any { normalized.startsWith(it) }) {
            return blocked(
                action = prefs.prefixAction,
                reason = BlockReason.PREFIX_RULE,
                rule = "Prefixo configurado",
                prefs = prefs
            )
        }

        if (prefs.blockDigitLength && normalized != null) {
            val digits = normalizer.digitsOnly(normalized).length
            if (digits < prefs.minDigits || digits > prefs.maxDigits) {
                return blocked(
                    action = prefs.digitLengthAction,
                    reason = BlockReason.DIGIT_LENGTH_RULE,
                    rule = "Quantidade de dígitos fora do intervalo",
                    prefs = prefs
                )
            }
        }

        if (prefs.blockOnlyDuringHours && input.localTime.isInsideWindow(prefs.quietHoursStart, prefs.quietHoursEnd)) {
            return blocked(
                action = prefs.timeWindowAction,
                reason = BlockReason.TIME_WINDOW_RULE,
                rule = "Horário definido pelo usuário",
                prefs = prefs
            )
        }

        return CallDecision.allow()
    }

    private fun blocked(
        action: RuleAction,
        reason: BlockReason,
        rule: String,
        prefs: com.personal.shieldcall.domain.model.AppPreferences
    ): CallDecision {
        return CallDecision(
            action = action,
            reason = reason,
            appliedRule = rule,
            skipCallLog = prefs.hideSystemCallLog,
            skipNotification = prefs.hideMissedCallNotification
        )
    }

    private fun ListEntry.matches(number: String, normalizer: PhoneNumberNormalizer): Boolean {
        val entry = normalizer.normalize(value) ?: value.trim()
        return when (type) {
            EntryType.NUMBER -> normalizer.normalize(number) == entry
            EntryType.PREFIX -> number.startsWith(entry)
            EntryType.RANGE -> number.startsWith(entry)
        }
    }

    private fun LocalTime.isInsideWindow(startHour: Int, endHour: Int): Boolean {
        val start = LocalTime.of(startHour.coerceIn(0, 23), 0)
        val end = LocalTime.of(endHour.coerceIn(0, 23), 0)
        return if (start <= end) {
            !isBefore(start) && isBefore(end)
        } else {
            !isBefore(start) || isBefore(end)
        }
    }
}
