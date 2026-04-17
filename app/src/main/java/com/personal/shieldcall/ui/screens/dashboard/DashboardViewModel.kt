package com.personal.shieldcall.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.personal.shieldcall.data.repository.BlockedCallRepository
import com.personal.shieldcall.data.repository.SettingsRepository
import com.personal.shieldcall.domain.model.AppPreferences
import com.personal.shieldcall.domain.model.DashboardStats
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardUiState(
    val preferences: AppPreferences = AppPreferences(),
    val stats: DashboardStats = DashboardStats()
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    blockedCallRepository: BlockedCallRepository
) : ViewModel() {
    val uiState: StateFlow<DashboardUiState> = combine(
        settingsRepository.preferences,
        blockedCallRepository.observeDashboardStats()
    ) { prefs, stats ->
        DashboardUiState(prefs, stats)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState())

    fun setProtection(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setProtectionEnabled(enabled) }
    }

    fun setAutoSms(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setAutoSmsEnabled(enabled) }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setDarkTheme(enabled) }
    }
}
