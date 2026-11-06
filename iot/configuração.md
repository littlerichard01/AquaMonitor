# Ambiente de simulação do Wokwi (módulo iot)

Este documento descreve, do zero, tudo o que é necessário para compilar o firmware do AquaMonitor e executá-lo no simulador Wokwi dentro do VS Code, sem hardware físico.

***

## 1. O que este ambiente faz

O módulo `iot/` é um projeto ESP-IDF em linguagem C que lê a temperatura de um sensor DS18B20 (protocolo 1-Wire) ligado ao GPIO4 de um ESP32. A simulação do Wokwi reproduz o circuito elétrico, executa o firmware real e mostra a saída do monitor serial no próprio editor.

O protocolo 1-Wire é gerado por software (bit-bang) em `iot/main/main.c`, sem uso do periférico RMT do ESP32. Isso é proposital: garante que o mesmo firmware rode tanto no simulador quanto no hardware físico.

***

## 2. Pré-requisitos

| Item | Versão / Caminho | Observação |
| --- | --- | --- |
| Editor | VS Code | Necessário para as extensões |
| Extensão ESP-IDF | Espressif IDF (v2.x) | Integra o framework ao editor |
| ESP-IDF | v6.1 | Instalado via Espressif Install Manager (EIM) |
| Extensão Wokwi | Wokwi for VS Code | Simulador local |
| Licença Wokwi | Avaliação gratuita disponível | A simulação local exige ativação |

Versões fixas do projeto (definidas em `iot/sdkconfig`):

- Alvo: ESP32 (não S2/S3/C3);
- Flash: 2 MB, modo DIO, 40 MHz;
- FreeRTOS: 100 Hz (tick de 10 ms);
- Console serial: UART0, 115200 baud (padrão).

Caminhos do ESP-IDF instalado nesta máquina:

- `IDF_PATH`: `C:\esp\v6.1\esp-idf`
- `IDF_TOOLS_PATH`: `C:\Espressif\tools`
- Script de ativação do terminal PowerShell: `C:\Espressif\tools\Microsoft.v6.1.PowerShell_profile.ps1`

***

## 3. Instalação e ativação do ESP-IDF

1. Instale o ESP-IDF v6.1 pelo EIM (Espressif Install Manager);
2. No VS Code, abra a paleta de comandos (F1) e confirme que o ambiente está apontado para o ESP-IDF v6.1 (`ESP-IDF: Open ESP-IDF Terminal` deve abrir um terminal já configurado).
3. O caminho atual fica registrado em `.vscode/settings.json` na chave `idf.currentSetup`.

Formas de ativar o ambiente no terminal:

- Pelo VS Code: paleta de comandos (F1), `ESP-IDF: Open ESP-IDF Terminal`;
- Pelo PowerShell comum, carregue o script antes de usar o `idf.py`:

```powershell
& 'C:\Espressif\tools\Microsoft.v6.1.PowerShell_profile.ps1'
```

Sem essa ativação, o comando `idf.py` não é reconhecido.

***

## 4. Extensão Wokwi e licença

1. Instale a extensão `Wokwi for VS Code`;
2. Ative a licença (há período de avaliação gratuito) pela paleta de comandos (F1), `Wokwi: Request a License` e siga as instruções. Sem licença, a simulação local não inicia.

***

## 5. Estrutura de arquivos do módulo iot

Arquivo por arquivo:

- `iot/CMakeLists.txt`: define o projeto ESP-IDF. O nome em `project(aquamonitor_iot)` determina o nome do binário final (`aquamonitor_iot.elf`) e deve ser mantido igual ao valor em `wokwi.toml`.
- `iot/main/CMakeLists.txt`: registra o arquivo fonte `main.c`.
- `iot/main/main.c`: firmware completo, com o bit-bang do 1-Wire, o CRC8 Dallas/Maxim e a leitura do DS18B20.
- `iot/main/idf_component.yml`: dependências do gerenciador de componentes (`espressif/onewire_bus` e `espressif/ds18b20`). Estão declaradas, mas não são usadas pelo código atual, que é bit-bang puro. Podem ser removidas sem afetar o firmware.
- `iot/diagram.json`: descrição visual e elétrica do circuito (ESP32-DevKit v1, sensor DS18B20 e resistor de pull-up de 4.7 kΩ) e a ligação com o monitor serial.
- `iot/wokwi.toml`: aponta o simulador para os artefatos gerados pelo build (`build/flasher_args.json` e `build/aquamonitor_iot.elf`).
- `iot/.gitignore`: ignora `sdkconfig`, `sdkconfig.old`, `managed_components/`, `dependencies.lock` e a pasta `build/`.
- `iot/sdkconfig`: configuração gerada pelo ESP-IDF, não versionada.

Circuito do `iot/diagram.json`:

| Pino do sensor | Ligação no ESP32 |
| --- | --- |
| VCC | 3V3 |
| GND | GND |
| DQ | GPIO4 (D4) |

O resistor de 4.7 kΩ fica entre VCC e DQ (pull-up do barramento 1-Wire). O sensor começa em 24 °C, valor definido em `attrs.temperature`.

***

## 6. Passo a passo para executar

1. Abra o projeto. Atenção: a extensão Wokwi procura o `wokwi.toml` na raiz da pasta aberta. Como ele está em `iot/`, use uma das opções:
   - abrir a pasta `iot/` como raiz do workspace; ou
   - manter a raiz `AquaMonitor/` e selecionar o arquivo manualmente pela paleta (F1), `Wokwi: Select Config File`.
2. Compile o firmware. É obrigatório compilar antes de simular, pois o Wokwi lê `build/flasher_args.json` e `build/aquamonitor_iot.elf`.

```powershell
& 'C:\Espressif\tools\Microsoft.v6.1.PowerShell_profile.ps1'; idf.py build
```

(Execute dentro da pasta `iot/`. Pelo `ESP-IDF Terminal`, basta `idf.py build`.)

3. Inicie a simulação: paleta de comandos (F1), `Wokwi: Start Simulator`.
4. O monitor serial aparece no painel do simulador. A saída esperada é uma linha a cada aproximadamente 2 segundos:

```
I (xxx) aquamonitor_iot: Temperatura: 24.00 C
```

5. Para encerrar, use `Wokwi: Stop Simulator` ou feche o painel.

***

## 7. Como interagir com a simulação

- Ajuste a temperatura: clique no sensor DS18B20 na simulação e mova o controle deslizante. O firmware só mostra o novo valor após enviar o comando de conversão (`CONVERT T`, `0x44`), o que acontece a cada leitura.
- Endereço do sensor: o modelo do Wokwi usa o endereço fixo `0x9E06050403020128`. Se aparecer outro valor, verifique a ligação do pino DQ.
- Mensagem de sensor não encontrado: confira o fio do DQ (GPIO4) e o resistor de pull-up de 4.7 kΩ.

***

## 8. Solução de problemas

- `idf.py` não reconhecido: o terminal não tem o ambiente carregado. Use `ESP-IDF: Open ESP-IDF Terminal` ou carregue o script `Microsoft.v6.1.PowerShell_profile.ps1`.
- Wokwi não encontra o firmware: compile primeiro com `idf.py build`. Se ainda falhar, verifique se `wokwi.toml` está acessível (raiz da pasta aberta ou selecionado manualmente).
- Monitor serial vazio: confirme que o build terminou sem erros e que a simulação foi iniciada depois dele.
- Firmware desatualizado: sempre recompile após alterar `main.c`. O Wokwi usa os binários de `build/`, não o código-fonte.
- Erro de CRC no scratchpad do DS18B20: no modelo do Wokwi, esperar exatamente 750 ms após o comando de conversão faz a leitura seguinte falhar. A constante `TEMPO_CONVERSAO_MS` em `main.c` está definida como 800 ms justamente para evitar essa colisão. Não a altere para 750.
- Alterações no circuito: ao mudar o `diagram.json`, reinicie a simulação para o novo circuito ser carregado.

***

## 9. Referências

- [Simulação de ESP32 no Wokwi](https://docs.wokwi.com/guides/esp32)
- [Sensor DS18B20 (Wokwi)](https://docs.wokwi.com/parts/wokwi-ds18b20)
- [Introdução ao ESP-IDF](https://docs.espressif.com/projects/esp-idf/en/stable/esp32/get-started/index.html)
- [Verificação de conversão do DS18B20 (laboratório de referência)](https://iotclass.org/labs/ds18b20-temperature-conversion.html)
