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
import projeto.integrador.sexto.data.dto.EspecieResponseDto
import projeto.integrador.sexto.data.remote.ResultadoApi
import projeto.integrador.sexto.data.repository.EspecieRepositorioRemoto
import projeto.integrador.sexto.di.ProvedorDependencias

class EspecieFormularioViewModel(
    private val repositorio: EspecieRepositorioRemoto = ProvedorDependencias.especieRepositorio,
    idInicial: Long? = null
) {

    data class UiState(
        val lista: List<EspecieResponseDto> = emptyList(),
        val idEmEdicao: Long? = null,
        val nomePopular: String = "",
        val nomeCientifico: String = "",
        val descricao: String = "",
        val temperaturaMinima: String = "",
        val temperaturaMaxima: String = "",
        val tipo: String = "",
        val carregando: Boolean = false,
        val erroNomePopular: String? = null,
        val erroNomeCientifico: String? = null,
        val erroDescricao: String? = null,
        val erroTemperaturaMinima: String? = null,
        val erroTemperaturaMaxima: String? = null,
        val erroTipo: String? = null,
        val erroGeral: String? = null,
        val mensagemSucesso: String? = null
    )

    var uiState by mutableStateOf(UiState(idEmEdicao = idInicial))
        private set

    private val scope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob())

    init {
        if (idInicial != null) {
            carregarPorId(idInicial)
        }
    }

    fun aoMudarNomePopular(valor: String) {
        uiState = uiState.copy(nomePopular = valor, erroNomePopular = null, erroGeral = null, mensagemSucesso = null)
    }

    fun aoMudarNomeCientifico(valor: String) {
        uiState = uiState.copy(nomeCientifico = valor, erroNomeCientifico = null, erroGeral = null, mensagemSucesso = null)
    }

    fun aoMudarDescricao(valor: String) {
        uiState = uiState.copy(descricao = valor, erroDescricao = null, erroGeral = null, mensagemSucesso = null)
    }

    fun aoMudarTemperaturaMinima(valor: String) {
        uiState = uiState.copy(temperaturaMinima = valor, erroTemperaturaMinima = null, erroGeral = null, mensagemSucesso = null)
    }

    fun aoMudarTemperaturaMaxima(valor: String) {
        uiState = uiState.copy(temperaturaMaxima = valor, erroTemperaturaMaxima = null, erroGeral = null, mensagemSucesso = null)
    }

    fun aoMudarTipo(valor: String) {
        uiState = uiState.copy(tipo = valor, erroTipo = null, erroGeral = null, mensagemSucesso = null)
    }

    fun limparCampos() {
        uiState = uiState.copy(
            nomePopular = "",
            nomeCientifico = "",
            descricao = "",
            temperaturaMinima = "",
            temperaturaMaxima = "",
            tipo = "",
            erroNomePopular = null,
            erroNomeCientifico = null,
            erroDescricao = null,
            erroTemperaturaMinima = null,
            erroTemperaturaMaxima = null,
            erroTipo = null,
            erroGeral = null,
            mensagemSucesso = null
        )
    }

    fun carregarPorId(id: Long) {
        if (uiState.carregando) return

        scope.launch {
            uiState = uiState.copy(carregando = true, erroGeral = null)

            when (val resultado = repositorio.buscarPorId(id)) {
                is ResultadoApi.Sucesso -> {
                    aoEditar(resultado.dados)
                    uiState = uiState.copy(carregando = false)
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

    fun carregar() {
        if (uiState.carregando) return

        scope.launch {
            uiState = uiState.copy(carregando = true, erroGeral = null)

            when (val resultado = repositorio.listar()) {
                is ResultadoApi.Sucesso -> {
                    uiState = uiState.copy(
                        carregando = false,
                        lista = resultado.dados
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

    fun aoEditar(item: EspecieResponseDto) {
        uiState = uiState.copy(
            idEmEdicao = item.id,
            nomePopular = item.nomePopular,
            nomeCientifico = item.nomeCientifico.orEmpty(),
            descricao = item.descricao.orEmpty(),
            temperaturaMinima = item.temperaturaMinima?.toString().orEmpty(),
            temperaturaMaxima = item.temperaturaMaxima?.toString().orEmpty(),
            tipo = item.tipo,
            erroNomePopular = null,
            erroNomeCientifico = null,
            erroDescricao = null,
            erroTemperaturaMinima = null,
            erroTemperaturaMaxima = null,
            erroTipo = null,
            erroGeral = null,
            mensagemSucesso = null
        )
    }

    fun apagar(id: Long) {
        if (uiState.carregando) return

        scope.launch {
            uiState = uiState.copy(carregando = true, erroGeral = null, mensagemSucesso = null)

            when (val resultado = repositorio.apagar(id)) {
                is ResultadoApi.Sucesso -> {
                    uiState = uiState.copy(
                        carregando = false,
                        mensagemSucesso = "Espécie removida com sucesso!"
                    )
                    carregar()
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

    fun gravar(aoConcluir: (() -> Unit)? = null) {
        if (uiState.carregando) return

        val erros = mutableMapOf<String, String>()

        if (uiState.nomePopular.isBlank()) {
            erros["nomePopular"] = "Informe o nome popular da espécie."
        }

        if (uiState.nomeCientifico.isBlank()) {
            erros["nomeCientifico"] = "Informe o nome científico da espécie."
        }

        if (uiState.tipo.isBlank()) {
            erros["tipo"] = "Selecione o tipo da espécie."
        }

        val temperaturaMinima = uiState.temperaturaMinima
            .takeIf { it.isNotBlank() }
            ?.replace(',', '.')
            ?.toDoubleOrNull()
        if (uiState.temperaturaMinima.isNotBlank() && temperaturaMinima == null) {
            erros["temperaturaMinima"] = "Informe uma temperatura mínima válida."
        }

        val temperaturaMaxima = uiState.temperaturaMaxima
            .takeIf { it.isNotBlank() }
            ?.replace(',', '.')
            ?.toDoubleOrNull()
        if (uiState.temperaturaMaxima.isNotBlank() && temperaturaMaxima == null) {
            erros["temperaturaMaxima"] = "Informe uma temperatura máxima válida."
        }

        if (temperaturaMinima != null && temperaturaMaxima != null && temperaturaMinima > temperaturaMaxima) {
            erros["temperaturaMaxima"] = "A temperatura máxima deve ser maior ou igual à mínima."
        }

        if (erros.isNotEmpty()) {
            uiState = uiState.copy(
                erroNomePopular = erros["nomePopular"],
                erroNomeCientifico = erros["nomeCientifico"],
                erroTipo = erros["tipo"],
                erroTemperaturaMinima = erros["temperaturaMinima"],
                erroTemperaturaMaxima = erros["temperaturaMaxima"]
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
                tipo = uiState.tipo,
                descricao = uiState.descricao.trim().takeIf { it.isNotEmpty() },
                temperaturaMinima = temperaturaMinima,
                temperaturaMaxima = temperaturaMaxima
            )

            val idAtual = uiState.idEmEdicao
            val resultado = if (idAtual == null) {
                repositorio.criar(request)
            } else {
                repositorio.atualizar(idAtual, request)
            }

            when (resultado) {
                is ResultadoApi.Sucesso -> {
                    if (idAtual == null) {
                        limparCampos()
                    }
                    uiState = uiState.copy(
                        carregando = false,
                        mensagemSucesso = if (idAtual == null) {
                            "Espécie cadastrada com sucesso!"
                        } else {
                            "Espécie atualizada com sucesso!"
                        }
                    )
                    aoConcluir?.invoke()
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