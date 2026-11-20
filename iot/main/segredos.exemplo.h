/*
 * Modelo das credenciais locais do firmware IoT.
 *
 * Este arquivo VAI para o repositorio e serve de referencia.
 * Para compilar, copie-o para "segredos.h" (na mesma pasta) e preencha com os
 * seus dados. O segredos.h real esta no iot/.gitignore e nunca e versionado.
 */

#pragma once

/* Rede Wi-Fi 2.4 GHz em que o ESP32 vai se conectar */
#define WIFI_SSID "NOME_DA_REDE"
#define WIFI_SENHA "SENHA_DA_REDE"

/* Endereco do broker MQTT no formato mqtt://<IP_DA_MAQUINA>:1883 */
#define MQTT_URI "mqtt://192.168.0.1:1883"

/* Topico deste dispositivo - deve ser igual ao campo mqttTopic do DispositivoIoT */
#define MQTT_TOPICO "aquamonitor/aquario/1/temperatura"
