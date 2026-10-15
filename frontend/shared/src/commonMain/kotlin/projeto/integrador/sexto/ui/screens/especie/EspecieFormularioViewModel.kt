package projeto.integrador.sexto.ui.screens.especie

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import projeto.integrador.sexto.data.dto.EspecieRequestDto
import projeto.integrador.sexto.data.remote.AquaMonitorApi
import projeto.integrador.sexto.data.remote.ResultadoApi
import projeto.integrador.sexto.di.ProvedorDependencias

class EspecieFormularioViewModel(
    private val api: AquaMonitorApi = ProvedorDependencias.api
) {

    data class UiState(
        val nomePopular: String = "",
        val nomeCientifico: String = "",
        val carregando: Boolean = false,
        val erroNomePopular: String? = null,
        val erroNomeCientifico: String? = null,
        val erroGeral: String? = null,
        val mensagemSucesso: String? = null
    )

    var uiState by mutableStateOf(UiState())
        private set

    private val scope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob())

    fun aoMudarNomePopular(valor: String) {
        uiState = uiState.copy(nomePopular = valor, erroNomePopular = null, erroGeral = null, mensagemSucesso = null)
    }

    fun aoMudarNomeCientifico(valor: String) {
        uiState = uiState.copy(nomeCientifico = valor, erroNomeCientifico = null, erroGeral = null, mensagemSucesso = null)
    }

    fun limparCampos() {
        uiState = UiState()
    }

    fun gravar() {
        if (uiState.carregando) return

        val erros = mutableMapOf<String, String>()

        if (uiState.nomePopular.isBlank()) {
            erros["nomePopular"] = "Informe o nome popular da espécie."
        }

        if (uiState.nomeCientifico.isBlank()) {
            erros["nomeCientifico"] = "Informe o nome científico da espécie."
        }

        if (erros.isNotEmpty()) {
            uiState = uiState.copy(
                erroNomePopular = erros["nomePopular"],
                erroNomeCientifico = erros["nomeCientifico"]
            )
            return
        }

        scope.launch {
            uiState = uiState.copy(
                carregando = true,
                erroGeral = null,
                mensagemSucesso = null
            )

            val request = EspecieRequestDto(
                nomePopular = uiState.nomePopular.trim(),
                nomeCientifico = uiState.nomeCientifico.trim(),
                        tipo = uiState.tipo
            )

            when (val resultado = api.criarEspecie(request)) {
                is ResultadoApi.Sucesso -> {
                    uiState = uiState.copy(
                        carregando = false,
                        mensagemSucesso = "Espécie cadastrada com sucesso!"
                    )
                    limparCampos()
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