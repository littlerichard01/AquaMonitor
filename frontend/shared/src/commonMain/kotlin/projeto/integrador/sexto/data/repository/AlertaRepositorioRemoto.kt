
package projeto.integrador.sexto.data.repository

import projeto.integrador.sexto.data.dto.AlertaRequestDto
import projeto.integrador.sexto.data.dto.AlertaResponseDto
import projeto.integrador.sexto.data.remote.AquaMonitorApi
import projeto.integrador.sexto.data.remote.ResultadoApi
import projeto.integrador.sexto.di.ProvedorDependencias

class AlertaRepositorioRemoto(
    private val api: AquaMonitorApi = ProvedorDependencias.api
) {
    suspend fun listar(): ResultadoApi<List<AlertaResponseDto>> {
        return api.listarAlertas()
    }

    suspend fun buscarPorId(id: Long): ResultadoApi<AlertaResponseDto> {
        return api.buscarAlerta(id)
    }

    suspend fun criar(
        request: AlertaRequestDto
    ): ResultadoApi<AlertaResponseDto> {
        return api.criarAlerta(request)
    }

    suspend fun atualizar(
        id: Long,
        request: AlertaRequestDto
    ): ResultadoApi<AlertaResponseDto> {
        return api.atualizarAlerta(id, request)
    }

    suspend fun apagar(id: Long): ResultadoApi<Unit> {
        return api.excluirAlerta(id)
    }
}
