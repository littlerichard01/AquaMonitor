
package projeto.integrador.sexto.data.repository

import projeto.integrador.sexto.data.dto.EspecimeRequestDto
import projeto.integrador.sexto.data.dto.EspecimeResponseDto
import projeto.integrador.sexto.data.remote.AquaMonitorApi
import projeto.integrador.sexto.data.remote.ResultadoApi
import projeto.integrador.sexto.di.ProvedorDependencias

class EspecimeRepositorioRemoto(
    private val api: AquaMonitorApi = ProvedorDependencias.api
) {
    suspend fun listar(): ResultadoApi<List<EspecimeResponseDto>> {
        return api.listarEspecimes()
    }

    suspend fun buscarPorId(id: Long): ResultadoApi<EspecimeResponseDto> {
        return api.buscarEspecime(id)
    }

    suspend fun criar(
        request: EspecimeRequestDto
    ): ResultadoApi<EspecimeResponseDto> {
        return api.criarEspecime(request)
    }

    suspend fun atualizar(
        id: Long,
        request: EspecimeRequestDto
    ): ResultadoApi<EspecimeResponseDto> {
        return api.atualizarEspecime(id, request)
    }

    suspend fun apagar(id: Long): ResultadoApi<Unit> {
        return api.excluirEspecime(id)
    }
}
