package com.personal.shieldcall.ui.navigation

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.personal.shieldcall.domain.model.AppPreferences
import com.personal.shieldcall.permissions.PermissionStatus
import com.personal.shieldcall.ui.screens.dashboard.DashboardRoute
import com.personal.shieldcall.ui.screens.history.HistoryRoute
import com.personal.shieldcall.ui.screens.lists.BlacklistRoute
import com.personal.shieldcall.ui.screens.lists.WhitelistRoute
import com.personal.shieldcall.ui.screens.onboarding.OnboardingScreen
import com.personal.shieldcall.ui.screens.rules.RulesRoute
import com.personal.shieldcall.ui.screens.settings.SettingsRoute
import com.personal.shieldcall.ui.screens.sms.SmsRoute

@Composable
fun ShieldCallApp(
    preferences: AppPreferences,
    permissionStatus: PermissionStatus,
    refreshSignal: Int,
    onRequestRole: () -> Unit,
    onRequestPermissions: () -> Unit,
    onFinishOnboarding: () -> Unit
) {
    if (!preferences.onboardingCompleted) {
        OnboardingScreen(
            permissionStatus = permissionStatus,
            onRequestRole = onRequestRole,
            onRequestPermissions = onRequestPermissions,
            onFinish = onFinishOnboarding
        )
        return
    }

    val navController = rememberNavController()
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 760.dp
        if (useRail) {
            Row(Modifier.fillMaxSize()) {
                ShieldNavigationRail(navController = navController)
                ShieldNavHost(
                    navController = navController,
                    modifier = Modifier.weight(1f),
                    onRequestRole = onRequestRole,
                    onRequestPermissions = onRequestPermissions,
                    refreshSignal = refreshSignal
                )
            }
        } else {
            Scaffold(
                bottomBar = { ShieldBottomBar(navController = navController) }
            ) { padding ->
                ShieldNavHost(
                    navController = navController,
                    modifier = Modifier.padding(padding),
                    onRequestRole = onRequestRole,
                    onRequestPermissions = onRequestPermissions,
                    refreshSignal = refreshSignal
                )
            }
        }
    }
}

@Composable
private fun ShieldNavHost(
    navController: androidx.navigation.NavHostController,
    modifier: Modifier,
    onRequestRole: () -> Unit,
    onRequestPermissions: () -> Unit,
    refreshSignal: Int
) {
    NavHost(
        navController = navController,
        startDestination = ShieldRoute.Dashboard.route,
        modifier = modifier.fillMaxSize()
    ) {
        composable(ShieldRoute.Dashboard.route) { DashboardRoute() }
        composable(ShieldRoute.Rules.route) {
            RulesRoute(
                onOpenWhitelist = { navController.navigate(ShieldRoute.Whitelist.route) },
                onOpenBlacklist = { navController.navigate(ShieldRoute.Blacklist.route) }
            )
        }
        composable(ShieldRoute.Whitelist.route) { WhitelistRoute() }
        composable(ShieldRoute.Blacklist.route) { BlacklistRoute() }
        composable(ShieldRoute.Sms.route) { SmsRoute() }
        composable(ShieldRoute.History.route) { HistoryRoute() }
        composable(ShieldRoute.Settings.route) {
            SettingsRoute(
                onRequestRole = onRequestRole,
                onRequestPermissions = onRequestPermissions,
                refreshSignal = refreshSignal
            )
        }
    }
}

@Composable
private fun ShieldBottomBar(navController: androidx.navigation.NavHostController) {
    val entry by navController.currentBackStackEntryAsState()
    val currentDestination = entry?.destination
    NavigationBar {
        ShieldRoute.bottomItems.forEach { item ->
            val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
            NavigationBarItem(
                selected = selected,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = {
                    Text(
                        item.label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            )
        }
    }
}

@Composable
private fun ShieldNavigationRail(navController: androidx.navigation.NavHostController) {
    val entry by navController.currentBackStackEntryAsState()
    val currentDestination = entry?.destination
    NavigationRail {
        ShieldRoute.items.forEach { item ->
            val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
            NavigationRailItem(
                selected = selected,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label) }
            )
        }
    }
}
