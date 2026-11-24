package projeto.integrador.sexto.ui.screens.monitoramento

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.math.ceil
import projeto.integrador.sexto.data.dto.AquarioResponseDto
import projeto.integrador.sexto.data.dto.LeituraTemperaturaResponseDto
import projeto.integrador.sexto.data.remote.ResultadoApi
import projeto.integrador.sexto.data.repository.AquarioRepositorioRemoto
import projeto.integrador.sexto.data.repository.LeituraTemperaturaRepositorioRemoto
import projeto.integrador.sexto.di.ProvedorDependencias

class MonitoramentoViewModel(
    private val leituraRepositorio: LeituraTemperaturaRepositorioRemoto = ProvedorDependencias.leituraTemperaturaRepositorio,
    private val aquarioRepositorio: AquarioRepositorioRemoto = ProvedorDependencias.aquarioRepositorio
) {

    data class UiState(
        val leituras: List<LeituraTemperaturaResponseDto> = emptyList(),
        val aquarios: List<AquarioResponseDto> = emptyList(),
        val aquarioSelecionadoId: Long? = null,
        val dataInicio: String = "",
        val dataFim: String = "",
        val pagina: Int = 1,
        val carregando: Boolean = false,
        val erroGeral: String? = null
    ) {
        /** Leituras que passam pelos filtros de aquario e de periodo. */
        val leiturasFiltradas: List<LeituraTemperaturaResponseDto>
            get() = leituras.filter { leitura ->
                val porAquario = aquarioSelecionadoId == null || leitura.aquario.id == aquarioSelecionadoId
                val data = leitura.dataHora.substringBefore("T")
                val porInicio = dataInicio.isBlank() || data >= dataInicio
                val porFim = dataFim.isBlank() || data <= dataFim
                porAquario && porInicio && porFim
            }

        val totalPaginas: Int
            get() = maxOf(1, ceil(leiturasFiltradas.size.toDouble() / TAMANHO_PAGINA).toInt())

        /** Fatia da lista filtrada correspondente a pagina atual. */
        val leiturasDaPagina: List<LeituraTemperaturaResponseDto>
            get() {
                val inicio = (pagina - 1) * TAMANHO_PAGINA
                return leiturasFiltradas.drop(inicio).take(TAMANHO_PAGINA)
            }

        val temFiltroAtivo: Boolean
            get() = aquarioSelecionadoId != null || dataInicio.isNotBlank() || dataFim.isNotBlank()
    }

    var uiState by mutableStateOf(UiState())
        private set

    private val scope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob())

    init {
        carregar()
    }

    fun aoMudarAquarioSelecionado(aquarioId: Long?) {
        uiState = uiState.copy(aquarioSelecionadoId = aquarioId, pagina = 1)
    }

    fun aoMudarDataInicio(valor: String) {
        uiState = uiState.copy(dataInicio = valor, pagina = 1)
    }

    fun aoMudarDataFim(valor: String) {
        uiState = uiState.copy(dataFim = valor, pagina = 1)
    }

    fun limparFiltros() {
        uiState = uiState.copy(
            aquarioSelecionadoId = null,
            dataInicio = "",
            dataFim = "",
            pagina = 1
        )
    }

    fun paginaAnterior() {
        if (uiState.pagina > 1) {
            uiState = uiState.copy(pagina = uiState.pagina - 1)
        }
    }

    fun proximaPagina() {
        if (uiState.pagina < uiState.totalPaginas) {
            uiState = uiState.copy(pagina = uiState.pagina + 1)
        }
    }

    fun carregar() {
        if (uiState.carregando) return

        scope.launch {
            uiState = uiState.copy(carregando = true, erroGeral = null)

            val leiturasDefer = async { leituraRepositorio.listar() }
            val aquariosDefer = async { aquarioRepositorio.listar() }

            val resultadoLeituras = leiturasDefer.await()
            val resultadoAquarios = aquariosDefer.await()

            if (resultadoLeituras is ResultadoApi.Falha) {
                uiState = uiState.copy(carregando = false, erroGeral = resultadoLeituras.mensagem)
                return@launch
            }

            if (resultadoAquarios is ResultadoApi.Falha) {
                uiState = uiState.copy(carregando = false, erroGeral = resultadoAquarios.mensagem)
                return@launch
            }

            val leituras = (resultadoLeituras as ResultadoApi.Sucesso).dados
            val aquarios = (resultadoAquarios as ResultadoApi.Sucesso).dados

            uiState = uiState.copy(
                carregando = false,
                leituras = leituras,
                aquarios = aquarios,
                pagina = uiState.pagina.coerceAtMost(
                    maxOf(1, ceil(leituras.size.toDouble() / TAMANHO_PAGINA).toInt())
                )
            )
        }
    }

    fun apagar(id: Long) {
        if (uiState.carregando) return

        scope.launch {
            uiState = uiState.copy(carregando = true, erroGeral = null)

            when (val resultado = leituraRepositorio.apagar(id)) {
                is ResultadoApi.Sucesso -> {
                    uiState = uiState.copy(carregando = false)
                    carregar()
                }

                is ResultadoApi.Falha -> {
                    uiState = uiState.copy(carregando = false, erroGeral = resultado.mensagem)
                }
            }
        }
    }

    fun onCleared() {
        scope.cancel()
    }

    companion object {
        /** Quantidade de leituras exibidas por pagina. */
        const val TAMANHO_PAGINA = 9
    }
}
