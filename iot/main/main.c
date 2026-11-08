/*
 * AquaMonitor - leitura de temperatura com DS18B20 (ESP32)
 *
 * O protocolo 1-Wire e gerado por software (bit-bang) usando apenas GPIO e
 * atrasos em microssegundos. Assim o firmware roda tanto em hardware real
 * quanto no simulador Wokwi, sem depender do periferico RMT.
 */

#include <stdio.h>
#include <stdint.h>
#include <stdbool.h>
#include "freertos/FreeRTOS.h"
#include "freertos/task.h"
#include "driver/gpio.h"
#include "esp_rom_sys.h"
#include "esp_log.h"

#define PINO_ONEWIRE 13

#define TEMPO_CONVERSAO_MS 800
#define INTERVALO_LEITURA_MS 1250

#define COMANDO_LER_ROM 0x33
#define COMANDO_PULAR_ROM 0xCC
#define COMANDO_CONVERTER_T 0x44
#define COMANDO_LER_SCRATCHPAD 0xBE

/* Temporizacao do barramento 1-Wire, em microssegundos */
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

/* CRC8 Dallas/Maxim, usado pelo DS18B20 */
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

    while (1) {
        float temperatura = 0.0f;
        if (ds18b20_ler_temperatura(&temperatura)) {
            ESP_LOGI(TAG, "Temperatura: %.2f C", temperatura);
        } else {
            ESP_LOGW(TAG, "Falha ao ler o DS18B20");
        }
        vTaskDelay(pdMS_TO_TICKS(INTERVALO_LEITURA_MS));
    }
}
