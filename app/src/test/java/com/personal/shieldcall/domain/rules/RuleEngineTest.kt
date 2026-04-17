package com.personal.shieldcall.domain.rules

import com.personal.shieldcall.domain.model.AppPreferences
import com.personal.shieldcall.domain.model.BlockReason
import com.personal.shieldcall.domain.model.CallEvaluationInput
import com.personal.shieldcall.domain.model.EntryType
import com.personal.shieldcall.domain.model.ListEntry
import com.personal.shieldcall.domain.model.RuleAction
import com.personal.shieldcall.domain.model.VerificationStatus
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalTime

class RuleEngineTest {
    private val normalizer = PhoneNumberNormalizer()
    private val engine = RuleEngine(normalizer)

    @Test
    fun whitelistAllowsBeforeBlacklist() {
        val decision = engine.evaluate(
            input(
                number = "+5511999990000",
                whitelist = listOf(ListEntry(value = "+5511999990000", type = EntryType.NUMBER)),
                blacklist = listOf(ListEntry(value = "+5511999990000", type = EntryType.NUMBER))
            )
        )

        assertEquals(RuleAction.ALLOW, decision.action)
        assertEquals(BlockReason.WHITELISTED, decision.reason)
    }

    @Test
    fun blacklistBlocksBeforeUnknownContactRule() {
        val decision = engine.evaluate(
            input(
                number = "+551140040000",
                blacklist = listOf(ListEntry(value = "+55114004", type = EntryType.PREFIX))
            )
        )

        assertEquals(RuleAction.BLOCK, decision.action)
        assertEquals(BlockReason.BLACKLIST, decision.reason)
    }

    @Test
    fun privateNumberUsesPrivateRule() {
        val decision = engine.evaluate(input(number = null, private = true))

        assertEquals(RuleAction.REJECT, decision.action)
        assertEquals(BlockReason.PRIVATE_NUMBER, decision.reason)
    }

    @Test
    fun unknownRuleRequiresContactsAvailable() {
        val decision = engine.evaluate(input(number = "+5511888880000", contactsAvailable = false))

        assertEquals(RuleAction.ALLOW, decision.action)
    }

    @Test
    fun failedVerificationBlocksWhenEnabled() {
        val decision = engine.evaluate(
            input(
                number = "+5511888880000",
                isSavedContact = true,
                verificationStatus = VerificationStatus.FAILED
            )
        )

        assertEquals(BlockReason.VERIFICATION_FAILED, decision.reason)
    }

    private fun input(
        number: String?,
        private: Boolean = false,
        isSavedContact: Boolean = false,
        contactsAvailable: Boolean = true,
        verificationStatus: VerificationStatus = VerificationStatus.NOT_VERIFIED,
        whitelist: List<ListEntry> = emptyList(),
        blacklist: List<ListEntry> = emptyList(),
        prefs: AppPreferences = AppPreferences()
    ) = CallEvaluationInput(
        phoneNumber = number,
        normalizedNumber = normalizer.normalize(number),
        isIncoming = true,
        isPrivate = private,
        isSavedContact = isSavedContact,
        contactsAvailable = contactsAvailable,
        verificationStatus = verificationStatus,
        preferences = prefs,
        whitelist = whitelist,
        blacklist = blacklist,
        localTime = LocalTime.NOON
    )
}
