package projeto.integrador.sexto.ui.screens.programacaoAlimentacao

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import projeto.integrador.sexto.data.dto.AquarioResponseDto
import projeto.integrador.sexto.data.dto.ProgramacaoAlimentacaoRequestDto
import projeto.integrador.sexto.data.dto.ProgramacaoAlimentacaoResponseDto
import projeto.integrador.sexto.data.remote.ResultadoApi
import projeto.integrador.sexto.data.repository.AquarioRepositorioRemoto
import projeto.integrador.sexto.data.repository.ProgramacaoAlimentacaoRepositorioRemoto
import projeto.integrador.sexto.di.ProvedorDependencias


class ProgramacaoAlimentacaoFormularioViewModel(
    private val repositorio: ProgramacaoAlimentacaoRepositorioRemoto = ProvedorDependencias.programacaoAlimentacaoRepositorio,
    private val aquarioRepositorio: AquarioRepositorioRemoto = ProvedorDependencias.aquarioRepositorio
) {

    data class UiState(
        val lista: List<ProgramacaoAlimentacaoResponseDto> = emptyList(),
        val aquarios: List<AquarioResponseDto> = emptyList(),
        val idEmEdicao: Long? = null,
        val horario: String = "",
        val descricao: String = "",
        val aquarioId: String = "",
        val ativo: Boolean = true,
        val carregando: Boolean = false,
        val carregandoAquarios: Boolean = false,
        val erroAquarios: String? = null,
        val erroHorario: String? = null,
        val erroAquarioId: String? = null,
        val erroGeral: String? = null,
        val mensagemSucesso: String? = null
    ) {
        val opcoesAquarios: List<String>
            get() = aquariosDisponiveis.map { "${it.nome} (#${it.id})" }

        val aquarioSelecionado: String
            get() = aquariosDisponiveis.firstOrNull { it.id.toString() == aquarioId }
                ?.let { "${it.nome} (#${it.id})" }
                ?: aquarioId.toLongOrNull()?.let { "Aquário #$it (indisponível)" }.orEmpty()

        val aquariosDisponiveis: List<AquarioResponseDto>
            get() = aquarios.filter { it.status.equals("ATIVO", ignoreCase = true) }
    }

    var uiState by mutableStateOf(UiState())
        private set

    private val scope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob())

    init {
        carregarAquarios()
    }

    fun aoMudarHorario(valor: String) {
        val digitos = valor.filter(Char::isDigit).take(4)
        val horarioFormatado = if (digitos.length > 2) {
            "${digitos.take(2)}:${digitos.drop(2)}"
        } else {
            digitos
        }
        uiState = uiState.copy(
            horario = horarioFormatado,
            erroHorario = null,
            erroGeral = null,
            mensagemSucesso = null
        )
    }

    fun aoMudarDescricao(valor: String) {
        uiState = uiState.copy(
            descricao = valor,
            erroGeral = null,
            mensagemSucesso = null
        )
    }

    fun aoSelecionarAquario(opcao: String) {
        val aquario = uiState.aquariosDisponiveis.firstOrNull {
            "${it.nome} (#${it.id})" == opcao
        } ?: return

        uiState = uiState.copy(
            aquarioId = aquario.id.toString(),
            erroAquarioId = null,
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

    fun limparCampos() {
        uiState = uiState.copy(
            idEmEdicao = null,
            horario = "",
            descricao = "",
            aquarioId = "",
            ativo = true,
            erroHorario = null,
            erroAquarioId = null,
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

    fun carregarAquarios() {
        if (uiState.carregandoAquarios) return

        scope.launch {
            uiState = uiState.copy(carregandoAquarios = true, erroAquarios = null)

            when (val resultado = aquarioRepositorio.listar()) {
                is ResultadoApi.Sucesso -> {
                    uiState = uiState.copy(
                        aquarios = resultado.dados,
                        carregandoAquarios = false
                    )
                }

                is ResultadoApi.Falha -> {
                    uiState = uiState.copy(
                        carregandoAquarios = false,
                        erroAquarios = resultado.mensagem
                    )
                }
            }
        }
    }

    fun aoEditar(item: ProgramacaoAlimentacaoResponseDto) {
        uiState = uiState.copy(
            idEmEdicao = item.id,
            horario = item.horario,
            descricao = item.descricao.orEmpty(),
            aquarioId = item.aquario.id.toString(),
            ativo = item.ativo,
            erroHorario = null,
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
                        mensagemSucesso = "Programacao de alimentacao removida com sucesso!"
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

        val horario = uiState.horario.trim()
        val aquarioId = uiState.aquarioId.trim().toLongOrNull()
        val erroHorario = if (horario.matches(Regex("^([01]\\d|2[0-3]):[0-5]\\d$"))) {
            null
        } else {
            "Informe um horario valido no formato HH:mm."
        }
        val erroAquarioId = if (aquarioId == null || aquarioId <= 0) {
            "Informe um ID de aquario valido."
        } else {
            null
        }

        if (erroHorario != null || erroAquarioId != null) {
            uiState = uiState.copy(
                erroHorario = erroHorario,
                erroAquarioId = erroAquarioId
            )
            return
        }

        val idAtual = uiState.idEmEdicao

        scope.launch {
            uiState = uiState.copy(
                carregando = true,
                erroGeral = null,
                mensagemSucesso = null
            )

            val request = ProgramacaoAlimentacaoRequestDto(
                horario = horario,
                descricao = uiState.descricao.trim().ifBlank { null },
                ativo = uiState.ativo,
                aquarioId = aquarioId!!
            )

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
                            "Programacao de alimentacao cadastrada com sucesso!"
                        } else {
                            "Programacao de alimentacao atualizada com sucesso!"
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