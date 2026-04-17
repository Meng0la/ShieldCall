# ShieldCall

<p align="center">
  <img src="app/src/main/res/drawable/ic_shield_call.png" alt="ShieldCall logo" width="120" />
</p>

<p align="center">
  <strong>Bloqueio inteligente de chamadas no Android, com foco em números desconhecidos, listas locais e resposta automática por SMS.</strong>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-10%2B-brightgreen" alt="Android 10+" />
  <img src="https://img.shields.io/badge/Kotlin-Android-blue" alt="Kotlin" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-UI-orange" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/Status-Em%20desenvolvimento-yellow" alt="Status" />
</p>

---

## Sobre o projeto

**ShieldCall** é um app Android de uso local para **triagem, bloqueio e registro de chamadas recebidas**, construído com a API oficial `CallScreeningService`.

A proposta do projeto é oferecer uma alternativa pessoal e transparente para controle de chamadas, sem depender obrigatoriamente de backend externo ou banco público de reputação.

O app foi desenhado para:

- bloquear números desconhecidos antes do toque, quando o sistema permitir
- separar whitelist, blacklist e regras personalizadas
- registrar eventos localmente
- permitir resposta automática por SMS, com fallback seguro
- funcionar com foco em **uso pessoal, testes reais e controle total das regras**

---

## Principais recursos

### Bloqueio de chamadas
- Bloqueio de números não salvos nos contatos
- Bloqueio de números privados ou ocultos
- Bloqueio por blacklist manual
- Bloqueio por prefixo configurável
- Bloqueio por quantidade mínima ou máxima de dígitos
- Bloqueio por janela de horário
- Ações configuráveis por regra:
  - **Silenciar**
  - **Rejeitar**
  - **Bloquear**

### Gestão de listas
- **Whitelist** para números que nunca devem ser bloqueados
- **Blacklist** para números sempre bloqueados
- Importação manual e expansão futura para contatos/log interno

### Registro local
- Histórico interno das decisões do app
- Motivo do bloqueio
- Regra aplicada
- Ação executada
- Status de envio de SMS
- Base local com Room

### SMS automático
- Template configurável pelo usuário
- Variáveis suportadas:
  - `{numero}`
  - `{data}`
  - `{hora}`
- Proteção anti-loop por janela de tempo
- Fallback seguro quando o envio direto não estiver disponível

### Interface moderna
- Jetpack Compose
- Material 3
- Navegação por telas
- Preferências persistidas com DataStore

---

## Stack utilizada

- **Kotlin**
- **Jetpack Compose**
- **Material 3**
- **MVVM**
- **Navigation Compose**
- **Room**
- **DataStore**
- **Coroutines + Flow**
- **Hilt**

---

## Arquitetura

O projeto segue uma organização em camadas para facilitar manutenção, testes e crescimento:

```text
app/src/main/java/com/personal/shieldcall
├── contacts/       # Consulta e resolução de contatos
├── core/           # DI, utilitários, dispatchers, tempo
├── data/           # Room, DataStore, repositórios
├── domain/         # Modelos e engine de regras
├── logs/           # Expansão futura de auditoria/logs
├── permissions/    # RoleManager e permissões
├── services/       # CallScreeningService e processamento
├── sms/            # Template, envio direto e fallback
└── ui/             # Compose, navegação, telas e viewmodels
