package com.personal.shieldcall.ui.screens.sms

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.personal.shieldcall.domain.model.AppPreferences
import com.personal.shieldcall.domain.model.SmsMode
import com.personal.shieldcall.ui.components.Notice
import com.personal.shieldcall.ui.components.PrimaryButton
import com.personal.shieldcall.ui.components.ScreenTitle
import com.personal.shieldcall.ui.components.ToggleRow
import com.personal.shieldcall.ui.theme.ShieldCallTheme
import java.text.DateFormat
import java.util.Date

@Composable
fun SmsRoute(viewModel: SmsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SmsScreen(
        state = state,
        onEnabled = viewModel::setEnabled,
        onTemplate = viewModel::setTemplate,
        onMode = viewModel::setMode,
        onAntiLoop = viewModel::setAntiLoopHours
    )
}

@Composable
fun SmsScreen(
    state: SmsUiState,
    onEnabled: (Boolean) -> Unit,
    onTemplate: (String) -> Unit,
    onMode: (SmsMode) -> Unit,
    onAntiLoop: (Int) -> Unit
) {
    var draftMessage by rememberSaveable { mutableStateOf(state.preferences.smsTemplate) }
    var lastStoredMessage by rememberSaveable { mutableStateOf(state.preferences.smsTemplate) }

    LaunchedEffect(state.preferences.smsTemplate) {
        if (state.preferences.smsTemplate != lastStoredMessage) {
            lastStoredMessage = state.preferences.smsTemplate
            draftMessage = state.preferences.smsTemplate
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { ScreenTitle("SMS automático", "Resposta local com anti-loop e fallback seguro.") }
        item { Notice("O envio de SMS pode gerar cobrança da operadora. O modo direto exige SEND_SMS e pode ser recusado por política, ROM ou ausência de SIM padrão.") }
        item {
            ToggleRow(
                title = "Ativar resposta automática",
                subtitle = "Nunca envia para contatos, permitidos, números privados ou dentro da janela anti-loop.",
                checked = state.preferences.autoSmsEnabled,
                onCheckedChange = onEnabled
            )
        }
        item {
            OutlinedTextField(
                value = draftMessage,
                onValueChange = { draftMessage = it },
                modifier = Modifier.fillMaxWidth(),
                minLines = 4,
                label = { Text("Mensagem") },
                supportingText = { Text("Variáveis: {numero}, {data}, {hora}") }
            )
            PrimaryButton(
                text = "Salvar mensagem",
                onClick = {
                    lastStoredMessage = draftMessage
                    onTemplate(draftMessage)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )
        }
        item {
            ElevatedCard(shape = MaterialTheme.shapes.medium) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Preview", fontWeight = FontWeight.SemiBold)
                    Text(previewMessage(draftMessage))
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                SmsMode.entries.forEach { mode ->
                    FilterChip(
                        selected = state.preferences.smsMode == mode,
                        onClick = { onMode(mode) },
                        label = { Text(mode.label) }
                    )
                }
            }
        }
        item {
            OutlinedTextField(
                value = state.preferences.antiLoopHours.toString(),
                onValueChange = { it.toIntOrNull()?.let(onAntiLoop) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Anti-loop em horas") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
        }
        item {
            Text("Histórico de SMS", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        }
        if (state.history.isEmpty()) {
            item { Text("Nenhuma tentativa registrada.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        items(state.history, key = { it.id }) { record ->
            ElevatedCard(shape = MaterialTheme.shapes.medium) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(record.phoneNumber, fontWeight = FontWeight.SemiBold)
                    Text(record.status.label, color = MaterialTheme.colorScheme.primary)
                    Text(DateFormat.getDateTimeInstance().format(Date(record.attemptedAtEpochMillis)), style = MaterialTheme.typography.bodySmall)
                    record.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            }
        }
    }
}

@Preview
@Composable
private fun SmsPreview() {
    ShieldCallTheme(false) {
        SmsScreen(
            state = SmsUiState(preferences = AppPreferences(autoSmsEnabled = true), preview = "Olá. Exemplo."),
            onEnabled = {},
            onTemplate = {},
            onMode = {},
            onAntiLoop = {}
        )
    }
}

private fun previewMessage(template: String): String {
    val now = Date()
    return template
        .replace("{numero}", "+55 11 99999-0000")
        .replace("{data}", DateFormat.getDateInstance(DateFormat.SHORT).format(now))
        .replace("{hora}", DateFormat.getTimeInstance(DateFormat.SHORT).format(now))
}
