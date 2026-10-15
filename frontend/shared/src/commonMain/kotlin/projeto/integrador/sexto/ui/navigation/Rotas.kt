package projeto.integrador.sexto.ui.navigation

sealed class RotaApp {

    data class Login(val mensagemExito: String? = null) : RotaApp()

    data object Cadastro : RotaApp()

    data class Home(val nomeUsuario: String = VALOR_PADRAO_NOME_USUARIO) : RotaApp()

    data object FormularioLoja : RotaApp()

    data object FormularioAquario : RotaApp()

    data object FormularioConfiguracaoTemperatura : RotaApp()

    data object FormularioLeituraTemperatura : RotaApp()

    data object FormularioComprador : RotaApp()

    data object FormularioProgramacaoAlimentacao : RotaApp()

    data object FormularioVenda : RotaApp()

    companion object {
        const val VALOR_PADRAO_NOME_USUARIO = "Usuario"
    }
}