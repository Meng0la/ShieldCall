package com.personal.shieldcall.domain.model

enum class SmsStatus(val label: String) {
    NOT_APPLICABLE("Não aplicável"),
    SKIPPED_CONTACT("Ignorado: contato"),
    SKIPPED_WHITELIST("Ignorado: whitelist"),
    SKIPPED_PRIVATE("Ignorado: sem número"),
    SKIPPED_ANTI_LOOP("Ignorado: anti-loop"),
    SENT("Enviado"),
    FALLBACK_READY("Composer preparado"),
    DISABLED("Desativado"),
    FAILED("Falhou")
}
