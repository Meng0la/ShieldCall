package com.personal.shieldcall.ui.screens.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.personal.shieldcall.domain.model.BlockReason
import com.personal.shieldcall.domain.model.BlockedCallRecord
import com.personal.shieldcall.domain.model.RuleAction
import com.personal.shieldcall.domain.model.SmsStatus
import com.personal.shieldcall.ui.components.PrimaryButton
import com.personal.shieldcall.ui.components.ScreenTitle
import com.personal.shieldcall.ui.theme.ShieldCallTheme
import java.text.DateFormat
import java.util.Date

@Composable
fun HistoryRoute(viewModel: HistoryViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HistoryScreen(
        state = state,
        onQuery = viewModel::setQuery,
        onReason = viewModel::setReason,
        onExport = viewModel::exportCsv
    )
}

@Composable
fun HistoryScreen(
    state: HistoryUiState,
    onQuery: (String) -> Unit,
    onReason: (BlockReason?) -> Unit,
    onExport: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { ScreenTitle("Histórico", "Eventos salvos apenas no banco local do app.") }
        item {
            OutlinedTextField(
                value = state.query,
                onValueChange = onQuery,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Buscar por numero") }
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                FilterChip(selected = state.reason == null, onClick = { onReason(null) }, label = { Text("Todos") })
                listOf(BlockReason.BLACKLIST, BlockReason.UNKNOWN_NOT_CONTACT, BlockReason.PRIVATE_NUMBER, BlockReason.VERIFICATION_FAILED).forEach { reason ->
                    FilterChip(selected = state.reason == reason, onClick = { onReason(reason) }, label = { Text(reason.label) })
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                PrimaryButton("Exportar CSV", onExport, Modifier.fillMaxWidth())
                state.lastExport?.let { Text("Arquivo: ${it.absolutePath}", style = MaterialTheme.typography.bodySmall) }
            }
        }
        if (state.records.isEmpty()) {
            item { Text("Nenhum evento encontrado.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        items(state.records, key = { it.id }) { record ->
            ElevatedCard(shape = MaterialTheme.shapes.medium) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(record.phoneNumber ?: "Número oculto", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("${record.reason.label} - ${record.action.label}", color = MaterialTheme.colorScheme.primary)
                    Text(record.appliedRule, style = MaterialTheme.typography.bodyMedium)
                    Text("SMS: ${record.smsStatus.label}", style = MaterialTheme.typography.bodyMedium)
                    Text(DateFormat.getDateTimeInstance().format(Date(record.occurredAtEpochMillis)), style = MaterialTheme.typography.bodySmall)
                    record.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            }
        }
    }
}

@Preview
@Composable
private fun HistoryPreview() {
    ShieldCallTheme(false) {
        HistoryScreen(
            HistoryUiState(
                records = listOf(
                    BlockedCallRecord(1, "+5511999990000", "+5511999990000", System.currentTimeMillis(), BlockReason.BLACKLIST, "Lista manual de bloqueio", RuleAction.BLOCK, SmsStatus.DISABLED, null)
                )
            ),
            onQuery = {},
            onReason = {},
            onExport = {}
        )
    }
}
