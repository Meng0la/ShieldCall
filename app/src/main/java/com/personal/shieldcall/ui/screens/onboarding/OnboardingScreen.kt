package com.personal.shieldcall.ui.screens.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.personal.shieldcall.permissions.PermissionStatus
import com.personal.shieldcall.ui.components.Notice
import com.personal.shieldcall.ui.components.PrimaryButton
import com.personal.shieldcall.ui.components.ScreenTitle
import com.personal.shieldcall.ui.theme.ShieldCallTheme

@Composable
fun OnboardingScreen(
    permissionStatus: PermissionStatus,
    onRequestRole: () -> Unit,
    onRequestPermissions: () -> Unit,
    onFinish: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        ScreenTitle(
            title = "ShieldCall",
            subtitle = "Bloqueio local de chamadas com regras transparentes e histórico privado no aparelho."
        )
        Notice("O app usa a role oficial de triagem de chamadas. Sem essa role, o Android não entrega chamadas para bloqueio antes do toque.")
        Text(
            "O que ele faz",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Text("Bloqueia chamadas recebidas por regras locais, consulta seus contatos quando permitido e registra o evento no banco do app.")
        Text(
            "Limites reais",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Text("Caixa postal depende da operadora. Fabricantes e ROMs podem alterar notificações, histórico do discador e envio de SMS.")
        Notice("SMS pode gerar cobrança da operadora. O envio direto exige permissão SEND_SMS e pode ser bloqueado por política ou ROM; o fallback prepara uma mensagem para revisão manual.")
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = onRequestRole,
            modifier = Modifier.fillMaxWidth(),
            enabled = permissionStatus.callScreeningRoleAvailable
        ) {
            Text(if (permissionStatus.callScreeningRoleHeld) "Role de triagem ativa" else "Ativar triagem de chamadas")
        }
        OutlinedButton(onClick = onRequestPermissions, modifier = Modifier.fillMaxWidth()) {
            Text("Conceder permissões contextuais")
        }
        PrimaryButton("Entrar no app", onFinish, Modifier.fillMaxWidth())
    }
}

@Preview
@Composable
private fun OnboardingPreview() {
    ShieldCallTheme(darkTheme = false) {
        OnboardingScreen(
            permissionStatus = PermissionStatus(false, true, false, false, true),
            onRequestRole = {},
            onRequestPermissions = {},
            onFinish = {}
        )
    }
}
