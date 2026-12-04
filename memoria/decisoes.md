# Decisões

Papel do Claude (supervisor), dono do `tools/` e limites de git/Gradle: ver `CLAUDE.md`.

- 2026-11-21: Will Delay de 5 s fica configurado, sem efeito com Session Expiry 0 (opção A). **Por quê:** Session Expiry > 0 exigiria Clean Start `false`, em conflito com o ADR-4; reavaliar só se a bancada mostrar "pisca" (`MQTT5_E_ESP32.md` §16 item 16).
- 2026-11-22: inventário de ESPs em DataStore JSON (não Room) e ConfigLock nos dois sentidos. **Por quê:** DESCONHECIDO.
- 2026-11-22: "Esquecer ESP" apaga do celular e dos retidos; ao redescobrir vale só o que o MQTT retornar. **Por quê:** o usuário quer isso para testes e produção, sem dado antigo voltando.
- 2026-11-22: config do ESP fica em RAM, guardada no app e devolvida via `config/restore`; o próprio ESP informa os pinos válidos. **Por quê:** quem conhece a placa é o ESP, não o app; o ESP perde a config ao desligar.
- 2026-11-22: LEDs de bancada trocados de GPIO12/14/27 para GPIO13/26/27. **Por quê:** DESCONHECIDO (troca feita por recomendação do Claude; motivo não registrado).
- 2026-11-23: vinho (`BrandWine`) só como marca, vermelho vivo (`AlarmRed`) só para erro. **Por quê:** evitar fadiga de alarme e manter a força do Poka-Yoke.
- 2026-11-23: níveis de endereço por ícone e recuo, nunca por cor (`ESPECIFICACAO.md` alterada). **Por quê:** "Prateleira Vermelho/Salmão" conflitava com vermelho só para erro; cor + ícone + texto para daltônicos.
- 2026-11-23: fonte Barlow em vez da IBM Plex Sans proposta. **Por quê:** preferência do usuário ("Gostei da fonte Barlow").
- 2026-11-23: margem lateral de 16 dp. **Por quê:** o usuário achava o app comprimido demais num celular já fino.
- 2026-11-23: Impeccable e ui-ux-pro-max descartados; frontend-design só como checklist final. **Por quê:** DESCONHECIDO (veredito do llm-council; motivo não registrado).
- 2026-12-01: `.clinerules` removido do projeto e das listas de regras dos agentes; `.antigravityrules` renomeado para `GEMINI.md`. **Por quê:** o Cline saiu do projeto; agora o trabalho é Gemini/Antigravity junto com o Claude.
- 2026-12-01: Claude e Antigravity implementam; o Claude segue escrevendo os prompts para o Antigravity até o usuário dizer o contrário (`CLAUDE.md`, "Papéis"). **Por quê:** o Cline saiu e o usuário quer manter a dinâmica de prompts que já funcionava.
- 2026-12-02: o Antigravity faz um commit por etapa, sem push (`GEMINI.md`); o Claude só commita com pedido. **Por quê:** o usuário manteve o fluxo por etapa que já vinha do Cline.
- 2026-12-03: tags NFC persistem em DataStore JSON (chave `wms_tags_nfc_json`), não Room; seed só se a chave nunca existiu; reset regrava o seed. **Por quê:** o usuário perdia os vínculos a cada reabertura; segue o precedente do inventário de ESPs e evita ligar o Room agora.
- 2026-12-03: vinculação NFC vincula na leitura e fecha sozinha (~1,2 s, UID em OkTeal); botão manual mantido para Web e aparelhos sem NFC; releitura da mesma tag na mesma posição = sucesso. **Por quê:** reclamação do usuário (o diálogo não fechava e não deixava claro que dava para aproximar a tag). `ESPECIFICACAO.md` ainda não foi alterada (consultar o usuário).
- 2026-12-03: auto-conexão MQTT uma vez por processo (`MqttAutoConexao`), não por recriação de Activity; sem configChanges. **Por quê:** girar a tela derrubava e refazia a conexão.
- 2026-12-03: (decisão tomada na implementação, a confirmar com o usuário) tag cuja posição não existe mais é liberada ao vincular o mesmo UID. **Por quê:** posições criadas pelo usuário somem no restart e o UID ficaria preso, sem tela para desfazer.
- 2026-12-03: ícone do app = estante 3x3 vetorial com uma posição em `LedAmber` sobre `BrandWine` (exceção registrada no `DESIGN.md`); não usar PNG gerado por IA. **Por quê:** representa o pick-by-light e o vetor mantém medidas e área segura.
- 2026-12-03: manter `HomologacaoCenariosTest` mesmo onde repete testes de ViewModel. **Por quê:** é o rastreio direto dos cenários da especificação (recomendação aceita pelo usuário).
