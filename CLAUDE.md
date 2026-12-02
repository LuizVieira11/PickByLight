# Pick by Light (WMS)

App **Kotlin Multiplatform + Compose Multiplatform** (pacote `com.uniso.wms.pickbylight`): Android (NFC read-only, Paho MQTT QoS 1, DataStore) e Web/Wasm. Controla estantes com ESP32 + LEDs via MQTT.
Módulos Gradle: `:app:androidApp`, `:app:shared`, `:app:webApp`, `:core`. Lógica em `app/shared/src/commonMain`.
Firmware ESP32: `esp32/esp32.ino` (v1, MQTT 3.1.1 via ESP-MQTT, config em RAM restaurada pelo app). Credenciais em `esp32/secrets.h` (ignorado; modelo em `secrets.example.h`). Placa ESP-WROOM-32 na COM5 (CH340); LEDs de bancada em GPIO13/26/27 (CH02/CH11/CH12). Notebook/broker em 192.168.1.6.
Fonte da verdade: `especificacao/ESPECIFICACAO.md` (contratos legados), `especificacao/MQTT5_E_ESP32.md` (feature de gerenciamento de ESPs) e `DESIGN.md` (sistema visual). Regras de ambiente do Gemini/Antigravity em `GEMINI.md`. Memória do projeto em `memoria/INDICE.md`.

## Papéis: Claude Code + Gemini/Antigravity
- Os dois implementam. Quando o usuário pedir, eu escrevo o prompt para o Antigravity (Plan primeiro, depois Act) e avalio o relatório dele com evidência. Essa dinâmica vale até o usuário dizer o contrário.
- Ao implementar: fonte da verdade acima, testes = spec (não mudo expectativa de teste sem aprovação), anti-alucinação (API só depois de conferir na fonte), ciclo de verificação com no máx. 3 tentativas antes de parar e relatar.
- Git: commit só com pedido do usuário e com tudo verde; nunca push, stash, reset ou checkout.
- Não rodar Gradle enquanto o Antigravity estiver rodando Gradle; sempre `--console=plain`.
- Número de teste de qualquer agente só vale pela contagem do XML (script abaixo).
- `tools/` é meu; o Antigravity não mexe. Simulador `tools/esp_sim.py` (Python + paho-mqtt,
  broker Mosquitto 2.1.2 no Docker, container `dreamy_williams`, `localhost:1883`, config em
  `c:\dev\mosquitto`). A cada etapa que mude comportamento testável no app, atualizo o simulador
  se preciso e entrego o roteiro de teste manual com ele. Testo o simulador antes de entregar,
  com um esp_id diferente do usado pelo usuário, e limpo os retidos depois.

## Formato ao avaliar relatório do Antigravity
1. Veredito curto. 2. Problemas com evidência (`arquivo:linha`, saída de comando).
3. Mensagem para o Antigravity em bloco de código. 4. O que o usuário deve conferir/rodar.

## Verificação por tipo de mudança
- commonMain: testes + `:app:shared:compileKotlinWasmJs`
- androidMain: testes + `:app:androidApp:assembleDebug`
- tudo: os três. Sempre `.\gradlew.bat ... --console=plain` (JDK 21 Zulu).

Contagem pelo XML (PowerShell):
```powershell
$s = Get-ChildItem app\shared\build\test-results -Recurse -Filter 'TEST-*.xml' | ForEach-Object { ([xml](Get-Content $_.FullName -Raw)).testsuite }
function soma($c) { ($s | ForEach-Object { [int]$_.$c } | Measure-Object -Sum).Sum }
"classes: $($s.Count) | tests: $(soma 'tests') | failures: $(soma 'failures') | errors: $(soma 'errors') | skipped: $(soma 'skipped')"
```

## Comandos (Windows, sempre `gradlew.bat`, nunca `-q`, sempre `--console=plain`)
- Testes (obrigatório após mudança de lógica): `gradlew.bat :app:shared:testAndroidHostTest --rerun-tasks --console=plain`
- APK debug: `gradlew.bat :app:androidApp:assembleDebug --console=plain`
- Web/Wasm: `gradlew.bat :app:webApp:wasmJsBrowserDevelopmentRun`
- Daemon travado: `gradlew.bat --stop`
- ESP32 (core esp32 3.3.0, ArduinoJson 7.4.2): `& "C:\Program Files\Arduino IDE\resources\app\lib\backend\resources\arduino-cli.exe" compile --fqbn esp32:esp32:esp32 esp32 --warnings all` (gravar: `upload -p COM5`, com o Monitor Serial fechado). O único warning esperado é do core (`esp32-hal-touch.c`).

## Navegação de código, Graphify primeiro
- **Graphify 0.9.113** instalado. O grafo fica em `graphify-out/graph.json`. Atualize com `graphify update .` depois de mudanças grandes.
- Antes de abrir arquivos ou fazer grep amplo, consulte o grafo pelo CLI: `graphify query`, `graphify explain "Símbolo"`, `graphify path "A" "B"`. Para "quem chama", use `explain` e confirme com Grep.
- Em bug, veja vizinhos do símbolo antes de editar. Leia o arquivo inteiro só depois que o grafo apontar onde.
- Cliente MQTT: `data/mqtt/MqttService.kt` (interface), `PahoMqttServiceImpl.kt` (Android), `FakeMqttService.kt` (testes).

## Fluxo Superpowers
brainstorming → writing-plans (`SPEC.md`) → executing-plans → test-driven-development → verification-before-completion (rodar os testes reais antes de dizer que terminou) → requesting-code-review.
Em bugs: systematic-debugging antes de corrigir. Decisão com tradeoff real: llm-council.

## Estilo de mudança
- **ponytail 5.3.3** instalado (plugin no Claude Code). Nível `full` por padrão: `/ponytail lite|full|ultra`. Use `ultra` ao questionar escopo no planejamento. Também: `ponytail-review` (revisar mudança), `ponytail-audit` (auditar repo), `ponytail-debt`, `ponytail-gain`, `ponytail-help`.
- Nunca cortar: validação de entrada MQTT/NFC, tratamento de erro que evita perda de dados, segurança, calibração do hardware.
- Pureza KMP: nada de `android.*`/`java.*` em `commonMain`. Use `expect/actual` ou providers.
- Preservar testes e comentários existentes.

## Economia de tokens: RTK + context-mode (regras de convivência)
Os dois atuam só no Claude Code, com papéis diferentes:
- **RTK 1.2.1** (hook `rtk hook claude`, matcher `Bash|Read`): reescreve comandos para `rtk <cmd>` e filtra a saída na origem.
- **context-mode 2.2.1** (hooks + MCP): desvia Read grande (>16 KB), WebFetch e curl para o sandbox e troca saídas acima de 4 KB por trechos indexados (`ctx_search`).

**R1, RTK em comando conhecido:** `git`, `gradlew.bat`, `ls`, testes. Não prefixar `rtk` à mão no Claude Code; o hook faz isso.
**R2, context-mode para o resto:** Read grande, WebFetch, logs, JSON, saída de tamanho desconhecida e análise (contar, filtrar), com `ctx_execute` imprimindo só a resposta.
**R3, sem empilhar:** dentro de `ctx_execute` não use `rtk`.
**R4, falha vence economia:** se a saída vier vazia, truncada ou contradizer o exit code, repita com `rtk bypass <cmd>` ou via `ctx_execute` antes de concluir.
**R5, dono da saída:** se os dois tocarem a mesma saída, vale o context-mode, que age por último (PostToolUse).
Suposição não verificada: o RTK agora também intercepta `Read`, e o context-mode também. A interação entre os dois hooks não está documentada. Se um Read for negado ou vier estranho, siga a instrução do context-mode (`ctx_execute` com `file`). Valide com `rtk gain` e `ctx_stats`.
- Skills são sob demanda: ler o `SKILL.md` só quando o gatilho bater.

## Subagentes
- Executar planos inline (`executing-plans`). Subagentes só se eu pedir.

## Segurança
- Skill `cc-safety-net` instalada. Não confirmei hook ativo para ela em `settings.json`.
- Nada de `push --force`, `reset --hard` ou apagar arquivos sem eu pedir. Não fazer commit sem pedido.
- Nunca copiar chaves, tokens ou segredos para arquivos do repositório.
