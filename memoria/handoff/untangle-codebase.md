# Refactor "untangle-codebase" (iniciado 2026-12-03)

**Pedido:** refactor completo (skill `untangle-codebase`) + Comments + Tests. O usuário pediu cautela com os testes: "não quero ter mais bugs".
**Base (HEAD `66b004f`):** 296 testes/0 falhas (37 classes, XML); Wasm, assembleDebug e firmware compilam.
**Regras:** sem commit sem permissão; sem checkout/reset/stash; um conserto por vez com as 3 verificações; testes só na última fase, remoção só com prova por mutação e cobertura equivalente nomeada.
**Fase atual:** fase Tests concluída (usuário liberou remoção com prova em 2026-12-03). Ficam: testes do Fake (Paho não executa o Fake), cenários de homologação, fracionamento 12un, Transport v3. Falta: 2ª revisão; firmware na bancada; merge só com pedido.
**Respostas do usuário (2026-12-03):** remover Room e ajustar a spec; commit por passo verde no branch, sem push; firmware ENTRA no refactor (usuário grava e testa na bancada); aprovar a lista de testes antes de remover/reescrever.
**Firmware (conserto C8, por último antes dos testes):** serialização/parse repetidos, `g_ledOn`, wrappers; comportamento no fio não muda. Compilar a cada passo.

Caminhos abaixo relativos a `app/shared/src/commonMain/kotlin/com/uniso/wms/pickbylight/` (abrev. nomes de arquivo).

## Consertos (na ordem de execução) e problemas que resolvem

### C1. Remover o que não tem motivo para existir
- `androidMain/.../data/local/room/` nunca instanciado, sem KSP (depende do usuário).
- `Greeting`, `getPlatform`/`interface Platform`, módulo `:core`, libs e plugins sem uso no TOML.
- `ConfigLockProvider.setLock`, `MqttServiceProvider.setMqttService`, `WmsRepositoryProvider.setRepository`, `savedBrokerUrlFlow`.
- SeparacaoViewModel: `iniciarColetaComRetiradas`+`ItemRetirada`, `totalItensParaColeta`, `posicaoOrigemId`; `alocarTarefasSeparacao` (só teste).
- CatalogoViewModel: `moverItem` de 3 args, `setApenasAbaixoMinimo`; estados `Error` nunca construídos (Catálogo, Endereços).
- `SeparacaoScreen.formatEndereco`, `Screen.title`, `windowSize` do Dashboard, `ui/state/UiState.kt` (teste junto, na fase Tests).
- Transport: `returnCode`/`serverKeepAlive`/`maxPacketSize`/`receiveMaximum`, `userProperties` não lidos; `onPublishConfigGet`.
- `testarLed` do Paho: dois ramos iguais após o ACK.

### C2. Leitura NFC tem um caminho só (o fluxo)
- Recebimento processa 2x a leitura do simulador (coletor + `onTagSelected`): pode lançar entrada dupla no modo guiado.
- Quatro contratos diferentes de `onTagSelected`; Catálogo dá feedback em dobro e decide tag na tela.
- Normalização de UID em 4 pontos, vinda de objeto de plataforma.

### C3. Endereço e hardware descritos em um lugar
- 8 formatadores de endereço divergentes (Recebimento mostra estante diferente no cabeçalho e na lista).
- Tripla de LED ids copiada 5x; "Testar LED" com `"EST_A"` fixo (EnderecosScreen ~958); Dashboard com IDs do seed fixos.
- Bloco apagar LED + liberar lock duplicado (timeout x voltar).

### C4. Armazenamento explícito
- `BrokerUrlDataStore` guarda 4 domínios e depende de `init` antes de `getRepository()` (tags podem ser sobrescritas pelo seed).
- Loader de inventário que falha semeia vazio e o próximo save apaga o disco.
- Ciclos `data.settings` <-> `data.mqtt` (`MqttProtocolMode`) e `data.esp` <-> `data.mqtt`.
- Reset muda memória antes de gravar; busca de tag ignora falha de leitura.
- Mesmo arquivo e mesmas chaves do DataStore (não perder dados instalados).

### C5. Regras MQTT escritas uma vez
- Fake repete validações, classificação de PUBACK (4 cópias), `requireEspId`, `toResult`, constantes; já divergiu (esquecerEsp, testarLed).
- Timeouts 5000 literais ignorando `EspManagementTimings`; "PING"/"TESTE_LED" literais.

### C6. Telas só desenham; estado e regra no ViewModel (testes de caracterização antes)
- Máquina de vínculo NFC dentro de EnderecosScreen; quantidades da Separação em `remember`.
- Telas leem repositório em paralelo ao VM; Dashboard/Histórico sem VM; ping duplicado.
- VM da Separação recebe 4-5 listas da tela.
- `AppSettings.modoDebugNfc` lido/escrito direto na tela.

### C7. Blocos de UI repetidos viram componente
- Modal "tag não cadastrada" (2x), anel NFC + botões (3x), seletor de item (2x), `ErrorRow` (2x), rótulo de protocolo (2x), status MQTT (3x).
- Arquivos de 1100-1400 linhas: separar diálogos e seções por arquivo na mesma pasta (mecânico).

## Casos especiais que ficam
Backoff e retry MQTT, catch de teardown, janela de discovery, ACK de 5 s, fallback v5->3.1.1, debounce NFC 2 s, `UNDISPATCHED` da Separação, `NonCancellable` do vínculo, validação de entrada, guardas de perda de dados, Web sem persistência (ADR-6).

## Fora do refactor (relatar ao usuário)
- Web usa `FakeMqttService`: LED e ping "dão certo" sem hardware.
- Dois formulários de item com regras diferentes (categoria "Geral", mínimo 5 no rápido).
- Observação vazia: "Recebimento Múltiplo Guiado" x null. Retry esgotado descarta comando sem aviso.
- Firmware x simulador: `CONFIG_INVALID` com códigos diferentes, ordem de validação do config/set, simulador não apaga LED por `duracao_ms`.
- Firmware: duplicações internas e `g_ledOn` nunca lido.
