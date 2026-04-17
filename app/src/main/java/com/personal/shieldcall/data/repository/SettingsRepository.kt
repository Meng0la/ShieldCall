package com.personal.shieldcall.data.repository

import com.personal.shieldcall.data.preferences.SettingsDataStore
import com.personal.shieldcall.domain.model.AppPreferences
import com.personal.shieldcall.domain.model.RuleAction
import com.personal.shieldcall.domain.model.SmsMode
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepository @Inject constructor(
    private val dataStore: SettingsDataStore
) {
    val preferences: Flow<AppPreferences> = dataStore.preferences

    suspend fun setProtectionEnabled(enabled: Boolean) = dataStore.setProtectionEnabled(enabled)
    suspend fun setOnboardingCompleted(completed: Boolean) = dataStore.setOnboardingCompleted(completed)
    suspend fun setAutoSmsEnabled(enabled: Boolean) = dataStore.setAutoSmsEnabled(enabled)
    suspend fun setSmsMode(mode: SmsMode) = dataStore.setSmsMode(mode)
    suspend fun setSmsTemplate(template: String) = dataStore.setSmsTemplate(template)
    suspend fun setAntiLoopHours(hours: Int) = dataStore.setAntiLoopHours(hours)
    suspend fun setHideMissedNotification(enabled: Boolean) = dataStore.setHideMissedNotification(enabled)
    suspend fun setHideSystemCallLog(enabled: Boolean) = dataStore.setHideSystemCallLog(enabled)
    suspend fun setDarkTheme(enabled: Boolean) = dataStore.setDarkTheme(enabled)
    suspend fun setBlockUnknown(enabled: Boolean) = dataStore.setBlockUnknown(enabled)
    suspend fun setBlockPrivate(enabled: Boolean) = dataStore.setBlockPrivate(enabled)
    suspend fun setBlockBlacklist(enabled: Boolean) = dataStore.setBlockBlacklist(enabled)
    suspend fun setBlockVerificationFailed(enabled: Boolean) = dataStore.setBlockVerificationFailed(enabled)
    suspend fun setBlockPrefixes(enabled: Boolean) = dataStore.setBlockPrefixes(enabled)
    suspend fun setBlockedPrefixes(value: String) = dataStore.setBlockedPrefixes(value)
    suspend fun setBlockDigitLength(enabled: Boolean) = dataStore.setBlockDigitLength(enabled)
    suspend fun setDigitBounds(min: Int, max: Int) = dataStore.setDigitBounds(min, max)
    suspend fun setBlockOnlyDuringHours(enabled: Boolean) = dataStore.setBlockOnlyDuringHours(enabled)
    suspend fun setQuietHours(start: Int, end: Int) = dataStore.setQuietHours(start, end)
    suspend fun setAction(rule: String, action: RuleAction) = dataStore.setAction(rule, action)
}
