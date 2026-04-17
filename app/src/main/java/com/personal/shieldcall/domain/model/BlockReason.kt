package com.personal.shieldcall.domain.model

enum class BlockReason(val label: String) {
    NONE("Permitida"),
    WHITELISTED("Lista de permitidos"),
    BLACKLIST("Lista de bloqueio"),
    PRIVATE_NUMBER("Número privado/oculto"),
    UNKNOWN_NOT_CONTACT("Número não salvo"),
    VERIFICATION_FAILED("Falha de verificação"),
    PREFIX_RULE("Prefixo bloqueado"),
    DIGIT_LENGTH_RULE("Quantidade de dígitos"),
    TIME_WINDOW_RULE("Horário restrito")
}
