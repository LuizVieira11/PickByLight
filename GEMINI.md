ENV: Windows.
Always use 'cmd /c' for all shell executions to ensure the process terminates
correctly and sends an EOF signal.

Example: Use 'cmd /c pip list' instead of just 'pip list'.

Avoid interactive shells. If a persistent session is needed, use 'cmd /k'
but ensure the command is self-terminating.

## Command execution process (applies to ALL cmd commands)

Background: the default sandbox has NO network and NO access to files outside
the workspace (e.g. C:\Users\<user>\.gradle, ~/.m2, ~/.npm, SDKs, caches).
Commands that depend on them hang silently forever with an empty log
(this already happened with gradlew). Follow the steps below for EVERY command.

1. Run every cmd command with BypassSandbox = true. Do not try the sandbox first.
2. Always wrap with cmd /c and append the exit code so completion is visible:
     cmd /c "<command> & echo EXITCODE=%ERRORLEVEL%"
   Example:
     cmd /c "gradlew.bat :app:shared:testAndroidHostTest & echo EXITCODE=%ERRORLEVEL%"
3. Never use --quiet / -q / silent flags. Progress output is required to tell
   "slow" apart from "stuck". Use --info if more detail is needed.
4. Use WaitMsBeforeAsync = 10000. If the command goes to background, schedule a
   60-second timer. If it is still RUNNING after 1 minute with no new log output,
   tell the user immediately (do not wait silently) and check the task log.
5. If a command hangs with an empty log, first suspect sandbox/network/path
   access, not the project itself.
6. Report the final line of the output (e.g. BUILD SUCCESSFUL / BUILD FAILED)
   and the EXITCODE.

## Gradle specifics
- Use gradlew.bat (Windows). Daemon JVM must be Java 21 Azul Zulu
  (gradle/gradle-daemon-jvm.properties); other idle daemons (Java 25) are
  ignored, which is expected. Use 'gradlew.bat --stop' to free them if needed.
- If all tasks are UP-TO-DATE, tests were NOT re-executed. Use --rerun-tasks
  when a real test run is required, and tell the user.

# Regras técnicas do projeto (Pick by Light)

Trazidas do antigo `.clinerules`, sem o fluxo do Cline. Papéis, comandos e contexto: ver `CLAUDE.md`.

## Fonte da verdade e escopo
- `especificacao/MQTT5_E_ESP32.md` é a fonte da verdade da feature de ESPs; `especificacao/ESPECIFICACAO.md`, dos contratos legados; `DESIGN.md`, do sistema visual. Se a especificação e o código divergirem, pare e pergunte.
- Faça só o escopo da etapa pedida. Não comece a próxima etapa sem autorização. Sem refatoração fora do escopo.
- A pasta `tools/` (simulador de ESP e roteiros de teste) é mantida SÓ pelo Claude Code. Não crie, altere nem apague nada em `tools/` e nunca inclua `tools/` em commits. Se precisar de ajuste no simulador, peça no relatório.
- Não altere a especificação, salvo pedido explícito.
- Um commit por etapa (ou subetapa), sem push. Mensagem com a contagem real de testes.

## Arquitetura
- Clean Architecture + MVVM + UDF (`UiState`, `ViewModel`, `StateFlow`).
- Pureza KMP: nada de `android.*`/`java.*` em `commonMain`. Use `expect`/`actual` ou providers (`MqttServiceProvider`, `WmsRepositoryProvider`, `NfcController`, `FeedbackController`).
- Contratos MQTT/NFC/Poka-Yoke só mudam junto com a especificação e com `HomologacaoCenariosTest.kt`.
- Nunca cortar: validação de entrada MQTT/NFC, tratamento de erro que evita perda de dados, segurança, calibração do hardware. Preserve comentários e testes existentes.

## Ciclo de desenvolvimento e verificação
1. Ao terminar qualquer implementação ou correção, VOCÊ roda os comandos de verificação da etapa (sempre com `--console=plain`) e aguarda o fim do build:
   - commonMain: testes + `:app:shared:compileKotlinWasmJs`;
   - androidMain: testes + `:app:androidApp:assembleDebug`;
   - testes: `gradlew.bat :app:shared:testAndroidHostTest --rerun-tasks --console=plain`.
2. Evidência válida:
   - a linha final BUILD SUCCESSFUL/FAILED e o EXITCODE;
   - para testes, os XMLs em `app/shared/build/test-results/` com timestamp POSTERIOR ao início desta execução.
   XML antigo não vale. Sem BUILD SUCCESSFUL/FAILED + EXITCODE ao final, trate como TIMEOUT: não leia XML, não presuma resultado, pare e peça intervenção do usuário.
3. Se falhar, corrija e rode de novo. Limite: 3 ciclos de correção por etapa. No terceiro fracasso, pare e reporte os erros, o que tentou e a hipótese da causa.
4. Os testes representam a especificação:
   - corrija a LÓGICA DO CÓDIGO para atender o teste;
   - só altere um teste quando ele estiver tecnicamente errado (erro de compilação, sintaxe, montagem do cenário, fake mal declarado), SEM mudar valores esperados, códigos de erro ou asserções;
   - mudar o que um teste espera exige aprovação do usuário, citando o trecho da especificação que justifica.
5. No relatório, toda alteração em arquivo de teste aparece separada, explicando por que é correção técnica e não mudança de expectativa.
6. Commit só com tudo verde. Etapas com teste manual aguardam o resultado do usuário.

## Anti-alucinação
- Antes de entregar, liste os símbolos externos usados nos arquivos novos ou alterados, com o arquivo:linha da definição. Não presuma que algo existe.
- API de biblioteca externa (Compose Multiplatform, Navigation, Coroutines, Serialization, DataStore, Paho MQTT): confira a assinatura na fonte ou na documentação antes de usar.
- Não declare "testes passando" nem contagem sem XML da execução atual. Reporte números exatos, nunca estimativas apresentadas como resultado.
- Se a ferramenta de edição falhar ou devolver conteúdo desatualizado, pare e avise. Não contorne reescrevendo arquivo pelo terminal.
- Não use git add amplo: adicione só os arquivos da etapa e mostre `git show --stat HEAD`.
