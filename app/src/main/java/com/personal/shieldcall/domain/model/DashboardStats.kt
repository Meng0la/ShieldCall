package com.personal.shieldcall.domain.model

data class DashboardStats(
    val blockedToday: Int = 0,
    val blockedThisWeek: Int = 0,
    val smsSent: Int = 0
)
