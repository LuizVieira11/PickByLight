# Memória do projeto (índice)

## Estado atual (2026-12-03)
- Corrigidos e testados pelo usuário no aparelho: tags NFC voltavam ao seed, diálogo de vínculo não fechava, rotação reconectava o MQTT. 296 testes, 0 falhas (XML).
- MQTT5/ESP (etapas 4a a 7) e reforma visual D1 a D4.1 concluídas; correção Web W1 em `970a041`.
- Cline saiu: Claude e Gemini/Antigravity implementam (`CLAUDE.md`, regras do Antigravity em `GEMINI.md`).
- Firmware v1 validado em bancada nos casos básicos; o restante do `esp32/TESTES_BANCADA.md` está "A executar".
- Nada foi enviado com push. Fora do git: `apk/` (APK de 22 MB, versionar ou ignorar não decidido), `hallways.sqlite3`, `..mempalace.mempalace.lock`.
- Em aberto (tags NFC): atualizar `ESPECIFICACAO.md:205` ao novo fluxo? Confirmar liberação de tag órfã. Ressalvas não corrigidas: reset muda memória antes de gravar; busca de tag ignora falha de leitura; loader sem `BrokerUrlDataStore.init` assume o seed (risco de sobrescrever); diálogo invisível após morte do processo em posição criada pelo usuário.
- Em aberto: apagar `.clinerules_bak/`? Pôr `GEMINI.md` na lista de regras dos agentes em `~/.claude/agents/`?

## Arquivos
- [convencoes.md](convencoes.md): como os agentes rodam Gradle, padrão de commit e etapas, simulador, ícones, prints.
- [armadilhas.md](armadilhas.md): erros que já custaram tempo (testes, Cline, Wasm, ESP32, adb).
- [decisoes.md](decisoes.md): decisões do usuário com o porquê.
- [handoff/bancada-esp32.md](handoff/bancada-esp32.md): testes de bancada e dados de hardware pendentes.
- [handoff/untangle-codebase.md](handoff/untangle-codebase.md): refactor em andamento, log de decisões.
