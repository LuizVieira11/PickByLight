# Handoff: bancada do ESP32

Parou em: firmware v1 validado em bancada nos casos básicos (2026-11-23); a maioria dos casos de `esp32/TESTES_BANCADA.md` está "A executar".

Próximo passo:
- Rodar os casos "A executar", incluindo a queda curta/longa do LWT (decide se o Will Delay precisa ser revisto) e o retry de restore com o app fechado por > 20 s.
- Preencher `MQTT5_E_ESP32.md` linha 86: `[PREENCHER: cor e Vf dos LEDs]`, corrente por canal e máximo de LEDs acesos (§17: modelo da DevKit e resistor).
- Reservar no roteador o IP 192.168.1.6 do notebook/broker (hoje vem por DHCP).

Arquivos: `esp32/TESTES_BANCADA.md`, `especificacao/MQTT5_E_ESP32.md`, `tools/esp_sim.py`.
