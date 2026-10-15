package projeto.integrador.sexto.ui.navigation

sealed class RotaApp {

    data class Login(val mensagemExito: String? = null) : RotaApp()

    data object Cadastro : RotaApp()

    data class Home(val nomeUsuario: String = "Usuario") : RotaApp()

    data object FormularioLoja : RotaApp()

    data object FormularioAquario : RotaApp()

    data object FormularioConfiguracaoTemperatura : RotaApp()

    data object FormularioLeituraTemperatura : RotaApp()

    data object FormularioComprador : RotaApp()

    data object FormularioProgramacaoAlimentacao : RotaApp()

    data object FormularioVenda : RotaApp()

    data object FormularioEspecie : RotaApp()

    data object FormularioDispositivoIoT : RotaApp()

    data object FormularioEspecime : RotaApp()

    data object FormularioAlerta : RotaApp()
}