package projeto.integrador.sexto.ui.screens.configuracaotemperatura

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import projeto.integrador.sexto.data.dto.AquarioResponseDto
import projeto.integrador.sexto.data.dto.ConfiguracaoTemperaturaRequestDto
import projeto.integrador.sexto.data.dto.ConfiguracaoTemperaturaResponseDto
import projeto.integrador.sexto.data.remote.AquaMonitorApi
import projeto.integrador.sexto.data.remote.ResultadoApi
import projeto.integrador.sexto.data.repository.ConfiguracaoTemperaturaRepositorioRemoto
import projeto.integrador.sexto.di.ProvedorDependencias

class ConfiguracaoTemperaturaFormularioViewModel(
    private val repositorio: ConfiguracaoTemperaturaRepositorioRemoto = ProvedorDependencias.configuracaoTemperaturaRepositorio,
    private val api: AquaMonitorApi = ProvedorDependencias.api,
    idInicial: Long? = null
) {

    data class UiState(
        val lista: List<ConfiguracaoTemperaturaResponseDto> = emptyList(),
        val aquariosDisponiveis: List<AquarioResponseDto> = emptyList(),
        val idEmEdicao: Long? = null,
        val temperaturaMinima: String = "",
        val temperaturaMaxima: String = "",
        val aquarioId: String = "",
        val aquarioSelecionadoLabel: String = "",
        val ativo: Boolean = true,
        val carregando: Boolean = false,
        val erroTemperaturaMinima: String? = null,
        val erroTemperaturaMaxima: String? = null,
        val erroAquarioId: String? = null,
        val erroGeral: String? = null,
        val mensagemSucesso: String? = null
    ) {
        val opcoesAquarios: List<String>
            get() = aquariosDisponiveis.map { formatarOpcaoAquario(it.id, it.nome) }
    }

    var uiState by mutableStateOf(UiState(idEmEdicao = idInicial))
        private set

    private val scope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob())

    init {
        carregarAquarios()
        if (idInicial != null) {
            carregarPorId(idInicial)
        }
    }

    fun aoMudarTemperaturaMinima(valor: String) {
        uiState = uiState.copy(
            temperaturaMinima = valor,
            erroTemperaturaMinima = null,
            erroGeral = null,
            mensagemSucesso = null
        )
    }

    fun aoMudarTemperaturaMaxima(valor: String) {
        uiState = uiState.copy(
            temperaturaMaxima = valor,
            erroTemperaturaMaxima = null,
            erroGeral = null,
            mensagemSucesso = null
        )
    }

    fun aoMudarAquarioId(valor: String) {
        uiState = uiState.copy(aquarioId = valor, erroAquarioId = null, erroGeral = null, mensagemSucesso = null)
    }

    fun aoSelecionarAquarioOpcao(opcao: String) {
        val aquarioEncontrado = uiState.aquariosDisponiveis.find {
            formatarOpcaoAquario(it.id, it.nome) == opcao
        }
        val idExtraido = aquarioEncontrado?.id?.toString()
            ?: opcao.substringAfter("#").substringBefore(" -").trim()

        uiState = uiState.copy(
            aquarioId = idExtraido,
            aquarioSelecionadoLabel = opcao,
            erroAquarioId = null,
            erroGeral = null,
            mensagemSucesso = null
        )
    }

    fun aoMudarAtivo(novoValor: Boolean) {
        uiState = uiState.copy(ativo = novoValor, erroGeral = null, mensagemSucesso = null)
    }

    fun limparCampos() {
        uiState = uiState.copy(
            temperaturaMinima = "",
            temperaturaMaxima = "",
            aquarioId = "",
            aquarioSelecionadoLabel = "",
            ativo = true,
            erroTemperaturaMinima = null,
            erroTemperaturaMaxima = null,
            erroAquarioId = null,
            erroGeral = null,
            mensagemSucesso = null
        )
    }

    fun carregarAquarios() {
        scope.launch {
            when (val resultado = api.listarAquarios()) {
                is ResultadoApi.Sucesso -> {
                    val listaAquarios = resultado.dados
                    val labelAtualizada = uiState.aquarioId.toLongOrNull()?.let { idAtual ->
                        listaAquarios.find { it.id == idAtual }?.let { formatarOpcaoAquario(it.id, it.nome) }
                    } ?: uiState.aquarioSelecionadoLabel

                    uiState = uiState.copy(
                        aquariosDisponiveis = listaAquarios,
                        aquarioSelecionadoLabel = labelAtualizada
                    )
                }

                is ResultadoApi.Falha -> {
                    uiState = uiState.copy(
                        erroGeral = "Não foi possível carregar os aquários: ${resultado.mensagem}"
                    )
                }
            }
        }
    }

    fun carregarPorId(id: Long) {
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

    fun aoEditar(item: ConfiguracaoTemperaturaResponseDto) {
        uiState = uiState.copy(
            idEmEdicao = item.id,
            temperaturaMinima = item.temperaturaMinima.toString(),
            temperaturaMaxima = item.temperaturaMaxima.toString(),
            aquarioId = item.aquario.id.toString(),
            aquarioSelecionadoLabel = formatarOpcaoAquario(item.aquario.id, item.aquario.nome),
            ativo = item.ativo,
            erroTemperaturaMinima = null,
            erroTemperaturaMaxima = null,
            erroAquarioId = null,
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
                        mensagemSucesso = "Configuração de temperatura removida com sucesso!"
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

        val minDouble = uiState.temperaturaMinima.replace(',', '.').toDoubleOrNull()
        if (minDouble == null) {
            erros["temperaturaMinima"] = "Informe uma temperatura mínima válida."
        }

        val maxDouble = uiState.temperaturaMaxima.replace(',', '.').toDoubleOrNull()
        if (maxDouble == null) {
            erros["temperaturaMaxima"] = "Informe uma temperatura máxima válida."
        }

        val aqIdLong = uiState.aquarioId.toLongOrNull()
        if (aqIdLong == null || aqIdLong <= 0) {
            erros["aquarioId"] = "Selecione um aquário."
        }

        if (minDouble != null && maxDouble != null && minDouble > maxDouble) {
            erros["temperaturaMaxima"] = "A temperatura máxima deve ser maior ou igual à mínima."
        }

        if (erros.isNotEmpty()) {
            uiState = uiState.copy(
                erroTemperaturaMinima = erros["temperaturaMinima"],
                erroTemperaturaMaxima = erros["temperaturaMaxima"],
                erroAquarioId = erros["aquarioId"]
            )
            return
        }

        scope.launch {
            uiState = uiState.copy(
                carregando = true,
                erroGeral = null,
                mensagemSucesso = null
            )

            val request = ConfiguracaoTemperaturaRequestDto(
                temperaturaMinima = minDouble!!,
                temperaturaMaxima = maxDouble!!,
                aquarioId = aqIdLong!!,
                ativo = uiState.ativo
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
                            "Configuração de temperatura cadastrada com sucesso!"
                        } else {
                            "Configuração de temperatura atualizada com sucesso!"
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

    companion object {
        fun formatarOpcaoAquario(id: Long, nome: String): String = "#$id - $nome"
    }
}