package projeto.integrador.sexto.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

sealed interface RotaApp : NavKey {

    @Serializable
    data class Login(val mensagemExito: String? = null) : RotaApp

    @Serializable
    data object Cadastro : RotaApp

    @Serializable
    data object RecuperacaoSenha : RotaApp

    @Serializable
    data class Home(val nomeUsuario: String = "Usuario") : RotaApp

    @Serializable
    data object FormularioEspecie : RotaApp

    @Serializable
    data object FormularioDispositivoIoT : RotaApp
}
