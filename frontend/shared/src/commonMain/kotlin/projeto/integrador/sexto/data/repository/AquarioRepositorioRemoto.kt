package projeto.integrador.sexto.data.repository

import projeto.integrador.sexto.data.dto.AquarioRequestDto
import projeto.integrador.sexto.data.dto.AquarioResponseDto
import projeto.integrador.sexto.data.remote.AquaMonitorApi
import projeto.integrador.sexto.data.remote.ResultadoApi
import projeto.integrador.sexto.di.ProvedorDependencias

class AquarioRepositorioRemoto(
    private val api: AquaMonitorApi = ProvedorDependencias.api
) {

    suspend fun listar(): ResultadoApi<List<AquarioResponseDto>> {
        return api.listarAquarios()
    }

    suspend fun buscarPorId(id: Long): ResultadoApi<AquarioResponseDto> {
        return api.buscarAquario(id)
    }

    suspend fun criar(request: AquarioRequestDto): ResultadoApi<AquarioResponseDto> {
        return api.criarAquario(request)
    }

    suspend fun atualizar(id: Long, request: AquarioRequestDto): ResultadoApi<AquarioResponseDto> {
        return api.atualizarAquario(id, request)
    }

    suspend fun apagar(id: Long): ResultadoApi<Unit> {
        return api.excluirAquario(id)
    }
}
