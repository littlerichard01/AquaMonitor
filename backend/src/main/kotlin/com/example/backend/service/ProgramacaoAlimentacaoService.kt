package com.example.backend.service

import com.example.backend.dto.ProgramacaoAlimentacaoRequest
import com.example.backend.dto.ProgramacaoAlimentacaoResponse
import com.example.backend.entity.ProgramacaoAlimentacao
import com.example.backend.exception.RegraNaoEncontradoException
import com.example.backend.repository.ProgramacaoAlimentacaoRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ProgramacaoAlimentacaoService(
    private val repository: ProgramacaoAlimentacaoRepository,
    private val aquarioService: AquarioService,
    private val lojaService: LojaService
) {

    fun listarTodosDaLoja(): List<ProgramacaoAlimentacaoResponse> {
        val lojaAutenticada = lojaService.buscarLojaAutenticada()
        return repository.findAllByLojaId(lojaAutenticada.id!!).map(ProgramacaoAlimentacaoResponse::de)
    }

    fun buscarPorIdDaLoja(id: Long): ProgramacaoAlimentacaoResponse {
        return ProgramacaoAlimentacaoResponse.de(buscarEntidadeDaLojaOuFalhar(id))
    }

    private fun buscarEntidadeDaLojaOuFalhar(id: Long): ProgramacaoAlimentacao {
        val lojaAutenticada = lojaService.buscarLojaAutenticada()
        return repository.findByIdAndLojaId(id, lojaAutenticada.id!!)
            ?: throw RegraNaoEncontradoException(
                "ProgramacaoAlimentacao com id $id nao foi encontrada na sua loja."
            )
    }

    @Transactional
    fun criar(request: ProgramacaoAlimentacaoRequest): ProgramacaoAlimentacaoResponse {
        val aquario = aquarioService.buscarEntidadeDaLojaOuFalhar(request.aquarioId)
        val entidade = ProgramacaoAlimentacao(
            horario = request.horario.trim(),
            descricao = request.descricao?.trim()?.ifBlank { null },
            ativo = request.ativo ?: true,
            aquario = aquario
        )
        return ProgramacaoAlimentacaoResponse.de(repository.save(entidade))
    }

    @Transactional
    fun atualizar(id: Long, request: ProgramacaoAlimentacaoRequest): ProgramacaoAlimentacaoResponse {
        val entidade = buscarEntidadeDaLojaOuFalhar(id)
        val aquario = aquarioService.buscarEntidadeDaLojaOuFalhar(request.aquarioId)

        entidade.horario = request.horario.trim()
        entidade.descricao = request.descricao?.trim()?.ifBlank { null }
        entidade.ativo = request.ativo ?: true
        entidade.aquario = aquario

        return ProgramacaoAlimentacaoResponse.de(repository.save(entidade))
    }

    @Transactional
    fun excluir(id: Long) {
        val entidade = buscarEntidadeDaLojaOuFalhar(id)
        repository.delete(entidade)
    }
}
