package com.personal.shieldcall.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.personal.shieldcall.data.repository.MaintenanceRepository
import com.personal.shieldcall.data.repository.SettingsRepository
import com.personal.shieldcall.device.DeviceInfo
import com.personal.shieldcall.device.DeviceInfoProvider
import com.personal.shieldcall.domain.model.AppPreferences
import com.personal.shieldcall.permissions.PermissionRepository
import com.personal.shieldcall.permissions.PermissionStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

data class SettingsUiState(
    val preferences: AppPreferences = AppPreferences(),
    val permissionStatus: PermissionStatus = PermissionStatus(false, false, false, false, true),
    val deviceInfo: DeviceInfo = DeviceInfo(
        manufacturer = "",
        brand = "",
        model = "",
        device = "",
        product = "",
        marketName = "",
        androidVersion = "",
        sdkInt = 0,
        buildDisplay = "",
        buildId = "",
        securityPatch = "",
        supportedAbis = "",
        miuiOrHyperOsVersion = ""
    ),
    val lastBackup: File? = null,
    val lastMessage: String? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val permissionRepository: PermissionRepository,
    private val maintenanceRepository: MaintenanceRepository,
    deviceInfoProvider: DeviceInfoProvider
) : ViewModel() {
    private val permissions = MutableStateFlow(permissionRepository.status())
    private val deviceInfo = MutableStateFlow(deviceInfoProvider.get())
    private val lastBackup = MutableStateFlow<File?>(null)
    private val lastMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsRepository.preferences,
        permissions,
        deviceInfo,
        lastBackup,
        lastMessage
    ) { prefs, permissionStatus, device, backup, message ->
        SettingsUiState(prefs, permissionStatus, device, backup, message)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    fun refreshPermissions() {
        permissions.value = permissionRepository.status()
    }

    fun setDarkTheme(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setDarkTheme(enabled)
    }

    fun clearDatabase() = viewModelScope.launch {
        maintenanceRepository.clearLocalDatabase()
        lastMessage.value = "Banco local excluido."
    }

    fun createBackup() = viewModelScope.launch {
        lastBackup.value = maintenanceRepository.createLocalBackup()
        lastMessage.value = "Backup local criado."
    }

    fun restoreBackup() = viewModelScope.launch {
        val restored = maintenanceRepository.restoreLatestBackup()
        lastMessage.value = if (restored != null) "Backup restaurado." else "Nenhum backup local encontrado."
    }

    fun seedDemoData() = viewModelScope.launch {
        maintenanceRepository.seedDemoData()
        lastMessage.value = "Dados de teste inseridos."
    }
}
