package com.example.backend.service

import com.example.backend.dto.EspecimeRequest
import com.example.backend.dto.EspecimeResponse
import com.example.backend.entity.Especime
import com.example.backend.entity.StatusEspecime
import com.example.backend.exception.ErroValidacaoException
import com.example.backend.exception.RegraNaoEncontradoException
import com.example.backend.repository.EspecieRepository
import com.example.backend.repository.EspecimeRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDate

@Service
class EspecimeService(
    private val repository: EspecimeRepository,
    private val especieRepository: EspecieRepository,
    private val aquarioService: AquarioService,
    private val lojaService: LojaService
) {

    fun listarTodosDaLoja(): List<EspecimeResponse> {
        val lojaAutenticada = lojaService.buscarLojaAutenticada()
        return repository.findAllByLojaId(lojaAutenticada.id!!).map(EspecimeResponse::de)
    }

    fun buscarPorIdDaLoja(id: Long): EspecimeResponse {
        return EspecimeResponse.de(buscarEntidadeDaLojaOuFalhar(id))
    }

    fun buscarEntidadeDaLojaOuFalhar(id: Long): Especime {
        val lojaAutenticada = lojaService.buscarLojaAutenticada()
        return repository.findByIdAndLojaId(id, lojaAutenticada.id!!)
            ?: throw RegraNaoEncontradoException("Especime com id $id nao foi encontrado na sua loja.")
    }

    fun entidadePertenceALoja(id: Long): Boolean {
        val lojaAutenticada = lojaService.buscarLojaAutenticada()
        return repository.existsByIdAndLojaId(id, lojaAutenticada.id!!)
    }

    @Transactional
    fun criar(request: EspecimeRequest): EspecimeResponse {
        val lojaAutenticada = lojaService.buscarLojaAutenticada()
        validarRequest(
            identificacao = request.identificacao,
            preco = request.preco,
            especieId = request.especieId,
            aquarioId = request.aquarioId,
            dataEntrada = request.dataEntrada
        )

        if (repository.existsByIdentificacao(request.identificacao.trim())) {
            throw ErroValidacaoException("Ja existe um especime com esta identificacao.")
        }

        val especie = especieRepository.findById(request.especieId).orElseThrow {
            RegraNaoEncontradoException("Especie com id ${request.especieId} nao existe.")
        }
        val aquario = request.aquarioId?.let(aquarioService::buscarEntidadeDaLojaOuFalhar)

        val entidade = Especime(
            identificacao = request.identificacao.trim(),
            preco = request.preco,
            status = request.status ?: StatusEspecime.DISPONIVEL,
            observacoes = request.observacoes?.trim()?.ifBlank { null },
            dataEntrada = request.dataEntrada ?: LocalDate.now(),
            especie = especie,
            aquario = aquario,
            loja = lojaAutenticada
        )

        return EspecimeResponse.de(repository.save(entidade))
    }

    @Transactional
    fun atualizar(id: Long, request: EspecimeRequest): EspecimeResponse {
        validarRequest(
            identificacao = request.identificacao,
            preco = request.preco,
            especieId = request.especieId,
            aquarioId = request.aquarioId,
            dataEntrada = request.dataEntrada
        )
        val entidade = buscarEntidadeDaLojaOuFalhar(id)

        val identificacaoNova = request.identificacao.trim()
        if (repository.existsByIdentificacaoAndIdNot(identificacaoNova, id)) {
            throw ErroValidacaoException("Ja existe outro especime com esta identificacao.")
        }

        val especie = especieRepository.findById(request.especieId).orElseThrow {
            RegraNaoEncontradoException("Especie com id ${request.especieId} nao existe.")
        }
        val aquario = request.aquarioId?.let(aquarioService::buscarEntidadeDaLojaOuFalhar)

        entidade.identificacao = identificacaoNova
        entidade.preco = request.preco
        entidade.status = request.status ?: StatusEspecime.DISPONIVEL
        entidade.observacoes = request.observacoes?.trim()?.ifBlank { null }
        entidade.dataEntrada = request.dataEntrada ?: LocalDate.now()
        entidade.especie = especie
        entidade.aquario = aquario

        return EspecimeResponse.de(repository.save(entidade))
    }

    @Transactional
    fun excluir(id: Long) {
        val entidade = buscarEntidadeDaLojaOuFalhar(id)
        repository.delete(entidade)
    }

    private fun validarRequest(
        identificacao: String,
        preco: BigDecimal,
        especieId: Long,
        aquarioId: Long?,
        dataEntrada: LocalDate?
    ) {
        if (identificacao.isBlank()) {
            throw ErroValidacaoException("Identificacao nao pode ser vazia.")
        }
        if (preco.compareTo(BigDecimal.ZERO) <= 0) {
            throw ErroValidacaoException("Preco do especime deve ser maior que zero.")
        }
        if (aquarioId != null && !aquarioService.entidadePertenceALoja(aquarioId)) {
            throw ErroValidacaoException("Aquario com id $aquarioId nao pertence a sua loja.")
        }
        if (dataEntrada != null && dataEntrada.isAfter(LocalDate.now())) {
            throw ErroValidacaoException("Data de entrada nao pode ser no futuro.")
        }
    }
}
