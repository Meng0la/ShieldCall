package com.personal.shieldcall.domain.model

data class CallDecision(
    val action: RuleAction,
    val reason: BlockReason,
    val appliedRule: String,
    val skipCallLog: Boolean,
    val skipNotification: Boolean
) {
    val shouldAllow: Boolean = action == RuleAction.ALLOW || reason == BlockReason.WHITELISTED

    companion object {
        fun allow(rule: String = "Sem regra de bloqueio") = CallDecision(
            action = RuleAction.ALLOW,
            reason = BlockReason.NONE,
            appliedRule = rule,
            skipCallLog = false,
            skipNotification = false
        )
    }
}
