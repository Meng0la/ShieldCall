package com.personal.shieldcall.ui.screens.lists

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.personal.shieldcall.domain.model.EntryType
import com.personal.shieldcall.domain.model.ListEntry
import com.personal.shieldcall.ui.components.Notice
import com.personal.shieldcall.ui.components.PrimaryButton
import com.personal.shieldcall.ui.components.ScreenTitle
import com.personal.shieldcall.ui.theme.ShieldCallTheme

@Composable
fun WhitelistRoute(viewModel: ListsViewModel = hiltViewModel()) {
    val entries by viewModel.whitelist.collectAsStateWithLifecycle()
    ListEditorScreen(
        title = "Permitidos",
        subtitle = "Números, prefixos e intervalos que nunca devem ser bloqueados.",
        entries = entries,
        importLabel = "Importar contatos",
        onImport = viewModel::importContactsToWhitelist,
        onAdd = viewModel::addWhitelist,
        onDelete = viewModel::deleteWhitelist,
        whitelist = true
    )
}

@Composable
fun BlacklistRoute(viewModel: ListsViewModel = hiltViewModel()) {
    val entries by viewModel.blacklist.collectAsStateWithLifecycle()
    ListEditorScreen(
        title = "Bloqueados",
        subtitle = "Números e prefixos bloqueados com prioridade alta.",
        entries = entries,
        importLabel = "Importar do histórico",
        onImport = viewModel::importBlockedLogToBlacklist,
        onAdd = { value, type, note, _ -> viewModel.addBlacklist(value, type, note) },
        onDelete = viewModel::deleteBlacklist,
        whitelist = false
    )
}

@Composable
private fun ListEditorScreen(
    title: String,
    subtitle: String,
    entries: List<ListEntry>,
    importLabel: String,
    onImport: () -> Unit,
    onAdd: (String, EntryType, String, Boolean) -> Unit,
    onDelete: (Long) -> Unit,
    whitelist: Boolean
) {
    var value by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    var type by rememberSaveable { mutableStateOf(EntryType.NUMBER) }
    var neverBlock by rememberSaveable { mutableStateOf(true) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ScreenTitle(title, subtitle)
        }
        item {
            Notice(if (whitelist) "A lista de permitidos sempre vence a lista de bloqueio e as regras automáticas." else "A lista de bloqueio vence regras de número não salvo e verificação.")
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = value, onValueChange = { value = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Número, prefixo ou intervalo") })
                OutlinedTextField(value = note, onValueChange = { note = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Nota") })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EntryType.entries.forEach { entryType ->
                        FilterChip(
                            selected = type == entryType,
                            onClick = { type = entryType },
                            label = { Text(entryType.name.lowercase()) }
                        )
                    }
                }
                if (whitelist) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Nunca bloquear")
                        Switch(checked = neverBlock, onCheckedChange = { neverBlock = it })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    PrimaryButton(
                        text = "Adicionar",
                        onClick = {
                            onAdd(value, type, note, neverBlock)
                            value = ""
                            note = ""
                        },
                        modifier = Modifier.weight(1f)
                    )
                    PrimaryButton(importLabel, onImport, Modifier.weight(1f))
                }
            }
        }
        if (entries.isEmpty()) {
            item {
                Text("Nenhuma entrada cadastrada.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        items(entries, key = { it.id }) { entry ->
            ElevatedCard(shape = MaterialTheme.shapes.medium) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(entry.value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("${entry.type.name.lowercase()}  ${entry.note}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = { onDelete(entry.id) }) { Text("Remover") }
                }
            }
        }
    }
}

@Preview
@Composable
private fun ListPreview() {
    ShieldCallTheme(false) {
        ListEditorScreen(
            title = "Permitidos",
            subtitle = "Números liberados.",
            entries = listOf(ListEntry(1, "+5511999990000", EntryType.NUMBER, "Família", true)),
            importLabel = "Importar contatos",
            onImport = {},
            onAdd = { _, _, _, _ -> },
            onDelete = {},
            whitelist = true
        )
    }
}
