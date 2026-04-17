package com.personal.shieldcall.domain.model

enum class RuleAction(val label: String) {
    ALLOW("Permitir"),
    SILENCE("Silenciar"),
    REJECT("Rejeitar"),
    BLOCK("Bloquear")
}
