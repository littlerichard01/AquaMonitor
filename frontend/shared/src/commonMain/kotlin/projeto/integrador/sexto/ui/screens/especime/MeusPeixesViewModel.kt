package projeto.integrador.sexto.ui.screens.especime

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import projeto.integrador.sexto.data.dto.AquarioResponseDto
import projeto.integrador.sexto.data.dto.EspecieResponseDto
import projeto.integrador.sexto.data.dto.EspecimeResponseDto
import projeto.integrador.sexto.data.remote.ResultadoApi
import projeto.integrador.sexto.data.repository.EspecimeRepositorioRemoto
import projeto.integrador.sexto.data.remote.AquaMonitorApi
import projeto.integrador.sexto.di.ProvedorDependencias

class MeusPeixesViewModel(
    private val repositorio: EspecimeRepositorioRemoto =
        ProvedorDependencias.especimeRepositorio,
    private val api: AquaMonitorApi = ProvedorDependencias.api
) {

    data class UiState(
        val especimes: List<EspecimeResponseDto> = emptyList(),
        val especies: List<EspecieResponseDto> = emptyList(),
        val aquarios: List<AquarioResponseDto> = emptyList(),
        val busca: String = "",
        val carregando: Boolean = false,
        val erroGeral: String? = null
    ) {
        val especimesFiltrados: List<EspecimeResponseDto>
            get() {
                val termo = busca.trim()
                if (termo.isBlank()) return especimes

                return especimes.filter { especime ->
                    especime.identificacao.contains(termo, ignoreCase = true) ||
                        especies.firstOrNull { it.id == especime.especieId }
                            ?.nomePopular?.contains(termo, ignoreCase = true) == true ||
                        aquarios.firstOrNull { it.id == especime.aquarioId }
                            ?.nome?.contains(termo, ignoreCase = true) == true ||
                        especime.status.contains(termo, ignoreCase = true)
                }
            }
    }

    var uiState by mutableStateOf(UiState())
        private set

    private val scope =
        CoroutineScope(Dispatchers.Main.immediate + SupervisorJob())

    init {
        carregarEspecimes()
    }

    fun aoMudarBusca(valor: String) {
        uiState = uiState.copy(busca = valor)
    }

    fun nomeEspecie(especime: EspecimeResponseDto): String {
        return uiState.especies.firstOrNull { it.id == especime.especieId }
            ?.nomePopular ?: "Espécie #${especime.especieId}"
    }

    fun nomeAquario(especime: EspecimeResponseDto): String {
        val id = especime.aquarioId ?: return "Sem aquário"
        return uiState.aquarios.firstOrNull { it.id == id }?.nome
            ?: "Aquário #$id"
    }

    fun carregarEspecimes() {
        if (uiState.carregando) return

        scope.launch {
            uiState = uiState.copy(carregando = true, erroGeral = null)

            when (val resultado = repositorio.listar()) {
                is ResultadoApi.Sucesso -> {
                    when (val resultadoEspecies = api.listarEspecies()) {
                        is ResultadoApi.Sucesso -> {
                            when (val resultadoAquarios = api.listarAquarios()) {
                                is ResultadoApi.Sucesso -> {
                                    uiState = uiState.copy(
                                        carregando = false,
                                        especimes = resultado.dados,
                                        especies = resultadoEspecies.dados,
                                        aquarios = resultadoAquarios.dados
                                    )
                                }

                                is ResultadoApi.Falha -> {
                                    uiState = uiState.copy(
                                        carregando = false,
                                        erroGeral = resultadoAquarios.mensagem
                                    )
                                }
                            }
                        }

                        is ResultadoApi.Falha -> {
                            uiState = uiState.copy(
                                carregando = false,
                                erroGeral = resultadoEspecies.mensagem
                            )
                        }
                    }
                }

                is ResultadoApi.Falha -> {
                    uiState = uiState.copy(
                        carregando = false,
                        erroGeral = resultado.mensagem
                    )
                }
            }
        }
    }

    fun apagar(id: Long) {
        if (uiState.carregando) return

        scope.launch {
            uiState = uiState.copy(carregando = true, erroGeral = null)

            when (val resultado = repositorio.apagar(id)) {
                is ResultadoApi.Sucesso -> {
                    uiState = uiState.copy(carregando = false)
                    carregarEspecimes()
                }

                is ResultadoApi.Falha -> {
                    uiState = uiState.copy(
                        carregando = false,
                        erroGeral = resultado.mensagem
                    )
                }
            }
        }
    }

    fun onCleared() {
        scope.cancel()
    }
}
