package projeto.integrador.sexto.data.repository

import projeto.integrador.sexto.data.dto.LojaAtualizacaoRequestDto
import projeto.integrador.sexto.data.dto.LojaRequestDto
import projeto.integrador.sexto.data.dto.LojaResponseDto
import projeto.integrador.sexto.data.remote.AquaMonitorApi
import projeto.integrador.sexto.data.remote.ResultadoApi
import projeto.integrador.sexto.di.ProvedorDependencias

class LojaRepositorioRemoto(
    private val api: AquaMonitorApi = ProvedorDependencias.api
) {

    // A Loja nao possui endpoint de listagem no backend. So existe GET /api/lojas/perfil,
    // que devolve a loja autenticada. listar() mantem a mesma assinatura das outras
    // entidades devolvendo uma lista com essa unica loja.
    suspend fun listar(): ResultadoApi<List<LojaResponseDto>> {
        return when (val resultado = api.buscarPerfilLoja()) {
            is ResultadoApi.Sucesso -> ResultadoApi.Sucesso(listOf(resultado.dados))
            is ResultadoApi.Falha -> resultado
        }
    }

    suspend fun buscarPerfil(): ResultadoApi<LojaResponseDto> {
        return api.buscarPerfilLoja()
    }

    suspend fun criar(request: LojaRequestDto): ResultadoApi<LojaResponseDto> {
        return api.criarLoja(request)
    }

    suspend fun atualizar(id: Long, request: LojaAtualizacaoRequestDto): ResultadoApi<LojaResponseDto> {
        return api.atualizarLoja(id, request)
    }

    suspend fun apagar(id: Long): ResultadoApi<Unit> {
        return api.excluirLoja(id)
    }
}
