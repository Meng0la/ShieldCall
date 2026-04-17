package com.personal.shieldcall.ui.screens.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.personal.shieldcall.domain.model.AppPreferences
import com.personal.shieldcall.domain.model.DashboardStats
import com.personal.shieldcall.ui.components.MetricCard
import com.personal.shieldcall.ui.components.Notice
import com.personal.shieldcall.ui.components.ScreenTitle
import com.personal.shieldcall.ui.components.ToggleRow
import com.personal.shieldcall.ui.theme.ShieldCallTheme

@Composable
fun DashboardRoute(viewModel: DashboardViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    DashboardScreen(
        state = state,
        onProtectionChange = viewModel::setProtection,
        onSmsChange = viewModel::setAutoSms,
        onDarkThemeChange = viewModel::setDarkTheme
    )
}

@Composable
fun DashboardScreen(
    state: DashboardUiState,
    onProtectionChange: (Boolean) -> Unit,
    onSmsChange: (Boolean) -> Unit,
    onDarkThemeChange: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ScreenTitle("Início", "Proteção local contra chamadas indesejadas.")
        Notice(
            if (state.preferences.protectionEnabled) {
                "Proteção ativa. O Android chamará o serviço quando a triagem de chamadas estiver concedida."
            } else {
                "Proteção pausada. Nenhuma regra bloqueará chamadas até você reativar."
            }
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricCard("Bloqueadas hoje", state.stats.blockedToday.toString(), Modifier.weight(1f))
            MetricCard("Na semana", state.stats.blockedThisWeek.toString(), Modifier.weight(1f))
        }
        MetricCard("SMS enviados", state.stats.smsSent.toString(), Modifier.fillMaxWidth())
        ToggleRow(
            title = "Proteção de chamadas",
            subtitle = "Ativa ou pausa todas as regras locais.",
            checked = state.preferences.protectionEnabled,
            onCheckedChange = onProtectionChange
        )
        ToggleRow(
            title = "Resposta automática por SMS",
            subtitle = "Usa envio direto quando permitido ou fallback configurado.",
            checked = state.preferences.autoSmsEnabled,
            onCheckedChange = onSmsChange
        )
        ToggleRow(
            title = "Tema escuro",
            subtitle = "Alterna a interface entre claro e escuro.",
            checked = state.preferences.darkTheme,
            onCheckedChange = onDarkThemeChange
        )
    }
}

@Preview
@Composable
private fun DashboardPreview() {
    ShieldCallTheme(darkTheme = false) {
        DashboardScreen(
            state = DashboardUiState(AppPreferences(), DashboardStats(3, 9, 2)),
            onProtectionChange = {},
            onSmsChange = {},
            onDarkThemeChange = {}
        )
    }
}
