package com.personal.shieldcall.ui.screens.sms

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.personal.shieldcall.data.repository.SettingsRepository
import com.personal.shieldcall.data.repository.SmsHistoryRepository
import com.personal.shieldcall.domain.model.AppPreferences
import com.personal.shieldcall.domain.model.SmsHistoryRecord
import com.personal.shieldcall.domain.model.SmsMode
import com.personal.shieldcall.sms.SmsTemplateRenderer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SmsUiState(
    val preferences: AppPreferences = AppPreferences(),
    val history: List<SmsHistoryRecord> = emptyList(),
    val preview: String = ""
)

@HiltViewModel
class SmsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    smsHistoryRepository: SmsHistoryRepository,
    private val renderer: SmsTemplateRenderer
) : ViewModel() {
    val uiState: StateFlow<SmsUiState> = combine(
        settingsRepository.preferences,
        smsHistoryRepository.observeAll()
    ) { prefs, history ->
        SmsUiState(
            preferences = prefs,
            history = history,
            preview = renderer.render(prefs.smsTemplate, "+55 11 99999-0000")
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SmsUiState())

    fun setEnabled(enabled: Boolean) = launch { settingsRepository.setAutoSmsEnabled(enabled) }
    fun setTemplate(template: String) = launch { settingsRepository.setSmsTemplate(template) }
    fun setMode(mode: SmsMode) = launch { settingsRepository.setSmsMode(mode) }
    fun setAntiLoopHours(hours: Int) = launch { settingsRepository.setAntiLoopHours(hours) }

    private fun launch(block: suspend () -> Unit) {
        viewModelScope.launch { block() }
    }
}
