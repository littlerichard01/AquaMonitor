package com.example.backend.service

import com.example.backend.entity.Alerta
import com.example.backend.entity.Aquario
import com.example.backend.entity.SeveridadeAlerta
import com.example.backend.entity.TipoAlerta
import com.example.backend.repository.AlertaRepository
import com.example.backend.repository.ConfiguracaoTemperaturaRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal

@Service
class AlertaAutomaticoService(
    private val alertaRepository: AlertaRepository,
    private val configuracaoTemperaturaRepository: ConfiguracaoTemperaturaRepository
) {

    companion object {
        private val DESVIO_ATE_BAIXA = BigDecimal("1.0")
        private val DESVIO_ATE_MEDIA = BigDecimal("3.0")
    }

    private val log = LoggerFactory.getLogger(javaClass)

    @Transactional
    fun avaliarTemperatura(aquario: Aquario, temperatura: BigDecimal) {
        val aquarioId = aquario.id ?: return

        val configuracao = configuracaoTemperaturaRepository.findByAquarioId(aquarioId) ?: return
        if (!configuracao.ativo) return

        val abaixo = temperatura < configuracao.temperaturaMinima
        val acima = temperatura > configuracao.temperaturaMaxima
        val foraDaFaixa = abaixo || acima

        val alertaAtivo = alertaRepository.findFirstByAquarioIdAndTipoAndAtivoTrue(aquarioId, TipoAlerta.TEMPERATURA)

        if (foraDaFaixa && alertaAtivo == null) {
            val desvio = if (abaixo) {
                configuracao.temperaturaMinima - temperatura
            } else {
                temperatura - configuracao.temperaturaMaxima
            }

            alertaRepository.save(
                Alerta(
                    tipo = TipoAlerta.TEMPERATURA,
                    severidade = classificarSeveridade(desvio),
                    aquario = aquario
                )
            )
            log.warn(
                "Alerta TEMPERATURA criado: aquario {} com {} C fora da faixa {}-{}.",
                aquarioId, temperatura, configuracao.temperaturaMinima, configuracao.temperaturaMaxima
            )
        } else if (!foraDaFaixa && alertaAtivo != null) {
            alertaAtivo.ativo = false
            alertaRepository.save(alertaAtivo)
            log.info("Alerta TEMPERATURA do aquario {} desativado: {} C voltou a faixa.", aquarioId, temperatura)
        }
    }

    private fun classificarSeveridade(desvio: BigDecimal): SeveridadeAlerta = when {
        desvio <= DESVIO_ATE_BAIXA -> SeveridadeAlerta.BAIXA
        desvio <= DESVIO_ATE_MEDIA -> SeveridadeAlerta.MEDIA
        else -> SeveridadeAlerta.ALTA
    }
}
