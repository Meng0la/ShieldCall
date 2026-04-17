package com.personal.shieldcall.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.personal.shieldcall.data.repository.SettingsRepository
import com.personal.shieldcall.domain.model.AppPreferences
import com.personal.shieldcall.permissions.PermissionRepository
import com.personal.shieldcall.permissions.PermissionStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val permissionRepository: PermissionRepository
) : ViewModel() {
    val preferences: StateFlow<AppPreferences> = settingsRepository.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppPreferences())

    private val _permissionStatus = MutableStateFlow(permissionRepository.status())
    val permissionStatus: StateFlow<PermissionStatus> = _permissionStatus

    fun refreshPermissions() {
        _permissionStatus.value = permissionRepository.status()
    }

    fun completeOnboarding() {
        viewModelScope.launch { settingsRepository.setOnboardingCompleted(true) }
    }
}
