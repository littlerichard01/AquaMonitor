package projeto.integrador.sexto.ui.screens.cadastro

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

// ViewModel da tela de cadastro/registro de perfil.
// Guarda o estado do formulario e as regras de validacao de entrada.
// Mantem o padrao arquitetural sem dependencias externas de ciclo de vida.
class RegistrationViewModel {

    // Estado da tela com os 4 campos do Figma e mensagens de validacao.
    data class UiState(
        val nome: String = "",
        val email: String = "",
        val senha: String = "",
        val confirmarSenha: String = "",
        val carregando: Boolean = false,
        val erroNome: String? = null,
        val erroEmail: String? = null,
        val erroSenha: String? = null,
        val erroConfirmarSenha: String? = null,
        val erroGeral: String? = null,
        val cadastroRealizadoComSucesso: String? = null
    )

    var uiState by mutableStateOf(UiState())
        private set

    // Atualizacoes dos campos de texto com limpeza de mensagens de erro.
    fun aoMudarNome(novoNome: String) {
        uiState = uiState.copy(nome = novoNome, erroNome = null, erroGeral = null)
    }

    fun aoMudarEmail(novoEmail: String) {
        uiState = uiState.copy(email = novoEmail, erroEmail = null, erroGeral = null)
    }

    fun aoMudarSenha(novaSenha: String) {
        uiState = uiState.copy(senha = novaSenha, erroSenha = null, erroGeral = null)
    }

    fun aoMudarConfirmarSenha(novaConfirmacao: String) {
        uiState = uiState.copy(confirmarSenha = novaConfirmacao, erroConfirmarSenha = null, erroGeral = null)
    }

    // Valida os dados de entrada antes de submeter o cadastro.
    fun tentarCadastrar(): Boolean {
        val erros = mutableMapOf<String, String>()

        if (uiState.nome.isBlank()) {
            erros["nome"] = "Informe o seu nome."
        }

        if (uiState.email.isBlank()) {
            erros["email"] = "Informe seu email."
        } else if (!uiState.email.contains("@")) {
            erros["email"] = "Email inválido."
        }

        if (uiState.senha.isBlank()) {
            erros["senha"] = "Defina uma senha."
        } else if (uiState.senha.length < 4) {
            erros["senha"] = "A senha deve ter pelo menos 4 caracteres."
        }

        if (uiState.confirmarSenha.isBlank()) {
            erros["confirmarSenha"] = "Confirme a sua senha."
        } else if (uiState.senha != uiState.confirmarSenha) {
            erros["confirmarSenha"] = "As senhas não coincidem."
        }

        if (erros.isNotEmpty()) {
            uiState = uiState.copy(
                erroNome = erros["nome"],
                erroEmail = erros["email"],
                erroSenha = erros["senha"],
                erroConfirmarSenha = erros["confirmarSenha"]
            )
            return false
        }

        // Simulacao de registro bem-sucedido enquanto o backend final nao for acoplado.
        val nomeUsuario = uiState.nome.ifBlank { uiState.email.substringBefore("@") }
        uiState = uiState.copy(cadastroRealizadoComSucesso = nomeUsuario)
        return true
    }
}

// Helper para instanciar e manter o ViewModel em memoria durante recomposicoes.
@Composable
fun lembrarRegistrationViewModel(): RegistrationViewModel {
    return remember { RegistrationViewModel() }
}