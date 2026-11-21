package projeto.integrador.sexto.data.repository

import projeto.integrador.sexto.data.dto.EspecieRequestDto
import projeto.integrador.sexto.data.dto.EspecieResponseDto
import projeto.integrador.sexto.data.remote.AquaMonitorApi
import projeto.integrador.sexto.data.remote.ResultadoApi
import projeto.integrador.sexto.di.ProvedorDependencias

class EspecieRepositorioRemoto(
    private val api: AquaMonitorApi = ProvedorDependencias.api
) {

    suspend fun listar(): ResultadoApi<List<EspecieResponseDto>> {
        return api.listarEspecies()
    }

    suspend fun buscarPorId(id: Long): ResultadoApi<EspecieResponseDto> {
        return api.buscarEspecie(id)
    }

    suspend fun criar(request: EspecieRequestDto): ResultadoApi<EspecieResponseDto> {
        return api.criarEspecie(request)
    }

    suspend fun atualizar(id: Long, request: EspecieRequestDto): ResultadoApi<EspecieResponseDto> {
        return api.atualizarEspecie(id, request)
    }

    suspend fun apagar(id: Long): ResultadoApi<Unit> {
        return api.excluirEspecie(id)
    }
}
