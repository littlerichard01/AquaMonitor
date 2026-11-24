package projeto.integrador.sexto.ui.screens.configuracaotemperatura

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import projeto.integrador.sexto.data.dto.ConfiguracaoTemperaturaResponseDto
import projeto.integrador.sexto.data.remote.ResultadoApi
import projeto.integrador.sexto.data.repository.ConfiguracaoTemperaturaRepositorioRemoto
import projeto.integrador.sexto.di.ProvedorDependencias

class ConfiguracaoTemperaturaListagemViewModel(
    private val repositorio: ConfiguracaoTemperaturaRepositorioRemoto = ProvedorDependencias.configuracaoTemperaturaRepositorio
) {

    data class UiState(
        val configuracoes: List<ConfiguracaoTemperaturaResponseDto> = emptyList(),
        val busca: String = "",
        val carregando: Boolean = false,
        val erroGeral: String? = null
    ) {
        val configuracoesFiltradas: List<ConfiguracaoTemperaturaResponseDto>
            get() = if (busca.isBlank()) {
                configuracoes
            } else {
                val termo = busca.trim()
                configuracoes.filter { config ->
                    config.aquario.nome.contains(termo, ignoreCase = true) ||
                            config.temperaturaMinima.toString().contains(termo) ||
                            config.temperaturaMaxima.toString().contains(termo) ||
                            (if (config.ativo) "ativo" else "inativo").contains(termo, ignoreCase = true)
                }
            }
    }

    var uiState by mutableStateOf(UiState())
        private set

    private val scope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob())

    init {
        carregarConfiguracoes()
    }

    fun aoMudarBusca(valor: String) {
        uiState = uiState.copy(busca = valor)
    }

    fun carregarConfiguracoes() {
        if (uiState.carregando) return

        scope.launch {
            uiState = uiState.copy(
                carregando = true,
                erroGeral = null
            )

            when (val resultado = repositorio.listar()) {
                is ResultadoApi.Sucesso -> {
                    uiState = uiState.copy(
                        carregando = false,
                        configuracoes = resultado.dados
                    )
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
                    carregarConfiguracoes()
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