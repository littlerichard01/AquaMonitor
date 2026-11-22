/*
 * AquaMonitor - leitura de temperatura com DS18B20 (ESP32)
 *
 * O protocolo 1-Wire e gerado por software (bit-bang) usando apenas GPIO e
 * atrasos em microssegundos. Assim o firmware roda tanto em hardware real
 * quanto no simulador Wokwi, sem depender do periferico RMT.
 *
 * Alem da leitura, o firmware conecta no Wi-Fi e publica cada medicao em um
 * topico MQTT. O topico e montado a partir do MAC da propria placa
 * (aquamonitor/<MAC>/temperatura), ou seja, cada dispositivo se identifica
 * sozinho e esse valor e o mesmo cadastrado no campo mqttTopic do
 * DispositivoIoT no backend. As credenciais de rede ficam em segredos.h.
 */

#include <stdio.h>
#include <stdint.h>
#include <stdbool.h>
#include "freertos/FreeRTOS.h"
#include "freertos/task.h"
#include "freertos/event_groups.h"
#include "driver/gpio.h"
#include "esp_rom_sys.h"
#include "esp_log.h"
#include "esp_wifi.h"
#include "esp_event.h"
#include "esp_netif.h"
#include "esp_mac.h"
#include "nvs_flash.h"
#include "mqtt_client.h"

#include "segredos.h"

/*
 * Pino do sensor DS18B20 no barramento 1-Wire.
 * No dispositivo fisico usamos o GPIO 4. No diagrama (Wokwi) o sensor esta no GPIO 13, pois é o que faz sentido considerando o ESP simulado.
 */
#define PINO_ONEWIRE 4

#define TEMPO_CONVERSAO_MS 800
#define INTERVALO_LEITURA_MINUTOS 15
#define INTERVALO_LEITURA_MS (INTERVALO_LEITURA_MINUTOS * 60 * 1000)

#define COMANDO_LER_ROM 0x33
#define COMANDO_PULAR_ROM 0xCC
#define COMANDO_CONVERTER_T 0x44
#define COMANDO_LER_SCRATCHPAD 0xBE

/* Temporização do barramento 1-Wire, em microssegundos */
#define T_RESET_BAIXO_US 480
#define T_AMOSTRA_PRESENCA_US 70
#define T_RECUPERACAO_RESET_US 480
#define T_SLOT_US 70
#define T_ESCRITA_1_BAIXO_US 6
#define T_ESCRITA_0_BAIXO_US 60
#define T_LEITURA_BAIXO_US 3
#define T_LEITURA_AMOSTRA_US 10

static const char *TAG = "aquamonitor_iot";

static void barramento_segurar_baixo(void)
{
    gpio_set_level(PINO_ONEWIRE, 0);
}

static void barramento_soltar(void)
{
    gpio_set_level(PINO_ONEWIRE, 1);
}

static void barramento_iniciar(void)
{
    gpio_config_t configuracao = {
        .pin_bit_mask = 1ULL << PINO_ONEWIRE,
        .mode = GPIO_MODE_INPUT_OUTPUT_OD,
        .pull_up_en = GPIO_PULLUP_ENABLE,
        .pull_down_en = GPIO_PULLDOWN_DISABLE,
        .intr_type = GPIO_INTR_DISABLE,
    };
    ESP_ERROR_CHECK(gpio_config(&configuracao));
    barramento_soltar();
    esp_rom_delay_us(100);
}

static bool barramento_reset(void)
{
    barramento_segurar_baixo();
    esp_rom_delay_us(T_RESET_BAIXO_US);
    barramento_soltar();
    esp_rom_delay_us(T_AMOSTRA_PRESENCA_US);

    bool presente = (gpio_get_level(PINO_ONEWIRE) == 0);

    esp_rom_delay_us(T_RECUPERACAO_RESET_US);
    return presente;
}

static void barramento_escrever_bit(int bit)
{
    barramento_segurar_baixo();
    if (bit) {
        esp_rom_delay_us(T_ESCRITA_1_BAIXO_US);
        barramento_soltar();
        esp_rom_delay_us(T_SLOT_US - T_ESCRITA_1_BAIXO_US);
    } else {
        esp_rom_delay_us(T_ESCRITA_0_BAIXO_US);
        barramento_soltar();
        esp_rom_delay_us(T_SLOT_US - T_ESCRITA_0_BAIXO_US);
    }
}

static int barramento_ler_bit(void)
{
    barramento_segurar_baixo();
    esp_rom_delay_us(T_LEITURA_BAIXO_US);
    barramento_soltar();
    esp_rom_delay_us(T_LEITURA_AMOSTRA_US);

    int bit = gpio_get_level(PINO_ONEWIRE);

    esp_rom_delay_us(T_SLOT_US - T_LEITURA_BAIXO_US - T_LEITURA_AMOSTRA_US);
    return bit;
}

static void barramento_escrever_byte(uint8_t valor)
{
    for (int i = 0; i < 8; i++) {
        barramento_escrever_bit(valor & 0x01);
        valor >>= 1;
    }
}

static uint8_t barramento_ler_byte(void)
{
    uint8_t valor = 0;
    for (int i = 0; i < 8; i++) {
        if (barramento_ler_bit()) {
            valor |= (uint8_t)(1u << i);
        }
    }
    return valor;
}

static uint8_t crc8_dallas(const uint8_t *dados, size_t tamanho)
{
    uint8_t crc = 0;
    for (size_t i = 0; i < tamanho; i++) {
        uint8_t byte = dados[i];
        for (int bit = 0; bit < 8; bit++) {
            uint8_t mistura = (crc ^ byte) & 0x01;
            crc >>= 1;
            if (mistura) {
                crc ^= 0x8C;
            }
            byte >>= 1;
        }
    }
    return crc;
}

static bool ds18b20_ler_endereco(uint64_t *endereco)
{
    if (!barramento_reset()) {
        return false;
    }

    barramento_escrever_byte(COMANDO_LER_ROM);

    uint8_t rom[8];
    for (int i = 0; i < 8; i++) {
        rom[i] = barramento_ler_byte();
    }

    if (crc8_dallas(rom, 7) != rom[7]) {
        return false;
    }

    uint64_t valor = 0;
    for (int i = 7; i >= 0; i--) {
        valor = (valor << 8) | rom[i];
    }
    *endereco = valor;
    return true;
}

static bool ds18b20_ler_temperatura(float *temperatura)
{
    if (!barramento_reset()) {
        ESP_LOGW(TAG, "Reset sem presenca do DS18B20");
        return false;
    }

    barramento_escrever_byte(COMANDO_PULAR_ROM);
    barramento_escrever_byte(COMANDO_CONVERTER_T);
    vTaskDelay(pdMS_TO_TICKS(TEMPO_CONVERSAO_MS));

    if (!barramento_reset()) {
        ESP_LOGW(TAG, "Reset sem presenca do DS18B20 (pos-conversao)");
        return false;
    }

    barramento_escrever_byte(COMANDO_PULAR_ROM);
    barramento_escrever_byte(COMANDO_LER_SCRATCHPAD);

    uint8_t scratchpad[9];
    for (int i = 0; i < 9; i++) {
        scratchpad[i] = barramento_ler_byte();
    }

    if (crc8_dallas(scratchpad, 8) != scratchpad[8]) {
        ESP_LOGW(TAG, "CRC invalido no scratchpad do DS18B20");
        return false;
    }

    int16_t bruto = (int16_t)((scratchpad[1] << 8) | scratchpad[0]);
    *temperatura = bruto / 16.0f;
    return true;
}

#define BIT_WIFI_CONECTADO BIT0

static EventGroupHandle_t grupo_eventos_wifi;

static void ao_ocorrer_evento_wifi(void *contexto, esp_event_base_t base, int32_t id, void *dados)
{
    if (base == WIFI_EVENT && id == WIFI_EVENT_STA_START) {
        esp_wifi_connect();
    } else if (base == WIFI_EVENT && id == WIFI_EVENT_STA_DISCONNECTED) {
        ESP_LOGW(TAG, "Wi-Fi caiu, tentando reconectar...");
        esp_wifi_connect();
    } else if (base == IP_EVENT && id == IP_EVENT_STA_GOT_IP) {
        ip_event_got_ip_t *evento = (ip_event_got_ip_t *)dados;
        ESP_LOGI(TAG, "Wi-Fi conectado. IP da placa: " IPSTR, IP2STR(&evento->ip_info.ip));
        xEventGroupSetBits(grupo_eventos_wifi, BIT_WIFI_CONECTADO);
    }
}

static void wifi_iniciar(void)
{
    esp_err_t resultado = nvs_flash_init();
    if (resultado == ESP_ERR_NVS_NO_FREE_PAGES || resultado == ESP_ERR_NVS_NEW_VERSION_FOUND) {
        ESP_ERROR_CHECK(nvs_flash_erase());
        resultado = nvs_flash_init();
    }
    ESP_ERROR_CHECK(resultado);

    ESP_ERROR_CHECK(esp_netif_init());
    ESP_ERROR_CHECK(esp_event_loop_create_default());
    esp_netif_create_default_wifi_sta();

    wifi_init_config_t configuracao_inicial = WIFI_INIT_CONFIG_DEFAULT();
    ESP_ERROR_CHECK(esp_wifi_init(&configuracao_inicial));

    grupo_eventos_wifi = xEventGroupCreate();

    ESP_ERROR_CHECK(esp_event_handler_register(WIFI_EVENT, ESP_EVENT_ANY_ID, &ao_ocorrer_evento_wifi, NULL));
    ESP_ERROR_CHECK(esp_event_handler_register(IP_EVENT, IP_EVENT_STA_GOT_IP, &ao_ocorrer_evento_wifi, NULL));

    wifi_config_t configuracao_wifi = {
        .sta = {
            .ssid = WIFI_SSID,
            .password = WIFI_SENHA,
            .threshold.authmode = WIFI_AUTH_WPA_WPA2_PSK,
        },
    };

    ESP_ERROR_CHECK(esp_wifi_set_mode(WIFI_MODE_STA));
    ESP_ERROR_CHECK(esp_wifi_set_config(WIFI_IF_STA, &configuracao_wifi));
    ESP_ERROR_CHECK(esp_wifi_start());
}

static void wifi_aguardar_conexao(void)
{
    ESP_LOGI(TAG, "Conectando na rede %s ...", WIFI_SSID);
    xEventGroupWaitBits(grupo_eventos_wifi, BIT_WIFI_CONECTADO, pdFALSE, pdTRUE, portMAX_DELAY);
}

static void ao_ocorrer_evento_mqtt(void *contexto, esp_event_base_t base, int32_t id, void *dados)
{
    switch ((esp_mqtt_event_id_t)id) {
        case MQTT_EVENT_CONNECTED:
            ESP_LOGI(TAG, "Conectado ao broker MQTT");
            break;
        case MQTT_EVENT_DISCONNECTED:
            ESP_LOGW(TAG, "Desconectado do broker (o cliente tenta reconectar sozinho)");
            break;
        case MQTT_EVENT_ERROR:
            ESP_LOGE(TAG, "Erro no cliente MQTT");
            break;
        default:
            break;
    }
}

static esp_mqtt_client_handle_t mqtt_iniciar(void)
{
    esp_mqtt_client_config_t configuracao_mqtt = {
        .broker.address.uri = MQTT_URI,
    };

    esp_mqtt_client_handle_t cliente = esp_mqtt_client_init(&configuracao_mqtt);
    ESP_ERROR_CHECK(esp_mqtt_client_register_event(cliente, ESP_EVENT_ANY_ID, &ao_ocorrer_evento_mqtt, NULL));
    ESP_ERROR_CHECK(esp_mqtt_client_start(cliente));
    return cliente;
}

/* Monta o topico deste dispositivo a partir do MAC da placa. 
 * Formato: aquamonitor/<MAC>/temperatura */
static void montar_topico(char *destino, size_t tamanho)
{
    uint8_t mac[6];
    ESP_ERROR_CHECK(esp_read_mac(mac, ESP_MAC_WIFI_STA));
    snprintf(destino, tamanho, "aquamonitor/%02X%02X%02X%02X%02X%02X/temperatura",
             mac[0], mac[1], mac[2], mac[3], mac[4], mac[5]);
}

static void publicar_temperatura(esp_mqtt_client_handle_t cliente, const char *topico, float temperatura)
{
    char payload[64];
    snprintf(payload, sizeof(payload), "{\"temperatura\": %.2f}", temperatura);

    /* Tamanho 0 faz o cliente usar o strlen do payload; QoS 0 e sem retencao. */
    int resultado = esp_mqtt_client_publish(cliente, topico, payload, 0, 0, 0);

    if (resultado < 0) {
        ESP_LOGW(TAG, "Temperatura: %.2f C | nada publicado (sem conexao com o broker)", temperatura);
    } else {
        ESP_LOGI(TAG, "Temperatura: %.2f C | publicado em %s -> %s", temperatura, topico, payload);
    }
}

void app_main(void)
{
    barramento_iniciar();

    ESP_LOGI(TAG, "Procurando sensor DS18B20 no barramento 1-Wire, GPIO%d", PINO_ONEWIRE);

    uint64_t endereco = 0;
    if (!ds18b20_ler_endereco(&endereco)) {
        ESP_LOGE(TAG, "Nenhum DS18B20 encontrado. Verifique a fiacao e o resistor de pull-up de 4.7k.");
        return;
    }

    ESP_LOGI(TAG, "DS18B20 encontrado, endereco 0x%016llX", (unsigned long long)endereco);

    wifi_iniciar();
    wifi_aguardar_conexao();

    char topico[64];
    montar_topico(topico, sizeof(topico));
    ESP_LOGI(TAG, "Topico MQTT deste dispositivo: %s", topico);

    esp_mqtt_client_handle_t cliente_mqtt = mqtt_iniciar();

    while (1) {
        float temperatura = 0.0f;
        if (ds18b20_ler_temperatura(&temperatura)) {
            publicar_temperatura(cliente_mqtt, topico, temperatura);
        } else {
            ESP_LOGW(TAG, "Falha ao ler o DS18B20");
        }
        vTaskDelay(pdMS_TO_TICKS(INTERVALO_LEITURA_MS));
    }
}
