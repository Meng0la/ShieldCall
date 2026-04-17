package com.personal.shieldcall

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.personal.shieldcall.permissions.PermissionRepository
import com.personal.shieldcall.ui.MainViewModel
import com.personal.shieldcall.ui.navigation.ShieldCallApp
import com.personal.shieldcall.ui.theme.ShieldCallTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var permissionRepository: PermissionRepository

    private val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val preferences by mainViewModel.preferences.collectAsStateWithLifecycle()
            val permissionStatus by mainViewModel.permissionStatus.collectAsStateWithLifecycle()
            var refreshSignal by remember { mutableIntStateOf(0) }

            val roleLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.StartActivityForResult()
            ) {
                mainViewModel.refreshPermissions()
                refreshSignal++
            }

            val permissionLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestMultiplePermissions()
            ) {
                mainViewModel.refreshPermissions()
                refreshSignal++
            }

            ShieldCallTheme(darkTheme = preferences.darkTheme) {
                ShieldCallApp(
                    preferences = preferences,
                    permissionStatus = permissionStatus,
                    refreshSignal = refreshSignal,
                    onRequestRole = {
                        permissionRepository.createCallScreeningRoleIntent()?.let(roleLauncher::launch)
                    },
                    onRequestPermissions = {
                        permissionLauncher.launch(requiredPermissions())
                    },
                    onFinishOnboarding = mainViewModel::completeOnboarding
                )
            }
        }
    }

    private fun requiredPermissions(): Array<String> {
        val permissions = mutableListOf(
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.SEND_SMS
        )
        if (Build.VERSION.SDK_INT >= 33) {
            permissions += Manifest.permission.POST_NOTIFICATIONS
        }
        return permissions.toTypedArray()
    }
}
