package com.example.backend.mqtt

import com.example.backend.service.LeituraTemperaturaService
import jakarta.annotation.PostConstruct
import jakarta.annotation.PreDestroy
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken
import org.eclipse.paho.client.mqttv3.MqttCallback
import org.eclipse.paho.client.mqttv3.MqttClient
import org.eclipse.paho.client.mqttv3.MqttConnectOptions
import org.eclipse.paho.client.mqttv3.MqttMessage
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import tools.jackson.databind.ObjectMapper
import java.math.BigDecimal
import java.nio.charset.StandardCharsets

/**
 * Escuta o broker MQTT e transforma cada leitura publicada pelo ESP32 em uma
 * LeituraTemperatura no banco.
 *
 * Contrato esperado:
 *  - topico igual ao campo mqttTopic de um DispositivoIoT cadastrado
 *  - payload JSON no formato {"temperatura": 24.56}
 *
 * A conexao roda em background (o cliente Paho usa threads proprias), por isso
 * nao bloqueia a aplicacao. Se o broker estiver fora do ar na subida, apenas
 * registra um aviso e segue; o Paho tenta reconectar sozinho.
 */
@Component
class MqttTemperaturaListener(
    private val leituraTemperaturaService: LeituraTemperaturaService,
    private val objectMapper: ObjectMapper,
    @Value("\${mqtt.habilitado:true}") private val habilitado: Boolean,
    @Value("\${mqtt.broker.url:tcp://localhost:1883}") private val brokerUrl: String,
    @Value("\${mqtt.client.id:aquamonitor-backend}") private val clientId: String,
    @Value("\${mqtt.topico:aquamonitor/#}") private val topico: String
) : MqttCallback {

    private val log = LoggerFactory.getLogger(javaClass)

    private var cliente: MqttClient? = null

    @PostConstruct
    fun conectar() {
        if (!habilitado) {
            log.info("Listener MQTT desabilitado (mqtt.habilitado=false).")
            return
        }
        try {
            val novoCliente = MqttClient(brokerUrl, clientId, MemoryPersistence())
            novoCliente.setCallback(this)

            val opcoes = MqttConnectOptions().apply {
                isAutomaticReconnect = true
                isCleanSession = true
                connectionTimeout = 10
            }

            novoCliente.connect(opcoes)
            novoCliente.subscribe(topico)

            cliente = novoCliente
            log.info("Listener MQTT conectado em {} e assinando o topico {}", brokerUrl, topico)
        } catch (e: Exception) {
            log.error("Nao foi possivel conectar ao broker MQTT em {}: {}", brokerUrl, e.message)
        }
    }

    @PreDestroy
    fun desconectar() {
        try {
            cliente?.let { atual ->
                if (atual.isConnected) {
                    atual.disconnect()
                }
                atual.close()
            }
        } catch (e: Exception) {
            log.warn("Erro ao desconectar do broker MQTT: {}", e.message)
        }
    }

    override fun messageArrived(topicoRecebido: String, mensagem: MqttMessage) {
        val payload = String(mensagem.payload, StandardCharsets.UTF_8)
        try {
            val temperatura = extrairTemperatura(payload)
            if (temperatura == null) {
                log.warn("Mensagem ignorada (campo 'temperatura' ausente) em {}: {}", topicoRecebido, payload)
                return
            }

            val registrada = leituraTemperaturaService.registrarLeituraPorTopicoMqtt(topicoRecebido, temperatura)
            if (registrada) {
                log.info("Leitura MQTT registrada: {} C (topico {})", temperatura, topicoRecebido)
            } else {
                log.warn(
                    "Leitura descartada: nenhum DispositivoIoT com mqttTopic '{}' alocado a um aquario.",
                    topicoRecebido
                )
            }
        } catch (e: Exception) {
            log.error("Falha ao processar mensagem MQTT do topico {}: {}", topicoRecebido, e.message)
        }
    }

    override fun connectionLost(cause: Throwable?) {
        log.warn("Conexao com o broker MQTT perdida: {}", cause?.message)
    }

    override fun deliveryComplete(token: IMqttDeliveryToken?) {
        // Este cliente apenas assina, nao publica.
    }

    /** Le o campo "temperatura" do payload JSON. Retorna null se ausente ou invalido. */
    private fun extrairTemperatura(payload: String): BigDecimal? {
        val dados = objectMapper.readValue(payload, Map::class.java)
        val numero = dados["temperatura"] as? Number ?: return null
        return BigDecimal(numero.toString())
    }
}
