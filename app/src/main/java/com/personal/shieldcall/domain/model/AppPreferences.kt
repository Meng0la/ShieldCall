package com.personal.shieldcall.domain.model

data class AppPreferences(
    val protectionEnabled: Boolean = true,
    val onboardingCompleted: Boolean = false,
    val autoSmsEnabled: Boolean = false,
    val smsMode: SmsMode = SmsMode.FALLBACK_COMPOSER,
    val smsTemplate: String = DEFAULT_SMS_TEMPLATE,
    val antiLoopHours: Int = 24,
    val hideMissedCallNotification: Boolean = true,
    val hideSystemCallLog: Boolean = false,
    val blockUnknownNumbers: Boolean = true,
    val blockPrivateNumbers: Boolean = true,
    val blockManualBlacklist: Boolean = true,
    val blockVerificationFailed: Boolean = true,
    val blockPrefixes: Boolean = false,
    val blockedPrefixes: String = "",
    val blockDigitLength: Boolean = false,
    val minDigits: Int = 8,
    val maxDigits: Int = 15,
    val blockOnlyDuringHours: Boolean = false,
    val quietHoursStart: Int = 22,
    val quietHoursEnd: Int = 7,
    val unknownAction: RuleAction = RuleAction.REJECT,
    val privateAction: RuleAction = RuleAction.REJECT,
    val blacklistAction: RuleAction = RuleAction.BLOCK,
    val verificationFailedAction: RuleAction = RuleAction.REJECT,
    val prefixAction: RuleAction = RuleAction.REJECT,
    val digitLengthAction: RuleAction = RuleAction.REJECT,
    val timeWindowAction: RuleAction = RuleAction.SILENCE,
    val darkTheme: Boolean = false
) {
    val prefixList: List<String>
        get() = blockedPrefixes
            .split(",", "\n", ";")
            .map { it.trim() }
            .filter { it.isNotEmpty() }

    companion object {
        const val DEFAULT_SMS_TEMPLATE =
            "Olá. No momento não recebo chamadas de números não salvos. Envie WhatsApp ou SMS informando o assunto."
    }
}
