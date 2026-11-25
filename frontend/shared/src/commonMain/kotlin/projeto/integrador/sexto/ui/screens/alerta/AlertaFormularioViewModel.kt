package projeto.integrador.sexto.ui.screens.alerta

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import projeto.integrador.sexto.data.dto.AquarioResponseDto
import projeto.integrador.sexto.data.dto.AlertaRequestDto
import projeto.integrador.sexto.data.dto.AlertaResponseDto
import projeto.integrador.sexto.data.remote.ResultadoApi
import projeto.integrador.sexto.data.repository.AquarioRepositorioRemoto
import projeto.integrador.sexto.data.repository.AlertaRepositorioRemoto
import projeto.integrador.sexto.di.ProvedorDependencias

/** Filtro de status aplicado na listagem de alertas. */
enum class FiltroAlerta(val rotulo: String) {
    TODOS("Todos"),
    ATIVOS("Ativos"),
    INATIVOS("Inativos")
}

class AlertaFormularioViewModel(
    private val repositorio: AlertaRepositorioRemoto =
        ProvedorDependencias.alertaRepositorio,
    private val aquarioRepositorio: AquarioRepositorioRemoto =
        ProvedorDependencias.aquarioRepositorio
) {

    data class UiState(
        val lista: List<AlertaResponseDto> = emptyList(),
        val aquarios: List<AquarioResponseDto> = emptyList(),
        val busca: String = "",
        val filtro: FiltroAlerta = FiltroAlerta.TODOS,
        val idEmEdicao: Long? = null,
        val tipo: String = "TEMPERATURA",
        val severidade: String = "MEDIA",
        val ativo: Boolean = true,
        val aquarioId: Long? = null,
        val carregando: Boolean = false,
        val erroTipo: String? = null,
        val erroSeveridade: String? = null,
        val erroAquarioId: String? = null,
        val erroGeral: String? = null,
        val mensagemSucesso: String? = null
    ) {
        val listaFiltrada: List<AlertaResponseDto>
            get() {
                val porStatus = when (filtro) {
                    FiltroAlerta.TODOS -> lista
                    FiltroAlerta.ATIVOS -> lista.filter { it.ativo }
                    FiltroAlerta.INATIVOS -> lista.filter { !it.ativo }
                }
                if (busca.isBlank()) return porStatus
                val termo = busca.trim()
                return porStatus.filter { alerta ->
                    alerta.tipo.contains(termo, ignoreCase = true) ||
                            alerta.severidade.contains(termo, ignoreCase = true) ||
                            alerta.aquario.nome.contains(termo, ignoreCase = true) ||
                            (if (alerta.ativo) "ativo" else "inativo").contains(termo, ignoreCase = true)
                }
            }
    }

    var uiState by mutableStateOf(UiState())
        private set

    private val scope =
        CoroutineScope(Dispatchers.Main.immediate + SupervisorJob())

    fun aoMudarBusca(valor: String) {
        uiState = uiState.copy(busca = valor)
    }

    fun aoMudarFiltro(valor: FiltroAlerta) {
        uiState = uiState.copy(filtro = valor)
    }

    fun aoMudarTipo(valor: String) {
        uiState = uiState.copy(
            tipo = valor,
            erroTipo = null,
            erroGeral = null,
            mensagemSucesso = null
        )
    }

    fun aoMudarSeveridade(valor: String) {
        uiState = uiState.copy(
            severidade = valor,
            erroSeveridade = null,
            erroGeral = null,
            mensagemSucesso = null
        )
    }

    fun aoMudarAtivo(valor: Boolean) {
        uiState = uiState.copy(
            ativo = valor,
            erroGeral = null,
            mensagemSucesso = null
        )
    }

    fun aoMudarAquarioId(valor: Long?) {
        uiState = uiState.copy(
            aquarioId = valor,
            erroAquarioId = null,
            erroGeral = null,
            mensagemSucesso = null
        )
    }

    fun limparCampos() {
        uiState = uiState.copy(
            idEmEdicao = null,
            tipo = "TEMPERATURA",
            severidade = "MEDIA",
            ativo = true,
            aquarioId = null,
            erroTipo = null,
            erroSeveridade = null,
            erroAquarioId = null,
            erroGeral = null,
            mensagemSucesso = null
        )
    }

    fun carregar() {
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

    fun inicializar(idParaEditar: Long? = null) {
        if (uiState.carregando) return

        scope.launch {
            uiState = uiState.copy(carregando = true, erroGeral = null)
            var erroInicializacao: String? = null

            when (val resultado = aquarioRepositorio.listar()) {
                is ResultadoApi.Sucesso -> {
                    uiState = uiState.copy(aquarios = resultado.dados)
                }
                is ResultadoApi.Falha -> erroInicializacao = resultado.mensagem
            }

            if (idParaEditar != null) {
                when (val resultado = repositorio.buscarPorId(idParaEditar)) {
                    is ResultadoApi.Sucesso -> aoEditar(resultado.dados)
                    is ResultadoApi.Falha -> erroInicializacao = resultado.mensagem
                }
            }

            uiState = uiState.copy(
                carregando = false,
                erroGeral = erroInicializacao
            )
        }
    }

    fun aoEditar(item: AlertaResponseDto) {
        uiState = uiState.copy(
            idEmEdicao = item.id,
            tipo = item.tipo,
            severidade = item.severidade,
            ativo = item.ativo,
            aquarioId = item.aquario.id,
            erroTipo = null,
            erroSeveridade = null,
            erroAquarioId = null,
            erroGeral = null,
            mensagemSucesso = null
        )
    }

    fun apagar(id: Long) {
        if (uiState.carregando) return

        scope.launch {
            uiState = uiState.copy(
                carregando = true,
                erroGeral = null,
                mensagemSucesso = null
            )

            when (val resultado = repositorio.apagar(id)) {
                is ResultadoApi.Sucesso -> {
                    uiState = uiState.copy(
                        carregando = false,
                        mensagemSucesso = "Alerta removido com sucesso!"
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

        val dados = uiState
        val tipo = dados.tipo.trim().uppercase()
        val severidade = dados.severidade.trim().uppercase()
        val aquarioId = dados.aquarioId

        val erroTipo =
            if (tipo !in listOf("TEMPERATURA", "ALIMENTACAO")) {
                "Selecione um tipo válido."
            } else {
                null
            }

        val erroSeveridade =
            if (severidade !in listOf("BAIXA", "MEDIA", "ALTA")) {
                "Selecione uma severidade válida."
            } else {
                null
            }

        val erroAquarioId =
            if (aquarioId == null || aquarioId <= 0L) {
                "Selecione um aquário."
            } else {
                null
            }

        if (
            erroTipo != null ||
            erroSeveridade != null ||
            erroAquarioId != null
        ) {
            uiState = uiState.copy(
                erroTipo = erroTipo,
                erroSeveridade = erroSeveridade,
                erroAquarioId = erroAquarioId,
                erroGeral = null,
                mensagemSucesso = null
            )
            return
        }

        val request = AlertaRequestDto(
            tipo = tipo,
            severidade = severidade,
            ativo = dados.ativo,
            aquarioId = aquarioId!!
        )

        scope.launch {
            uiState = uiState.copy(
                carregando = true,
                erroTipo = null,
                erroSeveridade = null,
                erroAquarioId = null,
                erroGeral = null,
                mensagemSucesso = null
            )

            val idAtual = dados.idEmEdicao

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
                            "Alerta simulado com sucesso! ID: ${resultado.dados.id}"
                        } else {
                            "Alerta atualizado com sucesso!"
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