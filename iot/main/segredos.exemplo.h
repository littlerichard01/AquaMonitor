#pragma once

/* Rede Wi-Fi 2.4 GHz em que o ESP32 vai se conectar */
#define WIFI_SSID "NOME_DA_REDE"
#define WIFI_SENHA "SENHA_DA_REDE"

/* Endereco do broker MQTT no formato mqtt://<IP_DA_MAQUINA>:1883 */
#define MQTT_URI "mqtt://192.168.0.1:1883"

/*
 * O topico MQTT nao e definido aqui: o firmware o monta a partir do MAC da
 * placa (aquamonitor/<MAC>/temperatura). No backend, cadastre o DispositivoIoT
 * com esse mesmo texto no campo mqttTopic.
 */
