# Armadilhas

- **Teste de backoff não avança:** `advanceUntilIdle()` não avança `backgroundScope`. Use `this` (TestScope), como em `PahoMqttServiceTransportTest.kt:226`.
- **Platform declaration clash** com `var callbacks` num fake de teste: renomear (virou `registeredCallbacks`).
- **Cline sem fim de comando / erro 9009:** a captura do terminal corta a saída, e `gradlew.bat` sem `.\` dá 9009. Use o padrão desacoplado de `convencoes.md`.
- **Cline para sozinho:** repete a mesma espera de log, e o detector de repetição interrompe na 5ª chamada idêntica (W1, 2026-11-23). O build tinha passado; confira o log antes de rodar de novo.
- **PowerShell `-f`** quebra com as chaves de JSON: monte a string por concatenação.
- **Status v1 de 14 canais tem ~940 B**, acima do limite de 512 B: o limite virou 2048 (`c12aa1b`).
- **Wasm levou 6 min:** a sincronização do Gradle do VS Code rodava junto e o build abriu um daemon frio. Sozinho leva ~1m46s.
- **`IrLinkageError` no Wasm** (`LocalViewModelStoreOwner`): navigation-compose 2.8.0-alpha10 contra lifecycle 2.11. Corrigido com 2.10.0 e `arguments?.read { getStringOrNull(...) }` (`970a041`).
- **COM5 ocupada:** o Monitor Serial aberto impede gravar. Feche-o antes do `upload`.
- **`arduino-cli monitor` com saída redirecionada vem vazio:** leia a serial por .NET `System.IO.Ports.SerialPort`, com pulso RTS para resetar.
- **PNG do adb corrompido** quando passa por `>` do PowerShell. O hook do RTK bloqueia Read de PNG grande: gere uma prévia JPEG reduzida.
- **ESP do simulador (`esp-a1b2c3`) ONLINE no app:** o simulador foi fechado sem `x` e deixou retidos no broker.
- **Simulador acusando falso erro:** `CH09` existe com 14 canais (use `CH15` para canal inválido); limpe os retidos no início; o wildcard MQTT no check era inválido.
- **Android usava `InMemoryWmsRepository`** (`WmsRepositoryProvider.android.kt`); o código Room, que nunca esteve ativo, foi removido em 2026-12-03 (ADR-5 em `MQTT5_E_ESP32.md` é histórico). Só tags NFC (DataStore `wms_tags_nfc_json`) e inventário de ESPs persistem; estantes, posições, itens e estoque voltam ao seed a cada boot.
- **`showSnackbar` suspende até o snackbar sumir:** fechar o diálogo antes, ou lançar o snackbar em outro `launch`.
- **`collectLatest` cancela trabalho no meio:** não use em leitura NFC que grava (vínculo pela metade).
- **`LaunchedEffect(Unit)` no `App` roda de novo a cada recriação da Activity** (rotação): efeito de uma vez por processo vai para um object (`MqttAutoConexao`).
