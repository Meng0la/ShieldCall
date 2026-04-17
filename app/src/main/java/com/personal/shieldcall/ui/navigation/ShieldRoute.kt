package com.personal.shieldcall.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.ui.graphics.vector.ImageVector

sealed class ShieldRoute(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    data object Dashboard : ShieldRoute("dashboard", "Início", Icons.Default.Dashboard)
    data object Rules : ShieldRoute("rules", "Regras", Icons.Default.Security)
    data object Whitelist : ShieldRoute("whitelist", "Permitidos", Icons.Default.VerifiedUser)
    data object Blacklist : ShieldRoute("blacklist", "Bloqueados", Icons.Default.Block)
    data object Sms : ShieldRoute("sms", "SMS", Icons.Default.Sms)
    data object History : ShieldRoute("history", "Histórico", Icons.Default.History)
    data object Settings : ShieldRoute("settings", "Ajustes", Icons.Default.Settings)

    companion object {
        val items = listOf(Dashboard, Rules, Whitelist, Blacklist, Sms, History, Settings)
        val bottomItems = listOf(Dashboard, Rules, Sms, History, Settings)
    }
}
