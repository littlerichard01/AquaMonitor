package projeto.integrador.sexto.data.repository

import projeto.integrador.sexto.data.dto.CompradorRequestDto
import projeto.integrador.sexto.data.dto.CompradorResponseDto
import projeto.integrador.sexto.data.remote.AquaMonitorApi
import projeto.integrador.sexto.data.remote.ResultadoApi
import projeto.integrador.sexto.di.ProvedorDependencias

class CompradorRepositorioRemoto(
    private val api: AquaMonitorApi = ProvedorDependencias.api
) {

    suspend fun listar(): ResultadoApi<List<CompradorResponseDto>> {
        return api.listarCompradores()
    }

    suspend fun buscarPorId(id: Long): ResultadoApi<CompradorResponseDto> {
        return api.buscarComprador(id)
    }

    suspend fun criar(request: CompradorRequestDto): ResultadoApi<CompradorResponseDto> {
        return api.criarComprador(request)
    }

    suspend fun atualizar(id: Long, request: CompradorRequestDto): ResultadoApi<CompradorResponseDto> {
        return api.atualizarComprador(id, request)
    }

    suspend fun apagar(id: Long): ResultadoApi<Unit> {
        return api.excluirComprador(id)
    }
}
