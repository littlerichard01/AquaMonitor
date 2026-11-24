package projeto.integrador.sexto.ui.screens.especie

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import projeto.integrador.sexto.data.dto.EspecieResponseDto
import projeto.integrador.sexto.data.remote.ResultadoApi
import projeto.integrador.sexto.data.repository.EspecieRepositorioRemoto
import projeto.integrador.sexto.di.ProvedorDependencias

class MinhasEspeciesViewModel(
    private val repositorio: EspecieRepositorioRemoto = ProvedorDependencias.especieRepositorio
) {

    data class UiState(
        val especies: List<EspecieResponseDto> = emptyList(),
        val busca: String = "",
        val carregando: Boolean = false,
        val erroGeral: String? = null
    ) {
        val especiesFiltradas: List<EspecieResponseDto>
            get() = if (busca.isBlank()) {
                especies
            } else {
                val termo = busca.trim()
                especies.filter { especie ->
                    especie.nomePopular.contains(termo, ignoreCase = true) ||
                            (especie.nomeCientifico?.contains(termo, ignoreCase = true) == true) ||
                            especie.tipo.contains(termo, ignoreCase = true) ||
                            (especie.descricao?.contains(termo, ignoreCase = true) == true)
                }
            }
    }

    var uiState by mutableStateOf(UiState())
        private set

    private val scope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob())

    init {
        carregarEspecies()
    }

    fun aoMudarBusca(valor: String) {
        uiState = uiState.copy(busca = valor)
    }

    fun carregarEspecies() {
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
                        especies = resultado.dados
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
                    carregarEspecies()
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