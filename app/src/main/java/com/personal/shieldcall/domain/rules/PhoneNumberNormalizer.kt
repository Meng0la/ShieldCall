package com.personal.shieldcall.domain.rules

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PhoneNumberNormalizer @Inject constructor() {
    fun normalize(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        val keepPlus = raw.trim().startsWith("+")
        val digits = raw.filter { it.isDigit() }
        if (digits.isBlank()) return null
        return if (keepPlus) "+$digits" else digits
    }

    fun digitsOnly(raw: String?): String = normalize(raw).orEmpty().filter { it.isDigit() }
}
