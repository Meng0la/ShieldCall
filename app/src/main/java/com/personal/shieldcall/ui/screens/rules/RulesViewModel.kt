package com.personal.shieldcall.ui.screens.rules

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.personal.shieldcall.data.repository.SettingsRepository
import com.personal.shieldcall.domain.model.AppPreferences
import com.personal.shieldcall.domain.model.RuleAction
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RulesViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {
    val preferences: StateFlow<AppPreferences> = settingsRepository.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppPreferences())

    fun setBlockUnknown(enabled: Boolean) = launch { settingsRepository.setBlockUnknown(enabled) }
    fun setBlockPrivate(enabled: Boolean) = launch { settingsRepository.setBlockPrivate(enabled) }
    fun setBlockBlacklist(enabled: Boolean) = launch { settingsRepository.setBlockBlacklist(enabled) }
    fun setBlockVerification(enabled: Boolean) = launch { settingsRepository.setBlockVerificationFailed(enabled) }
    fun setBlockPrefixes(enabled: Boolean) = launch { settingsRepository.setBlockPrefixes(enabled) }
    fun setPrefixes(value: String) = launch { settingsRepository.setBlockedPrefixes(value) }
    fun setBlockDigits(enabled: Boolean) = launch { settingsRepository.setBlockDigitLength(enabled) }
    fun setDigitBounds(min: Int, max: Int) = launch { settingsRepository.setDigitBounds(min, max) }
    fun setBlockTime(enabled: Boolean) = launch { settingsRepository.setBlockOnlyDuringHours(enabled) }
    fun setQuietHours(start: Int, end: Int) = launch { settingsRepository.setQuietHours(start, end) }
    fun setAction(rule: String, action: RuleAction) = launch { settingsRepository.setAction(rule, action) }

    private fun launch(block: suspend () -> Unit) {
        viewModelScope.launch { block() }
    }
}
