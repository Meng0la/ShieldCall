package com.personal.shieldcall.core.time

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TimeProvider @Inject constructor() {
    fun nowMillis(): Long = System.currentTimeMillis()

    fun todayStartMillis(): Long = LocalDate.now()
        .atStartOfDay(ZoneId.systemDefault())
        .toInstant()
        .toEpochMilli()

    fun weekStartMillis(): Long = Instant.now()
        .minusSeconds(7L * 24L * 60L * 60L)
        .toEpochMilli()
}
