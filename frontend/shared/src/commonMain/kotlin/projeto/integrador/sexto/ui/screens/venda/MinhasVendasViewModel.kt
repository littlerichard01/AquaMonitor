package projeto.integrador.sexto.ui.screens.venda

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import projeto.integrador.sexto.data.dto.VendaRequestDto
import projeto.integrador.sexto.data.dto.VendaResponseDto
import projeto.integrador.sexto.data.remote.ResultadoApi
import projeto.integrador.sexto.data.repository.VendaRepositorioRemoto
import projeto.integrador.sexto.di.ProvedorDependencias

class MinhasVendasViewModel(
    private val repositorio: VendaRepositorioRemoto = ProvedorDependencias.vendaRepositorio
) {

    data class UiState(
        val vendas: List<VendaResponseDto> = emptyList(),
        val carregando: Boolean = false,
        val erroGeral: String? = null
    )

    var uiState by mutableStateOf(UiState())
        private set

    private val scope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob())

    init {
        carregar()
    }

    fun carregar() {
        if (uiState.carregando) return

        scope.launch {
            uiState = uiState.copy(carregando = true, erroGeral = null)

            when (val resultado = repositorio.listar()) {
                is ResultadoApi.Sucesso -> {
                    uiState = uiState.copy(
                        carregando = false,
                        vendas = resultado.dados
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

    fun atualizarObservacoes(venda: VendaResponseDto, observacoes: String) {
        if (uiState.carregando) return

        scope.launch {
            uiState = uiState.copy(carregando = true, erroGeral = null)

            val request = VendaRequestDto(
                valor = venda.valor,
                dataVenda = venda.dataVenda,
                observacoes = observacoes.trim().ifBlank { null },
                compradorId = venda.comprador.id,
                especimeId = venda.especime?.id,
                aquarioId = venda.aquario?.id
            )

            when (val resultado = repositorio.atualizar(venda.id, request)) {
                is ResultadoApi.Sucesso -> {
                    uiState = uiState.copy(
                        carregando = false,
                        vendas = uiState.vendas.map {
                            if (it.id == venda.id) resultado.dados else it
                        }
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
                        vendas = uiState.vendas.filterNot { it.id == id }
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
