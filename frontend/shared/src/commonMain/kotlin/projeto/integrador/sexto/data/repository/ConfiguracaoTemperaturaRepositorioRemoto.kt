package projeto.integrador.sexto.data.repository

import projeto.integrador.sexto.data.dto.ConfiguracaoTemperaturaRequestDto
import projeto.integrador.sexto.data.dto.ConfiguracaoTemperaturaResponseDto
import projeto.integrador.sexto.data.remote.AquaMonitorApi
import projeto.integrador.sexto.data.remote.ResultadoApi
import projeto.integrador.sexto.di.ProvedorDependencias

class ConfiguracaoTemperaturaRepositorioRemoto(
    private val api: AquaMonitorApi = ProvedorDependencias.api
) {

    suspend fun listar(): ResultadoApi<List<ConfiguracaoTemperaturaResponseDto>> {
        return api.listarConfiguracoesTemperatura()
    }

    suspend fun buscarPorId(id: Long): ResultadoApi<ConfiguracaoTemperaturaResponseDto> {
        return api.buscarConfiguracaoTemperatura(id)
    }

    suspend fun criar(request: ConfiguracaoTemperaturaRequestDto): ResultadoApi<ConfiguracaoTemperaturaResponseDto> {
        return api.criarConfiguracaoTemperatura(request)
    }

    suspend fun atualizar(id: Long, request: ConfiguracaoTemperaturaRequestDto): ResultadoApi<ConfiguracaoTemperaturaResponseDto> {
        return api.atualizarConfiguracaoTemperatura(id, request)
    }

    suspend fun apagar(id: Long): ResultadoApi<Unit> {
        return api.excluirConfiguracaoTemperatura(id)
    }
}