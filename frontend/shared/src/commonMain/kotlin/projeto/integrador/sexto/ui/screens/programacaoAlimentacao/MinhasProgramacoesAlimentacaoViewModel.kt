package projeto.integrador.sexto.ui.screens.programacaoAlimentacao

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import projeto.integrador.sexto.data.dto.ProgramacaoAlimentacaoResponseDto
import projeto.integrador.sexto.data.remote.ResultadoApi
import projeto.integrador.sexto.data.repository.ProgramacaoAlimentacaoRepositorioRemoto
import projeto.integrador.sexto.di.ProvedorDependencias

class MinhasProgramacoesAlimentacaoViewModel(
    private val repositorio: ProgramacaoAlimentacaoRepositorioRemoto =
        ProvedorDependencias.programacaoAlimentacaoRepositorio
) {

    data class UiState(
        val programacoes: List<ProgramacaoAlimentacaoResponseDto> = emptyList(),
        val busca: String = "",
        val carregando: Boolean = false,
        val erroGeral: String? = null
    ) {
        val programacoesFiltradas: List<ProgramacaoAlimentacaoResponseDto>
            get() = if (busca.isBlank()) {
                programacoes
            } else {
                val consulta = busca.trim()
                programacoes.filter { programacao ->
                    programacao.horario.contains(consulta, ignoreCase = true) ||
                            programacao.aquario.nome.contains(consulta, ignoreCase = true) ||
                            (programacao.descricao?.contains(consulta, ignoreCase = true) == true)
                }
            }
    }

    var uiState by mutableStateOf(UiState())
        private set

    private val scope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob())

    init {
        carregar()
    }

    fun aoMudarBusca(valor: String) {
        uiState = uiState.copy(busca = valor)
    }

    fun carregar() {
        if (uiState.carregando) return

        scope.launch {
            uiState = uiState.copy(carregando = true, erroGeral = null)

            when (val resultado = repositorio.listar()) {
                is ResultadoApi.Sucesso -> {
                    uiState = uiState.copy(
                        carregando = false,
                        programacoes = resultado.dados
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
                    uiState = uiState.copy(
                        carregando = false,
                        programacoes = uiState.programacoes.filterNot { it.id == id }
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

    fun onCleared() {
        scope.cancel()
    }
}
