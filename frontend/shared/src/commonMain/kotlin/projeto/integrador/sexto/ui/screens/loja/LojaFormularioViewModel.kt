package projeto.integrador.sexto.ui.screens.loja

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import projeto.integrador.sexto.data.dto.LojaAtualizacaoRequestDto
import projeto.integrador.sexto.data.dto.LojaRequestDto
import projeto.integrador.sexto.data.dto.LojaResponseDto
import projeto.integrador.sexto.data.remote.ResultadoApi
import projeto.integrador.sexto.data.repository.LojaRepositorioRemoto
import projeto.integrador.sexto.di.ProvedorDependencias

class LojaFormularioViewModel(
    private val repositorio: LojaRepositorioRemoto = ProvedorDependencias.lojaRepositorio
) {

    data class UiState(
        val lista: List<LojaResponseDto> = emptyList(),
        val idEmEdicao: Long? = null,
        val nome: String = "",
        val email: String = "",
        val senha: String = "",
        val ativo: Boolean = true,
        val carregando: Boolean = false,
        val erroNome: String? = null,
        val erroEmail: String? = null,
        val erroSenha: String? = null,
        val erroGeral: String? = null,
        val mensagemSucesso: String? = null
    )

    var uiState by mutableStateOf(UiState())
        private set

    private val scope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob())

    fun aoMudarNome(valor: String) {
        uiState = uiState.copy(nome = valor, erroNome = null, erroGeral = null, mensagemSucesso = null)
    }

    fun aoMudarEmail(valor: String) {
        uiState = uiState.copy(email = valor, erroEmail = null, erroGeral = null, mensagemSucesso = null)
    }

    fun aoMudarSenha(valor: String) {
        uiState = uiState.copy(senha = valor, erroSenha = null, erroGeral = null, mensagemSucesso = null)
    }

    fun aoMudarAtivo(valor: Boolean) {
        uiState = uiState.copy(ativo = valor, erroGeral = null, mensagemSucesso = null)
    }

    fun limparCampos() {
        uiState = uiState.copy(
            idEmEdicao = null,
            nome = "",
            email = "",
            senha = "",
            ativo = true,
            erroNome = null,
            erroEmail = null,
            erroSenha = null,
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

    fun aoEditar(item: LojaResponseDto) {
        uiState = uiState.copy(
            idEmEdicao = item.id,
            nome = item.nome,
            email = item.email,
            senha = "",
            ativo = item.ativo,
            erroNome = null,
            erroEmail = null,
            erroSenha = null,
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
                        mensagemSucesso = "Loja removida com sucesso!"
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

        val emEdicao = uiState.idEmEdicao != null
        val erros = mutableMapOf<String, String>()

        if (uiState.nome.isBlank()) {
            erros["nome"] = "Informe o nome da loja."
        }

        if (uiState.email.isBlank()) {
            erros["email"] = "Informe o email."
        } else if (!uiState.email.contains("@")) {
            erros["email"] = "Email invalido."
        }

        // Ao editar, a senha pode ficar em branco para manter a atual.
        if (!emEdicao || uiState.senha.isNotBlank()) {
            if (uiState.senha.isBlank()) {
                erros["senha"] = "Defina uma senha."
            } else if (uiState.senha.length < 6) {
                erros["senha"] = "A senha deve ter pelo menos 6 caracteres."
            }
        }

        if (erros.isNotEmpty()) {
            uiState = uiState.copy(
                erroNome = erros["nome"],
                erroEmail = erros["email"],
                erroSenha = erros["senha"]
            )
            return
        }

        scope.launch {
            uiState = uiState.copy(
                carregando = true,
                erroGeral = null,
                mensagemSucesso = null
            )

            val idAtual = uiState.idEmEdicao
            val resultado = if (idAtual == null) {
                repositorio.criar(
                    LojaRequestDto(
                        nome = uiState.nome.trim(),
                        email = uiState.email.trim().lowercase(),
                        senha = uiState.senha,
                        ativo = uiState.ativo
                    )
                )
            } else {
                repositorio.atualizar(
                    idAtual,
                    LojaAtualizacaoRequestDto(
                        nome = uiState.nome.trim(),
                        email = uiState.email.trim().lowercase(),
                        senha = uiState.senha.ifBlank { null },
                        ativo = uiState.ativo
                    )
                )
            }

            when (resultado) {
                is ResultadoApi.Sucesso -> {
                    limparCampos()
                    uiState = uiState.copy(
                        carregando = false,
                        mensagemSucesso = if (idAtual == null) {
                            "Loja cadastrada com sucesso!"
                        } else {
                            "Loja atualizada com sucesso!"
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
