package projeto.integrador.sexto.data.repository

import projeto.integrador.sexto.data.dto.DispositivoIoTRequestDto
import projeto.integrador.sexto.data.dto.DispositivoIoTResponseDto
import projeto.integrador.sexto.data.remote.AquaMonitorApi
import projeto.integrador.sexto.data.remote.ResultadoApi
import projeto.integrador.sexto.di.ProvedorDependencias

class DispositivoIoTRepositorioRemoto(
    private val api: AquaMonitorApi = ProvedorDependencias.api
) {

    suspend fun listar(): ResultadoApi<List<DispositivoIoTResponseDto>> {
        return api.listarDispositivosIoT()
    }

    suspend fun buscarPorId(id: Long): ResultadoApi<DispositivoIoTResponseDto> {
        return api.buscarDispositivoIoT(id)
    }

    suspend fun criar(request: DispositivoIoTRequestDto): ResultadoApi<DispositivoIoTResponseDto> {
        return api.criarDispositivoIoT(request)
    }

    suspend fun atualizar(
        id: Long,
        request: DispositivoIoTRequestDto
    ): ResultadoApi<DispositivoIoTResponseDto> {
        return api.atualizarDispositivoIoT(id, request)
    }

    suspend fun apagar(id: Long): ResultadoApi<Unit> {
        return api.excluirDispositivoIoT(id)
    }
}
