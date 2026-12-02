# Memória do projeto (índice)

## Estado atual (2026-12-02)
- MQTT5/ESP (etapas 4a a 7) e reforma visual D1 a D4.1 concluídas; correção Web W1 em `970a041`. Último total: 284 testes, 0 falhas (XML, 2026-11-23).
- Cline saiu: Claude e Gemini/Antigravity implementam (`CLAUDE.md`, regras do Antigravity em `GEMINI.md`).
- Firmware v1 validado em bancada nos casos básicos; o restante do `esp32/TESTES_BANCADA.md` está "A executar".
- Nada foi enviado com push. Fora do git: `apk/` (APK de 22 MB, versionar ou ignorar não decidido), `hallways.sqlite3`, `..mempalace.mempalace.lock`.
- Em aberto: apagar `.clinerules_bak/`? Pôr `GEMINI.md` na lista de regras dos agentes em `~/.claude/agents/`?

## Arquivos
- [convencoes.md](convencoes.md): como os agentes rodam Gradle, padrão de commit e etapas, simulador, ícones, prints.
- [armadilhas.md](armadilhas.md): erros que já custaram tempo (testes, Cline, Wasm, ESP32, adb).
- [decisoes.md](decisoes.md): decisões do usuário com o porquê.
- [handoff/bancada-esp32.md](handoff/bancada-esp32.md): testes de bancada e dados de hardware pendentes.
