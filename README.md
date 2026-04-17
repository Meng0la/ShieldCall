# ShieldCall

ShieldCall e um projeto Android pessoal para triagem e bloqueio local de chamadas, sem backend obrigatorio. Ele usa `CallScreeningService` para decidir chamadas recebidas antes do toque quando o usuario concede a role oficial de triagem.

## Stack

- Kotlin
- Jetpack Compose + Material 3
- MVVM + Navigation Compose
- Room para historico/listas locais
- DataStore Preferences para toggles e regras globais
- Coroutines + Flow
- Hilt
- Android 10+ (`minSdk 29`)
- `compileSdk 37` e `targetSdk 37`
- AGP 9.1.1, Gradle 9.3.1, Compose BOM 2026.03.01

## O que e viavel

- Bloquear ou rejeitar chamadas recebidas usando a API oficial `CallScreeningService`.
- Solicitar a role `RoleManager.ROLE_CALL_SCREENING`.
- Consultar contatos com `READ_CONTACTS` para diferenciar numero salvo de numero desconhecido.
- Bloquear por whitelist, blacklist, numero privado, numero nao salvo, verificacao da operadora, prefixo, quantidade de digitos e horario.
- Pedir ao Android para ocultar notificacao de chamada perdida e entrada no historico do sistema com `setSkipNotification()` e `setSkipCallLog()`.
- Registrar tudo em Room, independente do historico do discador.
- Enviar SMS direto quando `SEND_SMS`, SIM/ROM e politica local permitirem.
- Criar fallback seguro por notificacao com intent `smsto:` e mensagem preenchida para revisao manual.

## Limites reais do Android

- A triagem so funciona se o usuario conceder a role de Call Screening. Sem role, o servico nao recebe chamadas.
- O Android exige resposta em ate 5 segundos. O app permite a chamada por seguranca se a avaliacao falhar ou passar do timeout.
- `setSkipNotification()` e `setSkipCallLog()` sao pedidos ao sistema; fabricantes/ROMs podem se comportar de forma diferente.
- Caixa postal e encaminhamento dependem da operadora, nao do app.
- `SEND_SMS` e sensivel. Em distribuicao pela Play Store, permissoes de SMS/call log sofrem restricoes de politica e geralmente exigem que o app seja handler padrao ou se encaixe em excecao. Para uso pessoal/debug, o app isola envio direto e oferece fallback.
- Android pode bloquear abertura de Activity em segundo plano. Por isso o fallback principal cria uma notificacao tocavel com o composer de SMS.
- Sem `READ_CONTACTS`, o app nao consegue provar que um numero esta salvo. A regra "numero nao salvo" permite por seguranca quando contatos estao indisponiveis.

Referencias oficiais:

- CallScreeningService: https://developer.android.com/reference/android/telecom/CallScreeningService
- Telecom call screening: https://developer.android.com/develop/connectivity/telecom#screen-calls
- Default handlers e permissoes sensiveis: https://developer.android.com/guide/topics/permissions/default-handlers
- SmsManager: https://developer.android.com/reference/android/telephony/SmsManager
- AGP 9.1.1: https://developer.android.com/build/releases/gradle-plugin
- Compose releases: https://developer.android.com/jetpack/androidx/releases/compose

## Arquitetura

```text
app/src/main/java/com/personal/shieldcall
  contacts/      Consulta de contatos.
  core/          DI, dispatchers, tempo.
  data/          Room, DataStore e repositorios.
  domain/        Modelos puros e RuleEngine.
  logs/          Reservado para expansao de logs.
  permissions/   RoleManager e permissoes.
  services/      CallScreeningService e processamento.
  sms/           Template, envio direto e fallback.
  ui/            Compose, MVVM, Navigation.
```

## Engine de regras

Prioridade implementada:

1. Whitelist permite.
2. Blacklist bloqueia.
3. Numero privado/oculto.
4. Numero nao salvo em contatos, quando contatos estao disponiveis.
5. Falha de verificacao da operadora.
6. Prefixo configurado.
7. Quantidade minima/maxima de digitos.
8. Janela de horario.
9. Permitir.

Cada regra pode usar `SILENCE`, `REJECT` ou `BLOCK`. `ALLOW` e reservado para fluxo interno e whitelist.

## SMS automatico

Variaveis no template:

- `{numero}`
- `{data}`
- `{hora}`

Protecoes:

- Chave geral de ativacao.
- Anti-loop por numero, padrao 24 horas.
- Nao envia para contatos salvos, whitelist, numeros privados ou numeros dentro da janela anti-loop.
- Modo direto tenta `SmsManager` apenas quando `SEND_SMS` e telephony messaging estao disponiveis.
- Se o modo direto falhar, o app cria fallback por notificacao com composer de SMS preenchido.

## Rodar localmente

Requisitos:

- Android Studio estavel atual.
- JDK 17 ou superior.
- Android SDK Platform compativel com `compileSdk 37`.
- SDK Build Tools 36.0.0 ou superior.

Com Android Studio:

1. Abra a pasta do projeto.
2. Aguarde o Gradle Sync.
3. Instale SDKs sugeridos pelo IDE.
4. Rode `app` em um dispositivo fisico. Emulador nao testa chamadas reais de operadora com a mesma fidelidade.

Por linha de comando:

```bash
./gradlew test
./gradlew assembleDebug
./gradlew connectedDebugAndroidTest
```

No Windows:

```powershell
.\gradlew.bat test
.\gradlew.bat assembleDebug
.\gradlew.bat connectedDebugAndroidTest
```

## Passo a passo no Redmi 12

1. Ative opcoes de desenvolvedor: Configuracoes > Sobre o telefone > toque varias vezes em Versao MIUI/HyperOS.
2. Ative Depuracao USB.
3. Conecte via USB e aceite a chave RSA.
4. No Android Studio, selecione o Redmi 12 e rode `app`.
5. Abra ShieldCall.
6. Na primeira tela, toque em "Ativar triagem de chamadas" e escolha ShieldCall como app de triagem/identificador de chamadas.
7. Conceda Contatos para a regra de numeros nao salvos.
8. Conceda Notificacoes se quiser fallback de SMS por notificacao.
9. Conceda SMS apenas se quiser testar envio direto. Mantenha fallback para uso mais seguro.
10. Em Xiaomi/Redmi, confira tambem:
    - Configuracoes > Apps > Gerenciar apps > ShieldCall > Permissoes.
    - Configuracoes > Apps > Apps padrao > Identificador de chamadas e spam, quando disponivel.
    - Bateria > ShieldCall > sem restricao, se a ROM estiver interrompendo servicos.
11. Teste com outro aparelho ligando de um numero fora dos contatos.
12. Consulte Dashboard e Historico dentro do app.

## Build debug e instalacao

```powershell
.\gradlew.bat assembleDebug
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

## Assinar APK depois

Crie uma keystore fora do repositorio:

```bash
keytool -genkeypair -v -keystore shieldcall-release.jks -alias shieldcall -keyalg RSA -keysize 4096 -validity 10000
```

Adicione credenciais via `local.properties` ou variaveis de ambiente e configure um bloco `signingConfigs` no `app/build.gradle.kts`. Nao versionar `.jks`, senhas ou `local.properties`.

## Testes

- `RuleEngineTest`: cobre prioridade de whitelist/blacklist, privado, contatos indisponiveis e verificacao.
- `DatabaseInstrumentedTest`: valida Room em banco em memoria.

## Dados locais

Na tela Configuracoes:

- "Criar backup local" grava JSON em `Android/data/com.personal.shieldcall/files/backups`.
- "Restaurar backup local" le o arquivo padrao `shieldcall_backup.json`.
- "Inserir dados de teste" cria entradas de whitelist, blacklist, historico e SMS.
- "Excluir banco local" limpa Room.

## Decisoes de API

- `CallScreeningService`: unico caminho oficial para bloquear antes do toque sem root, Accessibility ou hacks.
- `RoleManager`: garante consentimento explicito do usuario para a role de triagem.
- `Room`: historico e listas locais com consultas Flow.
- `DataStore`: preferencias atomicas, reativas e mais seguras que SharedPreferences.
- `Compose`: UI declarativa moderna e compatibilidade com Navigation Compose.
- `Hilt`: injecao consistente em Activity, ViewModels e Service.
- `SmsManager`: usado somente no modulo isolado de envio direto; fallback via intent `smsto:` reduz risco quando Android/politica impedem envio automatico.
