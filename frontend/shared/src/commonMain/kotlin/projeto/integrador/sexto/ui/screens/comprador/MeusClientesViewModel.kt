package projeto.integrador.sexto.ui.screens.comprador

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import projeto.integrador.sexto.data.dto.CompradorResponseDto
import projeto.integrador.sexto.data.remote.ResultadoApi
import projeto.integrador.sexto.data.repository.CompradorRepositorioRemoto
import projeto.integrador.sexto.di.ProvedorDependencias

class MeusClientesViewModel(
    private val repositorio: CompradorRepositorioRemoto = ProvedorDependencias.compradorRepositorio
) {

    data class UiState(
        val clientes: List<CompradorResponseDto> = emptyList(),
        val busca: String = "",
        val carregando: Boolean = false,
        val erroGeral: String? = null
    ) {
        val clientesFiltrados: List<CompradorResponseDto>
            get() = if (busca.isBlank()) {
                clientes
            } else {
                val termo = busca.trim()
                clientes.filter { cliente ->
                    cliente.nome.contains(termo, ignoreCase = true) ||
                            (cliente.cpf?.contains(termo) == true) ||
                            (cliente.email?.contains(termo, ignoreCase = true) == true) ||
                            (cliente.telefone?.contains(termo) == true)
                }
            }
    }

    var uiState by mutableStateOf(UiState())
        private set

    private val scope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob())

    init {
        carregarClientes()
    }

    fun aoMudarBusca(valor: String) {
        uiState = uiState.copy(busca = valor)
    }

    fun carregarClientes() {
        if (uiState.carregando) return

        scope.launch {
            uiState = uiState.copy(carregando = true, erroGeral = null)

            when (val resultado = repositorio.listar()) {
                is ResultadoApi.Sucesso -> {
                    uiState = uiState.copy(
                        carregando = false,
                        clientes = resultado.dados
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
                    carregarClientes()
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
