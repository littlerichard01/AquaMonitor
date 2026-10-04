package com.example.backend.service

import com.example.backend.dto.DispositivoIoTRequest
import com.example.backend.dto.DispositivoIoTResponse
import com.example.backend.entity.DispositivoIoT
import com.example.backend.entity.StatusDispositivo
import com.example.backend.exception.ErroValidacaoException
import com.example.backend.exception.RegraNaoEncontradoException
import com.example.backend.repository.DispositivoIoTRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class DispositivoIoTService(
    private val repository: DispositivoIoTRepository,
    private val aquarioService: AquarioService,
    private val lojaService: LojaService
) {

    fun listarTodosDaLoja(): List<DispositivoIoTResponse> {
        val lojaAutenticada = lojaService.buscarLojaAutenticada()
        return repository.findAllByLojaId(lojaAutenticada.id!!).map(DispositivoIoTResponse::de)
    }

    fun buscarPorIdDaLoja(id: Long): DispositivoIoTResponse {
        return DispositivoIoTResponse.de(buscarEntidadeDaLojaOuFalhar(id))
    }

    private fun buscarEntidadeDaLojaOuFalhar(id: Long): DispositivoIoT {
        val lojaAutenticada = lojaService.buscarLojaAutenticada()
        return repository.findByIdAndLojaId(id, lojaAutenticada.id!!)
            ?: throw RegraNaoEncontradoException(
                "DispositivoIoT com id $id nao foi encontrado (ou nao esta alocado a nenhum aquario da sua loja)."
            )
    }

    fun entidadePertenceALoja(id: Long): Boolean {
        val lojaAutenticada = lojaService.buscarLojaAutenticada()
        return repository.existsByIdAndLojaId(id, lojaAutenticada.id!!)
    }

    @Transactional
    fun criar(request: DispositivoIoTRequest): DispositivoIoTResponse {
        val identificacaoNova = request.identificacao.trim()
        if (repository.existsByIdentificacao(identificacaoNova)) {
            throw ErroValidacaoException("Ja existe um dispositivo com esta identificacao (MAC).")
        }

        val aquario = request.aquarioId?.let(aquarioService::buscarEntidadeDaLojaOuFalhar)
        if (request.aquarioId != null && aquario == null) {
            throw ErroValidacaoException("Aquario com id ${request.aquarioId} nao pertence a sua loja.")
        }

        val entidade = DispositivoIoT(
            nome = request.nome.trim(),
            identificacao = identificacaoNova,
            mqttTopic = request.mqttTopic.trim(),
            status = request.status ?: StatusDispositivo.OFFLINE,
            ultimaComunicacao = null,
            aquario = aquario
        )
        return DispositivoIoTResponse.de(repository.save(entidade))
    }

    @Transactional
    fun atualizar(id: Long, request: DispositivoIoTRequest): DispositivoIoTResponse {
        val entidade = buscarEntidadeDaLojaOuFalhar(id)

        val identificacaoNova = request.identificacao.trim()
        if (repository.existsByIdentificacaoAndIdNot(identificacaoNova, id)) {
            throw ErroValidacaoException("Ja existe outro dispositivo com esta identificacao (MAC).")
        }

        val aquario = request.aquarioId?.let(aquarioService::buscarEntidadeDaLojaOuFalhar)
        if (request.aquarioId != null && aquario == null) {
            throw ErroValidacaoException("Aquario com id ${request.aquarioId} nao pertence a sua loja.")
        }

        entidade.nome = request.nome.trim()
        entidade.identificacao = identificacaoNova
        entidade.mqttTopic = request.mqttTopic.trim()
        entidade.status = request.status ?: StatusDispositivo.OFFLINE
        entidade.aquario = aquario

        return DispositivoIoTResponse.de(repository.save(entidade))
    }

    @Transactional
    fun excluir(id: Long) {
        val entidade = buscarEntidadeDaLojaOuFalhar(id)
        repository.delete(entidade)
    }
}
