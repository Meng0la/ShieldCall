package com.personal.shieldcall.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.personal.shieldcall.permissions.PermissionStatus
import com.personal.shieldcall.ui.components.Notice
import com.personal.shieldcall.ui.components.PrimaryButton
import com.personal.shieldcall.ui.components.ScreenTitle
import com.personal.shieldcall.ui.components.ToggleRow
import com.personal.shieldcall.ui.theme.ShieldCallTheme

@Composable
fun SettingsRoute(
    onRequestRole: () -> Unit,
    onRequestPermissions: () -> Unit,
    refreshSignal: Int,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(refreshSignal) { viewModel.refreshPermissions() }
    SettingsScreen(
        state = state,
        onRequestRole = onRequestRole,
        onRequestPermissions = onRequestPermissions,
        onDarkTheme = viewModel::setDarkTheme,
        onClearDb = viewModel::clearDatabase,
        onBackup = viewModel::createBackup,
        onRestore = viewModel::restoreBackup,
        onSeed = viewModel::seedDemoData
    )
}

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onRequestRole: () -> Unit,
    onRequestPermissions: () -> Unit,
    onDarkTheme: (Boolean) -> Unit,
    onClearDb: () -> Unit,
    onBackup: () -> Unit,
    onRestore: () -> Unit,
    onSeed: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ScreenTitle("Configurações", "Permissões, privacidade e manutenção local.")
        PermissionLine("Role de triagem", state.permissionStatus.callScreeningRoleHeld)
        PermissionLine("Contatos", state.permissionStatus.contactsGranted)
        PermissionLine("Envio direto de SMS", state.permissionStatus.smsGranted)
        PermissionLine("Notificações", state.permissionStatus.notificationsGranted)
        OutlinedButton(onClick = onRequestRole, modifier = Modifier.fillMaxWidth()) {
            Text(if (state.permissionStatus.callScreeningRoleHeld) "Revalidar role de triagem" else "Solicitar role de triagem")
        }
        OutlinedButton(onClick = onRequestPermissions, modifier = Modifier.fillMaxWidth()) {
            Text("Solicitar permissões necessárias")
        }
        ToggleRow(
            title = "Tema escuro",
            subtitle = "A interface permanece em português do Brasil.",
            checked = state.preferences.darkTheme,
            onCheckedChange = onDarkTheme
        )
        PrimaryButton("Criar backup local", onBackup, Modifier.fillMaxWidth())
        PrimaryButton("Restaurar backup local", onRestore, Modifier.fillMaxWidth())
        state.lastBackup?.let { Text("Backup: ${it.absolutePath}", style = MaterialTheme.typography.bodySmall) }
        PrimaryButton("Inserir dados de teste", onSeed, Modifier.fillMaxWidth())
        PrimaryButton("Excluir banco local", onClearDb, Modifier.fillMaxWidth())
        state.lastMessage?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
        Notice("Privacidade: regras, histórico, listas e SMS ficam no aparelho. Não há backend obrigatório.")
        Notice("Limites técnicos: fabricantes podem ignorar a ocultação de notificação/histórico, operadoras podem redirecionar para caixa postal, e o Android pode bloquear atividades iniciadas em segundo plano.")
        Text("Aparelho", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        ElevatedCard(shape = MaterialTheme.shapes.medium) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoLine("Fabricante", state.deviceInfo.manufacturer)
                InfoLine("Marca", state.deviceInfo.brand)
                InfoLine("Nome comercial", state.deviceInfo.marketName)
                InfoLine("Modelo", state.deviceInfo.model)
                InfoLine("Dispositivo", state.deviceInfo.device)
                InfoLine("Produto", state.deviceInfo.product)
                InfoLine("Android", "${state.deviceInfo.androidVersion} (SDK ${state.deviceInfo.sdkInt})")
                InfoLine("MIUI/HyperOS", state.deviceInfo.miuiOrHyperOsVersion)
                InfoLine("Compilação", state.deviceInfo.buildDisplay)
                InfoLine("ID da build", state.deviceInfo.buildId)
                InfoLine("Patch de segurança", state.deviceInfo.securityPatch)
                InfoLine("Arquiteturas", state.deviceInfo.supportedAbis)
            }
        }
        Text("Sobre", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text("ShieldCall 0.1.0. Desenvolvido por Gabriel Mengue.")
        Text("Projeto pessoal com CallScreeningService, Room, DataStore, Hilt e Compose.")
    }
}

@Composable
private fun PermissionLine(label: String, granted: Boolean) {
    Text(
        text = "$label: ${if (granted) "ativo" else "pendente"}",
        color = if (granted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
    )
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End,
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp),
            maxLines = 2
        )
    }
}

@Preview
@Composable
private fun SettingsPreview() {
    ShieldCallTheme(false) {
        SettingsScreen(
            state = SettingsUiState(permissionStatus = PermissionStatus(true, true, true, false, true)),
            onRequestRole = {},
            onRequestPermissions = {},
            onDarkTheme = {},
            onClearDb = {},
            onBackup = {},
            onRestore = {},
            onSeed = {}
        )
    }
}
