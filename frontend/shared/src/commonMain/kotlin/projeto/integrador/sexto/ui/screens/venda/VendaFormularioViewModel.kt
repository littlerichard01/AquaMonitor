package projeto.integrador.sexto.ui.screens.venda

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import projeto.integrador.sexto.data.dto.AquarioResponseDto
import projeto.integrador.sexto.data.dto.CompradorResponseDto
import projeto.integrador.sexto.data.dto.EspecimeResponseDto
import projeto.integrador.sexto.data.dto.VendaRequestDto
import projeto.integrador.sexto.data.dto.VendaResponseDto
import projeto.integrador.sexto.data.remote.ResultadoApi
import projeto.integrador.sexto.data.repository.AquarioRepositorioRemoto
import projeto.integrador.sexto.data.repository.CompradorRepositorioRemoto
import projeto.integrador.sexto.data.repository.EspecimeRepositorioRemoto
import projeto.integrador.sexto.data.repository.VendaRepositorioRemoto
import projeto.integrador.sexto.di.ProvedorDependencias

class VendaFormularioViewModel(
    private val repositorio: VendaRepositorioRemoto = ProvedorDependencias.vendaRepositorio,
    private val compradorRepositorio: CompradorRepositorioRemoto = ProvedorDependencias.compradorRepositorio,
    private val especimeRepositorio: EspecimeRepositorioRemoto = ProvedorDependencias.especimeRepositorio,
    private val aquarioRepositorio: AquarioRepositorioRemoto = ProvedorDependencias.aquarioRepositorio
) {

    data class UiState(
        val lista: List<VendaResponseDto> = emptyList(),
        val compradores: List<CompradorResponseDto> = emptyList(),
        val especimes: List<EspecimeResponseDto> = emptyList(),
        val aquarios: List<AquarioResponseDto> = emptyList(),
        val idEmEdicao: Long? = null,
        val valor: String = "",
        val observacoes: String = "",
        val compradorId: String = "",
        val especimeId: String = "",
        val aquarioId: String = "",
        val carregando: Boolean = false,
        val carregandoOpcoes: Boolean = false,
        val erroOpcoes: String? = null,
        val erroValor: String? = null,
        val erroCompradorId: String? = null,
        val erroItem: String? = null,
        val erroGeral: String? = null,
        val mensagemSucesso: String? = null
    ) {
        val opcoesCompradores: List<String>
            get() = compradores.map { "${it.nome} (#${it.id})" }

        val opcoesEspecimes: List<String>
            get() = especimes
                .filterNot { it.status.equals("VENDIDO", ignoreCase = true) }
                .map { "${it.identificacao} (#${it.id})" }

        val opcoesAquarios: List<String>
            get() = aquarios
                .filterNot { it.status.equals("VENDIDO", ignoreCase = true) }
                .map { "${it.nome} (#${it.id})" }

        val compradorSelecionado: String
            get() = compradores.firstOrNull { it.id.toString() == compradorId }
                ?.let { "${it.nome} (#${it.id})" }
                .orEmpty()

        val especimeSelecionado: String
            get() = especimes.firstOrNull { it.id.toString() == especimeId }
                ?.takeUnless { it.status.equals("VENDIDO", ignoreCase = true) }
                ?.let { "${it.identificacao} (#${it.id})" }
                .orEmpty()

        val aquarioSelecionado: String
            get() = aquarios.firstOrNull { it.id.toString() == aquarioId }
                ?.takeUnless { it.status.equals("VENDIDO", ignoreCase = true) }
                ?.let { "${it.nome} (#${it.id})" }
                .orEmpty()
    }

    var uiState by mutableStateOf(UiState())
        private set

    private val scope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob())

    init {
        carregarOpcoes()
    }

    fun aoMudarValor(valor: String) {
        uiState = uiState.copy(
            valor = valor,
            erroValor = null,
            erroGeral = null,
            mensagemSucesso = null
        )
    }

    fun aoMudarObservacoes(valor: String) {
        uiState = uiState.copy(
            observacoes = valor,
            erroGeral = null,
            mensagemSucesso = null
        )
    }

    fun aoSelecionarComprador(opcao: String) {
        val comprador = uiState.compradores.firstOrNull {
            "${it.nome} (#${it.id})" == opcao
        } ?: return

        uiState = uiState.copy(
            compradorId = comprador.id.toString(),
            erroCompradorId = null,
            erroGeral = null,
            mensagemSucesso = null
        )
    }

    fun aoSelecionarEspecime(opcao: String) {
        val especime = uiState.especimes.firstOrNull {
            "${it.identificacao} (#${it.id})" == opcao &&
                    !it.status.equals("VENDIDO", ignoreCase = true)
        } ?: return

        uiState = uiState.copy(
            especimeId = especime.id.toString(),
            aquarioId = "",
            erroItem = null,
            erroGeral = null,
            mensagemSucesso = null
        )
    }

    fun aoSelecionarAquario(opcao: String) {
        val aquario = uiState.aquarios.firstOrNull {
            "${it.nome} (#${it.id})" == opcao &&
                    !it.status.equals("VENDIDO", ignoreCase = true)
        } ?: return

        uiState = uiState.copy(
            aquarioId = aquario.id.toString(),
            especimeId = "",
            erroItem = null,
            erroGeral = null,
            mensagemSucesso = null
        )
    }

    fun limparCampos() {
        uiState = uiState.copy(
            idEmEdicao = null,
            valor = "",
            observacoes = "",
            compradorId = "",
            especimeId = "",
            aquarioId = "",
            erroValor = null,
            erroCompradorId = null,
            erroItem = null,
            erroGeral = null,
            mensagemSucesso = null
        )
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

    fun carregarOpcoes() {
        if (uiState.carregandoOpcoes) return

        scope.launch {
            uiState = uiState.copy(carregandoOpcoes = true, erroOpcoes = null)

            val resultadoCompradores = compradorRepositorio.listar()
            val resultadoEspecimes = especimeRepositorio.listar()
            val resultadoAquarios = aquarioRepositorio.listar()
            val erros = mutableListOf<String>()

            val compradores = when (resultadoCompradores) {
                is ResultadoApi.Sucesso -> resultadoCompradores.dados
                is ResultadoApi.Falha -> {
                    erros += "Compradores: ${resultadoCompradores.mensagem}"
                    uiState.compradores
                }
            }
            val especimes = when (resultadoEspecimes) {
                is ResultadoApi.Sucesso -> resultadoEspecimes.dados
                is ResultadoApi.Falha -> {
                    erros += "Espécimes: ${resultadoEspecimes.mensagem}"
                    uiState.especimes
                }
            }
            val aquarios = when (resultadoAquarios) {
                is ResultadoApi.Sucesso -> resultadoAquarios.dados
                is ResultadoApi.Falha -> {
                    erros += "Aquários: ${resultadoAquarios.mensagem}"
                    uiState.aquarios
                }
            }

            uiState = uiState.copy(
                compradores = compradores,
                especimes = especimes,
                aquarios = aquarios,
                carregandoOpcoes = false,
                erroOpcoes = erros.takeIf { it.isNotEmpty() }?.joinToString("\n")
            )
        }
    }

    fun aoEditar(item: VendaResponseDto) {
        uiState = uiState.copy(
            idEmEdicao = item.id,
            valor = item.valor.toString(),
            observacoes = item.observacoes.orEmpty(),
            compradorId = item.comprador.id.toString(),
            especimeId = item.especime?.id?.toString().orEmpty(),
            aquarioId = item.aquario?.id?.toString().orEmpty(),
            erroValor = null,
            erroCompradorId = null,
            erroItem = null,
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
                        mensagemSucesso = "Venda removida com sucesso!"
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

    fun gravar() {
        if (uiState.carregando) return

        val valor = uiState.valor.trim().replace(',', '.').toDoubleOrNull()
        val compradorId = uiState.compradorId.toLongOrNull()
        val especimeId = uiState.especimeId.toLongOrNull()
        val aquarioId = uiState.aquarioId.toLongOrNull()

        val erroValor = if (valor == null || !valor.isFinite() || valor <= 0.0) {
            "Informe um valor valido maior que zero."
        } else {
            null
        }
        val erroCompradorId = if (compradorId == null || compradorId <= 0) {
            "Informe um ID de comprador valido."
        } else {
            null
        }
        val itensInformados = listOfNotNull(especimeId, aquarioId).size
        val erroItem = when {
            itensInformados != 1 ->
                "Informe o ID de um especime ou de um aquario, mas nao os dois."
            especimeId != null && especimeId <= 0 ->
                "Informe um ID de especime valido."
            aquarioId != null && aquarioId <= 0 ->
                "Informe um ID de aquario valido."
            else -> null
        }

        if (erroValor != null || erroCompradorId != null || erroItem != null) {
            uiState = uiState.copy(
                erroValor = erroValor,
                erroCompradorId = erroCompradorId,
                erroItem = erroItem
            )
            return
        }

        scope.launch {
            uiState = uiState.copy(
                carregando = true,
                erroGeral = null,
                mensagemSucesso = null
            )

            val request = VendaRequestDto(
                valor = valor!!,
                observacoes = uiState.observacoes.trim().ifBlank { null },
                compradorId = compradorId!!,
                especimeId = especimeId,
                aquarioId = aquarioId
            )

            val idAtual = uiState.idEmEdicao
            val resultado = if (idAtual == null) {
                repositorio.criar(request)
            } else {
                repositorio.atualizar(idAtual, request)
            }

            when (resultado) {
                is ResultadoApi.Sucesso -> {
                    limparCampos()
                    uiState = uiState.copy(
                        carregando = false,
                        mensagemSucesso = if (idAtual == null) {
                            "Venda registrada com sucesso!"
                        } else {
                            "Venda atualizada com sucesso!"
                        }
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

    fun onCleared() {
        scope.cancel()
    }
}