package projeto.integrador.sexto.ui.screens.comprador

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import projeto.integrador.sexto.data.dto.CompradorRequestDto
import projeto.integrador.sexto.data.dto.CompradorResponseDto
import projeto.integrador.sexto.data.remote.ResultadoApi
import projeto.integrador.sexto.di.ProvedorDependencias
import projeto.integrador.sexto.data.repository.CompradorRepositorioRemoto


class CompradorFormularioViewModel(
    private val repositorio: CompradorRepositorioRemoto = ProvedorDependencias.compradorRepositorio
) {

    data class UiState(
        val lista: List<CompradorResponseDto> = emptyList(),
        val idEmEdicao: Long? = null,
        val nome: String = "",
        val cpf: String = "",
        val email: String = "",
        val telefone: String = "",
        val observacoes: String = "",
        val carregando: Boolean = false,
        val erroNome: String? = null,
        val erroCpf: String? = null,
        val erroEmail: String? = null,
        val erroTelefone: String? = null,
        val erroGeral: String? = null,
        val mensagemSucesso: String? = null
    )

    var uiState by mutableStateOf(UiState())
        private set

    private val scope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob())

    fun aoMudarNome(valor: String) {
        uiState = uiState.copy(nome = valor, erroNome = null, erroGeral = null, mensagemSucesso = null)
    }

    fun aoMudarCpf(valor: String) {
        uiState = uiState.copy(cpf = valor, erroCpf = null, erroGeral = null, mensagemSucesso = null)
    }

    fun aoMudarEmail(valor: String) {
        uiState = uiState.copy(email = valor, erroEmail = null, erroGeral = null, mensagemSucesso = null)
    }

    fun aoMudarTelefone(valor: String) {
        uiState = uiState.copy(telefone = valor, erroTelefone = null, erroGeral = null, mensagemSucesso = null)
    }

    fun aoMudarObservacoes(valor: String) {
        uiState = uiState.copy(observacoes = valor, erroGeral = null, mensagemSucesso = null)
    }

    fun limparCampos() {
        uiState = uiState.copy(
            idEmEdicao = null,
            nome = "",
            cpf = "",
            email = "",
            telefone = "",
            observacoes = "",
            erroNome = null,
            erroCpf = null,
            erroEmail = null,
            erroTelefone = null,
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

    fun aoEditar(item: CompradorResponseDto) {
        uiState = uiState.copy(
            idEmEdicao = item.id,
            nome = item.nome,
            cpf = item.cpf.orEmpty(),
            email = item.email.orEmpty(),
            telefone = item.telefone.orEmpty(),
            observacoes = item.observacoes.orEmpty(),
            erroNome = null,
            erroCpf = null,
            erroEmail = null,
            erroTelefone = null,
            erroGeral = null,
            mensagemSucesso = null
        )
    }

    /** Carrega um comprador existente para edicao. */
    fun carregarPorId(id: Long) {
        if (id <= 0L || uiState.carregando) return
        if (uiState.idEmEdicao == id && uiState.erroGeral == null) return

        scope.launch {
            uiState = uiState.copy(carregando = true, erroGeral = null, mensagemSucesso = null)

            when (val resultado = repositorio.buscarPorId(id)) {
                is ResultadoApi.Sucesso -> {
                    aoEditar(resultado.dados)
                    uiState = uiState.copy(carregando = false)
                }

                is ResultadoApi.Falha -> {
                    uiState = uiState.copy(carregando = false, erroGeral = resultado.mensagem)
                }
            }
        }
    }

    fun apagar(id: Long) {
        if (uiState.carregando) return

        scope.launch {
            uiState = uiState.copy(carregando = true, erroGeral = null, mensagemSucesso = null)

            when (val resultado = repositorio.apagar(id)) {
                is ResultadoApi.Sucesso -> {
                    uiState = uiState.copy(
                        carregando = false,
                        mensagemSucesso = "Comprador removido com sucesso!"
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

        val erros = mutableMapOf<String, String>()

        if (uiState.nome.isBlank()) {
            erros["nome"] = "Informe o nome do comprador."
        } else if (uiState.nome.trim().length > 150) {
            erros["nome"] = "O nome deve ter no maximo 150 caracteres."
        }

        val cpfDigitos = uiState.cpf.filter { it.isDigit() }
        if (uiState.cpf.isNotBlank() && cpfDigitos.length != 11) {
            erros["cpf"] = "O CPF deve ter 11 digitos."
        }

        val emailLimpo = uiState.email.trim()
        if (emailLimpo.isNotEmpty() && !emailValido(emailLimpo)) {
            erros["email"] = "Informe um email valido."
        }

        val telefoneDigitos = uiState.telefone.filter { it.isDigit() }
        if (uiState.telefone.isNotBlank() && telefoneDigitos.length !in 10..11) {
            erros["telefone"] = "Informe o telefone com DDD (10 ou 11 digitos)."
        }

        if (erros.isNotEmpty()) {
            uiState = uiState.copy(
                erroNome = erros["nome"],
                erroCpf = erros["cpf"],
                erroEmail = erros["email"],
                erroTelefone = erros["telefone"]
            )
            return
        }

        scope.launch {
            uiState = uiState.copy(
                carregando = true,
                erroGeral = null,
                mensagemSucesso = null
            )

            val request = CompradorRequestDto(
                nome = uiState.nome.trim(),
                cpf = cpfDigitos.ifBlank { null },
                email = emailLimpo.lowercase().ifBlank { null },
                telefone = telefoneDigitos.ifBlank { null },
                observacoes = uiState.observacoes.trim().ifBlank { null }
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
                            "Comprador cadastrado com sucesso!"
                        } else {
                            "Comprador atualizado com sucesso!"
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

    private fun emailValido(email: String): Boolean {
        val partes = email.split("@")
        return partes.size == 2 &&
            partes[0].isNotEmpty() &&
            partes[1].contains(".") &&
            !email.contains(" ")
    }

    fun onCleared() {
        scope.cancel()
    }
}