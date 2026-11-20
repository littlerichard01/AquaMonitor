# Compilar, configurar e rodar o firmware IoT

Este guia mostra, passo a passo, como instalar o ambiente, compilar o firmware do AquaMonitor e colocá-lo para rodar, tanto no simulador (Wokwi, sem hardware) quanto no ESP32 físico, publicando as leituras via Wi-Fi e MQTT para o backend.

Siga os passos em ordem. Se algo não aparecer como o texto diz, vá para a seção **Solução de problemas** no final.

***

## Passo 1: Instale as duas extensões no VS Code

Você precisa de duas extensões: a da Espressif (para compilar) e a do Wokwi (para simular).

1. Na caixa de busca de extensões, digite `ESP-IDF`, procure por **Espressif IDF** (autor Espressif Systems) e clique em **Install**.
2. Depois, busque por `Wokwi`, procure por **Wokwi for VS Code** e clique em **Install**.
3. Aguarde as duas terminarem de instalar.

***

## Passo 2: Ative a extensão do ESP-IDF

Depois de instalar, a extensão precisa ser ativada. É aqui que costuma aparecer o pop-up.

1. Aperte `F1` para abrir a paleta de comandos.
2. Digite `ESP-IDF: Setup` e escolha o comando que aparecer (algo como **ESP-IDF: Setup** ou **ESP-IDF: Open ESP-IDF Terminal**).
3. Pode aparecer uma notificação no canto inferior direito perguntando se você quer ativar o ESP-IDF para este projeto. Clique em **Activate anyways** (ativar mesmo assim).
4. Se nada acontecer ou o pop-up não aparecer, aperte `F1`, digite `reload` e escolha **Developer: Reload Window**. Isso recarrega o VS Code e a extensão volta a aparecer.

***

## Passo 3: Instale o ESP-IDF 6

O ESP-IDF é o framework que compila o firmware. Instale a versão 6 pelo próprio VS Code.

1. Aperte `F1`.
2. Digite `ESP-IDF: Configure` e escolha **ESP-IDF: Configure ESP-IDF Extension**.
3. Na tela que abrir, escolha a opção **EASY** (instalação rápida).
4. Selecione a versão **v6.1** na lista de versões.
5. Deixe a pasta de destino padrão e clique em instalar.
6. Espere a instalação terminar. Pode demorar bastante na primeira vez, pois baixa várias ferramentas. Aguarde até aparecer a mensagem de conclusão (algo como **All done** ou **Setup complete**).

Alternativa: se preferir instalar por fora, use o **Espressif Install Manager (EIM)**, baixado em https://dl.espressif.com/dl/eim/. O resultado é o mesmo.

Depois de instalado, o caminho do ESP-IDF fica registrado na chave `idf.currentSetup` do arquivo `.vscode/settings.json`.

***

## Passo 4: Abra o projeto na pasta certa

A extensão do Wokwi procura o arquivo `wokwi.toml` na **raiz da pasta aberta**, e ele está dentro de `iot/`. Por isso, o mais simples é:

1. No VS Code, abra a pasta `iot/` (menu **File > Open Folder**).
2. Confirme, no painel da esquerda, que você vê os arquivos `CMakeLists.txt`, `diagram.json` e `wokwi.toml`.

Se preferir manter a pasta `AquaMonitor/` aberta, selecione o arquivo manualmente depois: aperte `F1`, digite `Wokwi: Select Config File` e aponte para `iot/wokwi.toml`.

***

## Passo 5: Monte o circuito

A ligação é a mesma no simulador e no hardware físico. Use o arquivo `diagram.json` (o circuito que abre no Wokwi) como exemplo de montagem:

- **VCC** do DS18B2 (fio vermelho) -> **3V3** do ESP32
- **GND** do DS18B20 (fio preto) -> **GND** do ESP32
- **DQ** (dados) do DS18B20 (fio amarelo) -> um **GPIO** do ESP32
- **Resistor de 4.7k** entre o **DQ** e o **3V3** (pull-up).

> **Atenção ao pino.** No `diagram.json` o sensor está no **GPIO 13**, que é o que faz sentido considerando o ESP simulado. No ESP32 **físico**, o firmware está configurado para o **GPIO 4** (o `#define PINO_ONEWIRE` em `main/main.c` já traz uma observação sobre isso). Então, ao montar de verdade, ligue o **DQ no GPIO 4**, ou ajuste o `PINO_ONEWIRE` para o pino que você usar.

***

## Passo 6: Configure o arquivo segredos.h

O firmware lê as credenciais de rede e do broker em `main/segredos.h`. Esse arquivo **não é versionado** (está no `.gitignore`), então cada pessoa cria o seu a partir do modelo `main/segredos.exemplo.h`.

1. Dentro de `main/`, copie `segredos.exemplo.h` e renomeie a cópia para `segredos.h`.
2. Abra `main/segredos.h` e preencha os três valores:

```c
/* Rede Wi-Fi 2.4 GHz em que o ESP32 vai se conectar */
#define WIFI_SSID "NOME_DA_REDE"
#define WIFI_SENHA "SENHA_DA_REDE"

/* Endereco do broker MQTT no formato mqtt://<IP_DA_MAQUINA>:1883 */
#define MQTT_URI "mqtt://192.168.0.1:1883"
```

3. **Wi-Fi**: a rede precisa ser **2.4 GHz**. O ESP32 não se conecta em redes de 5 GHz.
4. **MQTT_URI**: troque o IP pelo **IP da sua máquina na rede local**, ou seja, o computador onde o broker (Mosquitto) vai rodar. Para descobrir o IP, abra um terminal e rode:

```powershell
ipconfig
```

Procure o campo **Endereço IPv4** do adaptador de rede que você está usando (algo como `192.168.0.235`).

5. **Tópico**: não se define aqui. O firmware monta o tópico sozinho a partir do MAC da placa (`aquamonitor/<MAC>/temperatura`) — veja como pegar esse valor no Passo 11.

***

## Passo 7: Suba o broker MQTT (Mosquitto)

O ESP32 e o backend conversam através de um broker MQTT. Usamos o **Mosquitto**.

1. Se ainda não tiver, instale em https://mosquitto.org/download/. No Windows, o instalador cria a pasta `C:\Program Files\mosquitto`.
2. Abra o arquivo `C:\Program Files\mosquitto\mosquitto.conf` e garanta estas duas linhas. Sem elas, o broker só aceita conexões da própria máquina (localhost) e recusa as que vêm do ESP32:

```conf
listener 1883
allow_anonymous true
```

3. Inicie o broker apontando para o arquivo de configuração:

```powershell
& "C:\Program Files\mosquitto\mosquitto.exe" -c "C:\Program Files\mosquitto\mosquitto.conf" -v
```

O `-v` mostra na tela cada conexão e cada mensagem publicada — é o que ajuda a acompanhar o ESP32. Deixe essa janela aberta enquanto testa.

### Paradinhas do Mosquitto

- **Só um broker pode usar a porta 1883.** Se você tentar iniciar um segundo, aparece o erro:
  `Error: Normalmente é permitida apenas uma utilização de cada endereço de soquete (protocolo/endereço de rede/porta).`
  Isso quer dizer que **já existe um broker rodando**. Não precisa subir outro — use o que já está no ar.
- **Firewall**: na primeira vez, o Windows pergunta se deve liberar o `mosquitto.exe`. Marque **Redes privadas** e permita. Sem isso, o ESP32 conecta no Wi-Fi mas não alcança o broker.
- **Serviço do Windows**: o instalador cria o serviço **Mosquitto Broker**, que por padrão fica **parado**. Ou você inicia o serviço (ele usa o `mosquitto.conf` do sistema), ou roda o broker manualmente pelo comando acima — **não os dois ao mesmo tempo**, senão cai no erro de soquete do primeiro item.

***

## Passo 8: Compile o firmware

A simulação e a gravação só funcionam depois de compilar, pois usam os arquivos gerados na pasta `build/`.

1. Aperte `F1`.
2. Digite `ESP-IDF: Open ESP-IDF Terminal` e escolha o comando. Um terminal abre já com o ambiente configurado.
3. No terminal, se precisar, entre na pasta `iot` novamente.
4. Feito isso, digite o comando abaixo e aperte Enter:

```powershell
idf.py build
```

5. Espere. Vão aparecer várias linhas de texto compilando. No final, algo como:

```
Project build complete. To flash, run:
 idf.py flash
```

***

## Passo 9: Rode no simulador (opcional)

Se você não tem o hardware em mãos, dá para conferir a leitura no Wokwi.

1. Aperte `F1`.
2. Digite `Wokwi: Start Simulator` e escolha o comando.
3. Abre um painel com o circuito (ESP32, sensor DS18B20 e resistor) e o monitor serial.
4. No monitor serial, aparece a leitura de temperatura a cada intervalo definido no firmware, no formato:

```
I (xxx) aquamonitor_iot: Temperatura: 24.00 C | publicado em aquamonitor/<MAC>/temperatura -> {"temperatura": 24.00}
```

Para testar outro valor, clique no sensor DS18B20 na simulação e mova o controle de temperatura. O novo valor aparece na leitura seguinte.

> No simulador o circuito não acessa a sua rede local, então a publicação pode aparecer como `nada publicado (sem conexao com o broker)`. Isso é esperado, a leitura do sensor continua funcionando. O envio real para o backend acontece no ESP32 físico, no próximo passo.

***

## Passo 10: Grave no ESP32 físico (opcional)

1. Conecte o ESP32 ao PC por um cabo USB **de dados** (cabo só de carga não serve).
2. Descubra a porta: abra o **Gerenciador de Dispositivos** > **Portas (COM e LPT)** e anote a porta da placa (algo como `COM5`).
3. No terminal do ESP-IDF, grave e já abra o monitor serial:

```powershell
idf.py -p COM5 flash monitor
```

4. Espere gravar e o monitor abrir. Para sair do monitor, aperte `Ctrl+]`.

Se a gravação reclamar que a porta está ocupada, feche qualquer monitor serial aberto e tente de novo.

***

## Passo 11: Confira o resultado e cadastre o dispositivo

1. Ao ligar, o firmware mostra no monitor serial o tópico que ele mesmo montou a partir do MAC:

```
I (xxx) aquamonitor_iot: Topico MQTT deste dispositivo: aquamonitor/A0B1C2D3E4F5/temperatura
```

2. Copie esse texto.
3. No backend, cadastre o dispositivo informando esse valor no campo **mqttTopic** e o **aquário** ao qual ele pertence (`POST /api/dispositivos-iot`). O `identificacao` é um nome livre, só precisa ser único.
4. A partir daí, cada leitura publicada é gravada no aquário correspondente, o status do dispositivo passa para **ONLINE**, e temperaturas fora da faixa de `ConfiguracaoTemperatura` geram um **Alerta** automaticamente.

***

## Solução de problemas

**Mosquitto:** `Error: Normalmente é permitida apenas uma utilização de cada endereço de soquete`
Já existe um broker rodando na porta 1883. Use o que está no ar; não inicie um segundo.

**Mosquitto:** `Connection refused` quando o ESP32 tenta conectar
Falta `listener 1883` e/ou `allow_anonymous true` no arquivo de configuração, ou o firewall do Windows não liberou a porta. Confira os dois e a regra de entrada para o `mosquitto.exe`.

**Wi-Fi não conecta**
Verifique se a rede é **2.4 GHz** e se o `WIFI_SSID`/`WIFI_SENHA` batem exatamente com a rede. A mensagem `Wi-Fi caiu, tentando reconectar...` indica que as credenciais estão sendo rejeitadas.

**`Nenhum DS18B20 encontrado`**
Confira a fiação, a presença do resistor de 4.7k (pull-up) entre o **DQ** e o **3V3**, e se o pino ligado é o mesmo do `#define PINO_ONEWIRE` (no físico, **GPIO 4**).

**Temperatura estranha (por exemplo, 85.00 C)**
Em geral é fiação ruim ou falta do pull-up. Reveja as conexões do sensor.

**O backend não recebe as leituras**
A causa mais comum é o tópico do dispositivo no banco estar diferente do que a placa publica. Compare o valor cadastrado em **mqttTopic** com a linha `Topico MQTT deste dispositivo: ...` do monitor serial — eles precisam ser idênticos.
