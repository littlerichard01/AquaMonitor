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
import projeto.integrador.sexto.data.local.AuthStore
import projeto.integrador.sexto.data.remote.AquaMonitorApi
import projeto.integrador.sexto.data.remote.ResultadoApi
import projeto.integrador.sexto.di.ProvedorDependencias

class ConfiguracoesUsuarioViewModel(
    private val api: AquaMonitorApi = ProvedorDependencias.api,
    private val authStore: AuthStore = ProvedorDependencias.authStore
) {

    data class UiState(
        val lojaId: Long? = null,
        val nome: String = "",
        val email: String = "",
        val novaSenha: String = "",
        val ativo: Boolean = true,
        val alertaPhCritico: Boolean = true,
        val alertaFlutuacaoTemp: Boolean = true,
        val relatorioSemanalEmail: Boolean = false,
        val carregandoPerfil: Boolean = false,
        val salvando: Boolean = false,
        val erroNome: String? = null,
        val erroEmail: String? = null,
        val erroSenha: String? = null,
        val erroGeral: String? = null,
        val mensagemSucesso: String? = null
    ) {
        val iniciais: String
            get() = nome.trim()
                .split(" ")
                .filter { it.isNotBlank() }
                .take(2)
                .joinToString("") { it.first().uppercaseChar().toString() }
                .ifBlank { "AM" }
    }

    var uiState by mutableStateOf(UiState())
        private set

    private val scope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob())

    init {
        carregarPerfil()
    }

    fun carregarPerfil() {
        if (uiState.carregandoPerfil) return

        scope.launch {
            uiState = uiState.copy(
                carregandoPerfil = true,
                erroGeral = null
            )

            when (val resultado = api.buscarPerfilLoja()) {
                is ResultadoApi.Sucesso -> {
                    val loja = resultado.dados
                    uiState = uiState.copy(
                        carregandoPerfil = false,
                        lojaId = loja.id,
                        nome = loja.nome,
                        email = loja.email,
                        ativo = loja.ativo
                    )
                }

                is ResultadoApi.Falha -> {
                    uiState = uiState.copy(
                        carregandoPerfil = false,
                        erroGeral = resultado.mensagem
                    )
                }
            }
        }
    }

    fun aoMudarNome(valor: String) {
        uiState = uiState.copy(nome = valor, erroNome = null, erroGeral = null, mensagemSucesso = null)
    }

    fun aoMudarEmail(valor: String) {
        uiState = uiState.copy(email = valor, erroEmail = null, erroGeral = null, mensagemSucesso = null)
    }

    fun aoMudarNovaSenha(valor: String) {
        uiState = uiState.copy(novaSenha = valor, erroSenha = null, erroGeral = null, mensagemSucesso = null)
    }

    fun aoMudarAlertaPhCritico(valor: Boolean) {
        uiState = uiState.copy(alertaPhCritico = valor)
    }

    fun aoMudarAlertaFlutuacaoTemp(valor: Boolean) {
        uiState = uiState.copy(alertaFlutuacaoTemp = valor)
    }

    fun aoMudarRelatorioSemanalEmail(valor: Boolean) {
        uiState = uiState.copy(relatorioSemanalEmail = valor)
    }

    fun salvarAlteracoes() {
        if (uiState.salvando) return

        val idAtual = uiState.lojaId
        if (idAtual == null) {
            uiState = uiState.copy(erroGeral = "Não foi possível identificar o usuário logado.")
            return
        }

        val erros = mutableMapOf<String, String>()

        if (uiState.nome.isBlank()) {
            erros["nome"] = "Informe o nome."
        }

        if (uiState.email.isBlank()) {
            erros["email"] = "Informe o e-mail."
        } else if (!uiState.email.contains("@")) {
            erros["email"] = "E-mail inválido."
        }

        if (uiState.novaSenha.isNotBlank() && uiState.novaSenha.length < 6) {
            erros["senha"] = "A nova senha deve ter no mínimo 6 caracteres."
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
                salvando = true,
                erroGeral = null,
                mensagemSucesso = null
            )

            val request = LojaAtualizacaoRequestDto(
                nome = uiState.nome.trim(),
                email = uiState.email.trim().lowercase(),
                senha = uiState.novaSenha.takeIf { it.isNotBlank() },
                ativo = uiState.ativo
            )

            when (val resultado = api.atualizarLoja(idAtual, request)) {
                is ResultadoApi.Sucesso -> {
                    val atualizada = resultado.dados
                    val tokenAtual = authStore.obterToken()
                    if (!tokenAtual.isNullOrBlank()) {
                        authStore.salvarSessao(
                            token = tokenAtual,
                            tipoToken = authStore.obterTipoToken(),
                            lojaId = atualizada.id,
                            nomeLoja = atualizada.nome,
                            emailLoja = atualizada.email
                        )
                    }

                    uiState = uiState.copy(
                        salvando = false,
                        nome = atualizada.nome,
                        email = atualizada.email,
                        novaSenha = "",
                        mensagemSucesso = "Dados atualizados com sucesso!"
                    )
                }

                is ResultadoApi.Falha -> {
                    uiState = uiState.copy(
                        salvando = false,
                        erroGeral = resultado.mensagem
                    )
                }
            }
        }
    }

    fun sairDaConta() {
        authStore.limparSessao()
    }

    fun onCleared() {
        scope.cancel()
    }
}