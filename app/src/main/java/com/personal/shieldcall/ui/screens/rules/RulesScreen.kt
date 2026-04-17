package com.personal.shieldcall.ui.screens.rules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.personal.shieldcall.domain.model.AppPreferences
import com.personal.shieldcall.ui.components.ActionSelector
import com.personal.shieldcall.ui.components.Notice
import com.personal.shieldcall.ui.components.ScreenTitle
import com.personal.shieldcall.ui.components.ToggleRow
import com.personal.shieldcall.ui.theme.ShieldCallTheme

@Composable
fun RulesRoute(
    onOpenWhitelist: () -> Unit = {},
    onOpenBlacklist: () -> Unit = {},
    viewModel: RulesViewModel = hiltViewModel()
) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    RulesScreen(
        prefs = prefs,
        onBlockUnknown = viewModel::setBlockUnknown,
        onBlockPrivate = viewModel::setBlockPrivate,
        onBlockBlacklist = viewModel::setBlockBlacklist,
        onBlockVerification = viewModel::setBlockVerification,
        onBlockPrefixes = viewModel::setBlockPrefixes,
        onPrefixesChange = viewModel::setPrefixes,
        onBlockDigits = viewModel::setBlockDigits,
        onDigitMinChange = { viewModel.setDigitBounds(it, prefs.maxDigits) },
        onDigitMaxChange = { viewModel.setDigitBounds(prefs.minDigits, it) },
        onBlockTime = viewModel::setBlockTime,
        onStartHourChange = { viewModel.setQuietHours(it, prefs.quietHoursEnd) },
        onEndHourChange = { viewModel.setQuietHours(prefs.quietHoursStart, it) },
        onAction = viewModel::setAction,
        onOpenWhitelist = onOpenWhitelist,
        onOpenBlacklist = onOpenBlacklist
    )
}

@Composable
fun RulesScreen(
    prefs: AppPreferences,
    onBlockUnknown: (Boolean) -> Unit,
    onBlockPrivate: (Boolean) -> Unit,
    onBlockBlacklist: (Boolean) -> Unit,
    onBlockVerification: (Boolean) -> Unit,
    onBlockPrefixes: (Boolean) -> Unit,
    onPrefixesChange: (String) -> Unit,
    onBlockDigits: (Boolean) -> Unit,
    onDigitMinChange: (Int) -> Unit,
    onDigitMaxChange: (Int) -> Unit,
    onBlockTime: (Boolean) -> Unit,
    onStartHourChange: (Int) -> Unit,
    onEndHourChange: (Int) -> Unit,
    onAction: (String, com.personal.shieldcall.domain.model.RuleAction) -> Unit,
    onOpenWhitelist: () -> Unit,
    onOpenBlacklist: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ScreenTitle("Regras", "Prioridade: permitidos, bloqueados, privado, não salvo, verificação, prefixo e dígitos.")
        Notice("Se o acesso aos contatos não for concedido, a regra de número não salvo não consegue diferenciar contatos e o serviço permite por segurança.")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = onOpenWhitelist, modifier = Modifier.weight(1f), shape = MaterialTheme.shapes.small) {
                Text("Permitidos")
            }
            OutlinedButton(onClick = onOpenBlacklist, modifier = Modifier.weight(1f), shape = MaterialTheme.shapes.small) {
                Text("Bloqueados")
            }
        }
        RuleBlock("Números não salvos", prefs.blockUnknownNumbers, onBlockUnknown) {
            ActionSelector(prefs.unknownAction, { onAction("unknown", it) })
        }
        RuleBlock("Números privados/ocultos", prefs.blockPrivateNumbers, onBlockPrivate) {
            ActionSelector(prefs.privateAction, { onAction("private", it) })
        }
        RuleBlock("Lista manual de bloqueio", prefs.blockManualBlacklist, onBlockBlacklist) {
            ActionSelector(prefs.blacklistAction, { onAction("blacklist", it) })
        }
        RuleBlock("Falha de verificação da operadora", prefs.blockVerificationFailed, onBlockVerification) {
            ActionSelector(prefs.verificationFailedAction, { onAction("verification", it) })
        }
        RuleBlock("Bloquear por prefixo", prefs.blockPrefixes, onBlockPrefixes) {
            OutlinedTextField(
                value = prefs.blockedPrefixes,
                onValueChange = onPrefixesChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Prefixos separados por vírgula") }
            )
            Spacer(Modifier.height(8.dp))
            ActionSelector(prefs.prefixAction, { onAction("prefix", it) })
        }
        RuleBlock("Quantidade mínima/máxima de dígitos", prefs.blockDigitLength, onBlockDigits) {
            OutlinedTextField(
                value = prefs.minDigits.toString(),
                onValueChange = { it.toIntOrNull()?.let(onDigitMinChange) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Mínimo de dígitos") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = prefs.maxDigits.toString(),
                onValueChange = { it.toIntOrNull()?.let(onDigitMaxChange) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Máximo de dígitos") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Spacer(Modifier.height(8.dp))
            ActionSelector(prefs.digitLengthAction, { onAction("digits", it) })
        }
        RuleBlock("Apenas em horários definidos", prefs.blockOnlyDuringHours, onBlockTime) {
            OutlinedTextField(
                value = prefs.quietHoursStart.toString(),
                onValueChange = { it.toIntOrNull()?.let(onStartHourChange) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Hora inicial: 0 a 23") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = prefs.quietHoursEnd.toString(),
                onValueChange = { it.toIntOrNull()?.let(onEndHourChange) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Hora final: 0 a 23") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Spacer(Modifier.height(8.dp))
            ActionSelector(prefs.timeWindowAction, { onAction("time", it) })
        }
    }
}

@Composable
private fun RuleBlock(
    title: String,
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    content: @Composable () -> Unit
) {
    Column(Modifier.fillMaxWidth()) {
        ToggleRow(title = title, subtitle = "Escolha se a regra participa da decisão.", checked = enabled, onCheckedChange = onEnabledChange)
        if (enabled) {
            Spacer(Modifier.height(8.dp))
            Text("Ação da regra", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            content()
        }
    }
}

@Preview
@Composable
private fun RulesPreview() {
    ShieldCallTheme(false) {
        RulesScreen(
            prefs = AppPreferences(),
            onBlockUnknown = {},
            onBlockPrivate = {},
            onBlockBlacklist = {},
            onBlockVerification = {},
            onBlockPrefixes = {},
            onPrefixesChange = {},
            onBlockDigits = {},
            onDigitMinChange = {},
            onDigitMaxChange = {},
            onBlockTime = {},
            onStartHourChange = {},
            onEndHourChange = {},
            onAction = { _, _ -> },
            onOpenWhitelist = {},
            onOpenBlacklist = {}
        )
    }
}
