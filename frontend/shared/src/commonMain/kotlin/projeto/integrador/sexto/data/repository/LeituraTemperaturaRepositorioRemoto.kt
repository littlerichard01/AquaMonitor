package projeto.integrador.sexto.data.repository

import projeto.integrador.sexto.data.dto.LeituraTemperaturaRequestDto
import projeto.integrador.sexto.data.dto.LeituraTemperaturaResponseDto
import projeto.integrador.sexto.data.remote.AquaMonitorApi
import projeto.integrador.sexto.data.remote.ResultadoApi
import projeto.integrador.sexto.di.ProvedorDependencias

class LeituraTemperaturaRepositorioRemoto(
    private val api: AquaMonitorApi = ProvedorDependencias.api
) {

    suspend fun listar(): ResultadoApi<List<LeituraTemperaturaResponseDto>> {
        return api.listarLeiturasTemperatura()
    }

    suspend fun buscarPorId(id: Long): ResultadoApi<LeituraTemperaturaResponseDto> {
        return api.buscarLeituraTemperatura(id)
    }

    suspend fun listarPorAquario(aquarioId: Long): ResultadoApi<List<LeituraTemperaturaResponseDto>> {
        return api.listarLeiturasPorAquario(aquarioId)
    }

    suspend fun criar(request: LeituraTemperaturaRequestDto): ResultadoApi<LeituraTemperaturaResponseDto> {
        return api.criarLeituraTemperatura(request)
    }

    suspend fun atualizar(id: Long, request: LeituraTemperaturaRequestDto): ResultadoApi<LeituraTemperaturaResponseDto> {
        return api.atualizarLeituraTemperatura(id, request)
    }

    suspend fun apagar(id: Long): ResultadoApi<Unit> {
        return api.excluirLeituraTemperatura(id)
    }
}