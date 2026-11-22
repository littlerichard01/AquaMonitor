package projeto.integrador.sexto.ui.screens.aquario

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import projeto.integrador.sexto.data.dto.AquarioResponseDto
import projeto.integrador.sexto.data.remote.AquaMonitorApi
import projeto.integrador.sexto.data.remote.ResultadoApi
import projeto.integrador.sexto.di.ProvedorDependencias

class MeusAquariosViewModel(
    private val api: AquaMonitorApi = ProvedorDependencias.api
) {

    data class UiState(
        val aquarios: List<AquarioResponseDto> = emptyList(),
        val busca: String = "",
        val carregando: Boolean = false,
        val erroGeral: String? = null
    ) {
        val aquariosFiltrados: List<AquarioResponseDto>
            get() = if (busca.isBlank()) {
                aquarios
            } else {
                aquarios.filter { aquario ->
                    aquario.nome.contains(busca.trim(), ignoreCase = true) ||
                            (aquario.localizacao?.contains(busca.trim(), ignoreCase = true) == true) ||
                            aquario.tipo.contains(busca.trim(), ignoreCase = true)
                }
            }
    }

    var uiState by mutableStateOf(UiState())
        private set

    private val scope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob())

    init {
        carregarAquarios()
    }

    fun aoMudarBusca(valor: String) {
        uiState = uiState.copy(busca = valor)
    }

    fun carregarAquarios() {
        if (uiState.carregando) return

        scope.launch {
            uiState = uiState.copy(
                carregando = true,
                erroGeral = null
            )

            when (val resultado = api.listarAquarios()) {
                is ResultadoApi.Sucesso -> {
                    uiState = uiState.copy(
                        carregando = false,
                        aquarios = resultado.dados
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

            when (val resultado = api.excluirAquario(id)) {
                is ResultadoApi.Sucesso -> {
                    uiState = uiState.copy(carregando = false)
                    carregarAquarios()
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