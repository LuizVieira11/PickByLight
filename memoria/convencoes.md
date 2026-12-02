# Convenções

Comandos de teste/build, contagem pelo XML e papéis: ver `CLAUDE.md`. Shell do Antigravity/Gemini (`cmd /c ... & echo EXITCODE=%ERRORLEVEL%`): ver `GEMINI.md`.

- Gradle por agente sem terminal confiável: `Start-Process cmd.exe -ArgumentList '/v:on /c "cd /d C:\dev\PickByLight & .\gradlew.bat <TAREFA> --console=plain > build\cline-gradle.log 2>&1 & echo EXITCODE=!ERRORLEVEL!>> build\cline-gradle.log"' -WindowStyle Hidden`; ler o log a cada 30 s, no máx. 10 vezes.
- Parar o servidor Web (`wasmJsBrowserDevelopmentRun`, Ctrl+C) antes de outro Gradle rodar.
- Ciclo por etapa: plano em Plan Mode → aprovação → Act → relatório com EXITCODE dos Gradle, contagem do XML e hash do commit.
- Commits: `docs(spec): ...` antes do `feat(...)` da mesma etapa; título termina com `(N testes, 0 falhas)` (ver `git log`).
- Simulador `tools/esp_sim.py`: `--host --esp --boot --channels 1..14 --protocol 3|5 --ack-all --verbose --no-restore`; tecla `x` limpa os retidos e sai, `q` = SHUTDOWN, `n` = reboot zerado.
- Ícones: Material Symbols Rounded baixados para `app/shared/src/commonMain/composeResources/drawable/ic_*.xml`, sem `android:tint` e com `fillColor="#FF000000"`.
- Regras visuais verificáveis por grep: `DESIGN.md` seção 7.
- Prints do celular: `adb shell screencap` + `adb pull` (adb em `%LOCALAPPDATA%\Android\Sdk\platform-tools`), em `tools/screenshots/<etapa>/`.
- APK debug: `app/androidApp/build/outputs/apk/debug/androidApp-debug.apk`; cópia manual em `apk/androidApp-debug.apk`.
