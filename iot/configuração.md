# Compilar e simular o firmware IoT no VS Code

Este guia mostra, passo a passo, como instalar o ambiente, compilar o firmware do AquaMonitor e rodar a simulação no VS Code, sem precisar de hardware físico.

Siga os passos em ordem. Se algo não aparecer como o texto diz, vá para a seção **Solução de problemas** no final.

***

## Passo 1: Instale as duas extensões no VS Code

Você precisa de duas extensões: a da Espressif (para compilar) e a do Wokwi (para simular).

1. Na caixa de busca de extensões, digite `ESP-IDF`, procure por **Espressif IDF** (autor Espressif Systems) e clique em **Install**.
2. Depois, busque por `Wokwi`, procure por **Wokwi for VS Code** e clique em **Install**.
3. Aguarde as duas terminarem de instalar.

***

## Passo 3: Ative a extensão do ESP-IDF

Depois de instalar, a extensão precisa ser ativada. É aqui que costuma aparecer o pop-up.

1. Aperte `F1` para abrir a paleta de comandos.
2. Digite `ESP-IDF: Setup` e escolha o comando que aparecer (algo como **ESP-IDF: Setup** ou **ESP-IDF: Open ESP-IDF Terminal**).
3. Pode aparecer uma notificação no canto inferior direito perguntando se você quer ativar o ESP-IDF para este projeto. Clique em **Activate anyways** (ativar mesmo assim).
4. Se nada acontecer ou o pop-up não aparecer, aperte `F1`, digite `reload` e escolha **Developer: Reload Window**. Isso recarrega o VS Code e a extensão volta a aparecer.

***

## Passo 4: Instale o ESP-IDF 6

O ESP-IDF é o framework que compila o firmware. Instale a versão 6 pelo próprio VS Code.

1. Aperte `F1`.
2. Digite `ESP-IDF: Configure` e escolha **ESP-IDF: Configure ESP-IDF Extension**.
3. Na tela que abrir, escolha a opção **EASY** (instalação rápida).
4. Selecione a versão **v6.1** na lista de versões.
5. Deixe a pasta de destino padrão e clique em instalar.
6. Espere a instalação terminar. Pode demorar bastante na primeira vez, pois baixa várias ferramentas. Aguarde até aparecer a mensagem de conclusão (algo como **All done** ou **Setup complete**). Pode demorar um pouco.

Alternativa: se preferir instalar por fora, use o **Espressif Install Manager (EIM)**, baixado em https://dl.espressif.com/dl/eim/. O resultado é o mesmo.

Depois de instalado, o caminho do ESP-IDF fica registrado na chave `idf.currentSetup` do arquivo `.vscode/settings.json`.

***

## Passo 5: Abra o projeto na pasta certa

A extensão do Wokwi procura o arquivo `wokwi.toml` na **raiz da pasta aberta**, e ele está dentro de `iot/`. Por isso, o mais simples é:

1. No VS Code, abra a pasta `iot/` (menu **File > Open Folder**).
2. Confirme, no painel da esquerda, que você vê os arquivos `CMakeLists.txt`, `diagram.json` e `wokwi.toml`.

Se preferir manter a pasta `AquaMonitor/` aberta, selecione o arquivo manualmente depois: aperte `F1`, digite `Wokwi: Select Config File` e aponte para `iot/wokwi.toml`.

***

## Passo 6: Compile o firmware

A simulação só funciona depois de compilar, pois o Wokwi usa os arquivos gerados na pasta `build/`.

1. Aperte `F1`.
2. Digite `ESP-IDF: Open ESP-IDF Terminal` e escolha o comando. Um terminal abre já com o ambiente configurado.
3. No terminal, talvez você precise entrar na pasta iot novamente.
4. Feito isso, digite o comando abaixo e aperte Enter:

```powershell
idf.py build
```

4. Espere. Vão aparecer várias linhas de texto compilando. No final, algo como:

```
Project build complete. To flash, run:
 idf.py flash
```

***

## Passo 7: Rode a simulação

1. Aperte `F1`.
2. Digite `Wokwi: Start Simulator` e escolha o comando.
3. Abre um painel com o circuito (ESP32, sensor DS18B20 e resistor) e o monitor serial.
4. No monitor serial, você deve ver uma linha a cada aproximadamente 2 segundos:

```
I (xxx) aquamonitor_iot: Temperatura: 24.00 C
```

Para testar outro valor, clique no sensor DS18B20 na simulação e mova o controle de temperatura. O novo valor aparece na leitura seguinte.