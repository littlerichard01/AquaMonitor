package projeto.integrador.sexto.data.repository

import projeto.integrador.sexto.data.dto.ProgramacaoAlimentacaoRequestDto
import projeto.integrador.sexto.data.dto.ProgramacaoAlimentacaoResponseDto
import projeto.integrador.sexto.data.remote.AquaMonitorApi
import projeto.integrador.sexto.data.remote.ResultadoApi
import projeto.integrador.sexto.di.ProvedorDependencias

class ProgramacaoAlimentacaoRepositorioRemoto(
    private val api: AquaMonitorApi = ProvedorDependencias.api
) {

    suspend fun listar(): ResultadoApi<List<ProgramacaoAlimentacaoResponseDto>> {
        return api.listarProgramacoesAlimentacao()
    }

    suspend fun buscarPorId(id: Long): ResultadoApi<ProgramacaoAlimentacaoResponseDto> {
        return api.buscarProgramacaoAlimentacao(id)
    }

    suspend fun criar(request: ProgramacaoAlimentacaoRequestDto): ResultadoApi<ProgramacaoAlimentacaoResponseDto> {
        return api.criarProgramacaoAlimentacao(request)
    }

    suspend fun atualizar(id: Long, request: ProgramacaoAlimentacaoRequestDto): ResultadoApi<ProgramacaoAlimentacaoResponseDto> {
        return api.atualizarProgramacaoAlimentacao(id, request)
    }

    suspend fun apagar(id: Long): ResultadoApi<Unit> {
        return api.excluirProgramacaoAlimentacao(id)
    }
}
