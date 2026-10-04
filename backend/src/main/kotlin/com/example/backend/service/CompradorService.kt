package com.example.backend.service

import com.example.backend.dto.CompradorRequest
import com.example.backend.dto.CompradorResponse
import com.example.backend.entity.Comprador
import com.example.backend.exception.RegraNaoEncontradoException
import com.example.backend.repository.CompradorRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class CompradorService(
    private val repository: CompradorRepository,
    private val lojaService: LojaService
) {

    fun listarTodosDaLoja(): List<CompradorResponse> {
        val lojaAutenticada = lojaService.buscarLojaAutenticada()
        return repository.findAllByLojaId(lojaAutenticada.id!!).map(CompradorResponse::de)
    }

    fun buscarPorIdDaLoja(id: Long): CompradorResponse {
        return CompradorResponse.de(buscarEntidadeDaLojaOuFalhar(id))
    }

    fun buscarEntidadeDaLojaOuFalhar(id: Long): Comprador {
        val lojaAutenticada = lojaService.buscarLojaAutenticada()
        return repository.findByIdAndLojaId(id, lojaAutenticada.id!!)
            ?: throw RegraNaoEncontradoException("Comprador com id $id nao foi encontrado na sua loja.")
    }

    fun entidadePertenceALoja(id: Long): Boolean {
        val lojaAutenticada = lojaService.buscarLojaAutenticada()
        return repository.existsByIdAndLojaId(id, lojaAutenticada.id!!)
    }

    @Transactional
    fun criar(request: CompradorRequest): CompradorResponse {
        val lojaAutenticada = lojaService.buscarLojaAutenticada()

        val entidade = Comprador(
            nome = request.nome.trim(),
            cpf = request.cpf?.trim()?.replace("[^0-9]".toRegex(), "")?.ifBlank { null },
            email = request.email?.trim()?.lowercase()?.ifBlank { null },
            telefone = request.telefone?.trim()?.replace("[^0-9+]".toRegex(), "")?.ifBlank { null },
            observacoes = request.observacoes?.trim()?.ifBlank { null }
        )
        entidade.lojas.add(lojaAutenticada)
        lojaAutenticada.compradores.add(entidade)

        val salvo = repository.save(entidade)
        return CompradorResponse.de(salvo)
    }

    @Transactional
    fun atualizar(id: Long, request: CompradorRequest): CompradorResponse {
        val entidade = buscarEntidadeDaLojaOuFalhar(id)

        entidade.nome = request.nome.trim()
        entidade.cpf = request.cpf?.trim()?.replace("[^0-9]".toRegex(), "")?.ifBlank { null }
        entidade.email = request.email?.trim()?.lowercase()?.ifBlank { null }
        entidade.telefone = request.telefone?.trim()?.replace("[^0-9+]".toRegex(), "")?.ifBlank { null }
        entidade.observacoes = request.observacoes?.trim()?.ifBlank { null }

        return CompradorResponse.de(repository.save(entidade))
    }

    @Transactional
    fun excluir(id: Long) {
        val lojaAutenticada = lojaService.buscarLojaAutenticada()
        val entidade = buscarEntidadeDaLojaOuFalhar(id)

        lojaAutenticada.compradores.remove(entidade)
        entidade.lojas.remove(lojaAutenticada)

        if (entidade.lojas.isEmpty()) {
            repository.delete(entidade)
        }
    }
}
