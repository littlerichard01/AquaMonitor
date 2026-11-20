package projeto.integrador.sexto.data.repository

import projeto.integrador.sexto.data.dto.VendaRequestDto
import projeto.integrador.sexto.data.dto.VendaResponseDto
import projeto.integrador.sexto.data.remote.AquaMonitorApi
import projeto.integrador.sexto.data.remote.ResultadoApi
import projeto.integrador.sexto.di.ProvedorDependencias

class VendaRepositorioRemoto(
    private val api: AquaMonitorApi = ProvedorDependencias.api
) {

    suspend fun listar(): ResultadoApi<List<VendaResponseDto>> {
        return api.listarVendas()
    }

    suspend fun buscarPorId(id: Long): ResultadoApi<VendaResponseDto> {
        return api.buscarVenda(id)
    }

    suspend fun criar(request: VendaRequestDto): ResultadoApi<VendaResponseDto> {
        return api.criarVenda(request)
    }

    suspend fun atualizar(id: Long, request: VendaRequestDto): ResultadoApi<VendaResponseDto> {
        return api.atualizarVenda(id, request)
    }

    suspend fun apagar(id: Long): ResultadoApi<Unit> {
        return api.excluirVenda(id)
    }
}
