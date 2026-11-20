package com.example.backend.service

import com.example.backend.entity.StatusDispositivo
import com.example.backend.repository.DispositivoIoTRepository
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Component
class DispositivoStatusScheduler(
    private val dispositivoIoTRepository: DispositivoIoTRepository,
    @Value("\${monitoramento.dispositivo.offline.minutos}") private val offlineMinutos: Long
) {

    private val log = LoggerFactory.getLogger(javaClass)

    @Scheduled(fixedDelayString = "\${monitoramento.dispositivo.verificacao.ms}")
    @Transactional
    fun marcarDispositivosOffline() {
        val limite = LocalDateTime.now().minusMinutes(offlineMinutos)
        val semComunicacao = dispositivoIoTRepository.buscarOnlineSemComunicacaoDesde(
            status = StatusDispositivo.ONLINE,
            limite = limite
        )

        if (semComunicacao.isEmpty()) return

        semComunicacao.forEach { dispositivo ->
            dispositivo.status = StatusDispositivo.OFFLINE
            dispositivoIoTRepository.save(dispositivo)
            log.warn(
                "DispositivoIoT {} marcado como OFFLINE: sem comunicacao desde {}.",
                dispositivo.id, dispositivo.ultimaComunicacao
            )
        }
    }
}
