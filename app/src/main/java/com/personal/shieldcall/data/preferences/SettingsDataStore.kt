package com.personal.shieldcall.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.personal.shieldcall.domain.model.AppPreferences
import com.personal.shieldcall.domain.model.RuleAction
import com.personal.shieldcall.domain.model.SmsMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settingsDataStore by preferencesDataStore(name = "shieldcall_settings")

@Singleton
class SettingsDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    val preferences: Flow<AppPreferences> = context.settingsDataStore.data.map { prefs ->
        AppPreferences(
            protectionEnabled = prefs[Keys.PROTECTION_ENABLED] ?: true,
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            autoSmsEnabled = prefs[Keys.AUTO_SMS_ENABLED] ?: false,
            smsMode = enumValue(prefs[Keys.SMS_MODE], SmsMode.FALLBACK_COMPOSER),
            smsTemplate = prefs[Keys.SMS_TEMPLATE] ?: AppPreferences.DEFAULT_SMS_TEMPLATE,
            antiLoopHours = prefs[Keys.ANTI_LOOP_HOURS] ?: 24,
            hideMissedCallNotification = prefs[Keys.HIDE_MISSED_NOTIFICATION] ?: true,
            hideSystemCallLog = prefs[Keys.HIDE_SYSTEM_CALL_LOG] ?: false,
            blockUnknownNumbers = prefs[Keys.BLOCK_UNKNOWN] ?: true,
            blockPrivateNumbers = prefs[Keys.BLOCK_PRIVATE] ?: true,
            blockManualBlacklist = prefs[Keys.BLOCK_BLACKLIST] ?: true,
            blockVerificationFailed = prefs[Keys.BLOCK_VERIFICATION_FAILED] ?: true,
            blockPrefixes = prefs[Keys.BLOCK_PREFIXES] ?: false,
            blockedPrefixes = prefs[Keys.BLOCKED_PREFIXES] ?: "",
            blockDigitLength = prefs[Keys.BLOCK_DIGIT_LENGTH] ?: false,
            minDigits = prefs[Keys.MIN_DIGITS] ?: 8,
            maxDigits = prefs[Keys.MAX_DIGITS] ?: 15,
            blockOnlyDuringHours = prefs[Keys.BLOCK_ONLY_DURING_HOURS] ?: false,
            quietHoursStart = prefs[Keys.QUIET_HOURS_START] ?: 22,
            quietHoursEnd = prefs[Keys.QUIET_HOURS_END] ?: 7,
            unknownAction = enumValue(prefs[Keys.UNKNOWN_ACTION], RuleAction.REJECT),
            privateAction = enumValue(prefs[Keys.PRIVATE_ACTION], RuleAction.REJECT),
            blacklistAction = enumValue(prefs[Keys.BLACKLIST_ACTION], RuleAction.BLOCK),
            verificationFailedAction = enumValue(prefs[Keys.VERIFICATION_FAILED_ACTION], RuleAction.REJECT),
            prefixAction = enumValue(prefs[Keys.PREFIX_ACTION], RuleAction.REJECT),
            digitLengthAction = enumValue(prefs[Keys.DIGIT_LENGTH_ACTION], RuleAction.REJECT),
            timeWindowAction = enumValue(prefs[Keys.TIME_WINDOW_ACTION], RuleAction.SILENCE),
            darkTheme = prefs[Keys.DARK_THEME] ?: false
        )
    }

    suspend fun setProtectionEnabled(enabled: Boolean) = put(Keys.PROTECTION_ENABLED, enabled)
    suspend fun setOnboardingCompleted(completed: Boolean) = put(Keys.ONBOARDING_COMPLETED, completed)
    suspend fun setAutoSmsEnabled(enabled: Boolean) = put(Keys.AUTO_SMS_ENABLED, enabled)
    suspend fun setSmsMode(mode: SmsMode) = put(Keys.SMS_MODE, mode.name)
    suspend fun setSmsTemplate(template: String) = put(Keys.SMS_TEMPLATE, template)
    suspend fun setAntiLoopHours(hours: Int) = put(Keys.ANTI_LOOP_HOURS, hours.coerceIn(1, 720))
    suspend fun setHideMissedNotification(enabled: Boolean) = put(Keys.HIDE_MISSED_NOTIFICATION, enabled)
    suspend fun setHideSystemCallLog(enabled: Boolean) = put(Keys.HIDE_SYSTEM_CALL_LOG, enabled)
    suspend fun setDarkTheme(enabled: Boolean) = put(Keys.DARK_THEME, enabled)
    suspend fun setBlockUnknown(enabled: Boolean) = put(Keys.BLOCK_UNKNOWN, enabled)
    suspend fun setBlockPrivate(enabled: Boolean) = put(Keys.BLOCK_PRIVATE, enabled)
    suspend fun setBlockBlacklist(enabled: Boolean) = put(Keys.BLOCK_BLACKLIST, enabled)
    suspend fun setBlockVerificationFailed(enabled: Boolean) = put(Keys.BLOCK_VERIFICATION_FAILED, enabled)
    suspend fun setBlockPrefixes(enabled: Boolean) = put(Keys.BLOCK_PREFIXES, enabled)
    suspend fun setBlockedPrefixes(value: String) = put(Keys.BLOCKED_PREFIXES, value)
    suspend fun setBlockDigitLength(enabled: Boolean) = put(Keys.BLOCK_DIGIT_LENGTH, enabled)
    suspend fun setDigitBounds(min: Int, max: Int) {
        context.settingsDataStore.edit {
            it[Keys.MIN_DIGITS] = min.coerceIn(1, 30)
            it[Keys.MAX_DIGITS] = max.coerceIn(1, 30)
        }
    }
    suspend fun setBlockOnlyDuringHours(enabled: Boolean) = put(Keys.BLOCK_ONLY_DURING_HOURS, enabled)
    suspend fun setQuietHours(start: Int, end: Int) {
        context.settingsDataStore.edit {
            it[Keys.QUIET_HOURS_START] = start.coerceIn(0, 23)
            it[Keys.QUIET_HOURS_END] = end.coerceIn(0, 23)
        }
    }

    suspend fun setAction(rule: String, action: RuleAction) {
        val key = when (rule) {
            "unknown" -> Keys.UNKNOWN_ACTION
            "private" -> Keys.PRIVATE_ACTION
            "blacklist" -> Keys.BLACKLIST_ACTION
            "verification" -> Keys.VERIFICATION_FAILED_ACTION
            "prefix" -> Keys.PREFIX_ACTION
            "digits" -> Keys.DIGIT_LENGTH_ACTION
            "time" -> Keys.TIME_WINDOW_ACTION
            else -> return
        }
        put(key, action.name)
    }

    private suspend fun <T> put(key: androidx.datastore.preferences.core.Preferences.Key<T>, value: T) {
        context.settingsDataStore.edit { it[key] = value }
    }

    private inline fun <reified T : Enum<T>> enumValue(value: String?, fallback: T): T {
        return runCatching { enumValueOf<T>(value.orEmpty()) }.getOrDefault(fallback)
    }

    private object Keys {
        val PROTECTION_ENABLED = booleanPreferencesKey("protection_enabled")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val AUTO_SMS_ENABLED = booleanPreferencesKey("auto_sms_enabled")
        val SMS_MODE = stringPreferencesKey("sms_mode")
        val SMS_TEMPLATE = stringPreferencesKey("sms_template")
        val ANTI_LOOP_HOURS = intPreferencesKey("anti_loop_hours")
        val HIDE_MISSED_NOTIFICATION = booleanPreferencesKey("hide_missed_notification")
        val HIDE_SYSTEM_CALL_LOG = booleanPreferencesKey("hide_system_call_log")
        val BLOCK_UNKNOWN = booleanPreferencesKey("block_unknown")
        val BLOCK_PRIVATE = booleanPreferencesKey("block_private")
        val BLOCK_BLACKLIST = booleanPreferencesKey("block_blacklist")
        val BLOCK_VERIFICATION_FAILED = booleanPreferencesKey("block_verification_failed")
        val BLOCK_PREFIXES = booleanPreferencesKey("block_prefixes")
        val BLOCKED_PREFIXES = stringPreferencesKey("blocked_prefixes")
        val BLOCK_DIGIT_LENGTH = booleanPreferencesKey("block_digit_length")
        val MIN_DIGITS = intPreferencesKey("min_digits")
        val MAX_DIGITS = intPreferencesKey("max_digits")
        val BLOCK_ONLY_DURING_HOURS = booleanPreferencesKey("block_only_during_hours")
        val QUIET_HOURS_START = intPreferencesKey("quiet_hours_start")
        val QUIET_HOURS_END = intPreferencesKey("quiet_hours_end")
        val UNKNOWN_ACTION = stringPreferencesKey("unknown_action")
        val PRIVATE_ACTION = stringPreferencesKey("private_action")
        val BLACKLIST_ACTION = stringPreferencesKey("blacklist_action")
        val VERIFICATION_FAILED_ACTION = stringPreferencesKey("verification_failed_action")
        val PREFIX_ACTION = stringPreferencesKey("prefix_action")
        val DIGIT_LENGTH_ACTION = stringPreferencesKey("digit_length_action")
        val TIME_WINDOW_ACTION = stringPreferencesKey("time_window_action")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
    }
}
