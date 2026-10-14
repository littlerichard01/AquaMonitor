package projeto.integrador.sexto.ui.navigation

sealed class RotaApp {

    data class Login(val mensagemExito: String? = null) : RotaApp()

    data object Cadastro : RotaApp()

    data class Home(val nomeUsuario: String = "Usuario") : RotaApp()

    data object FormularioLoja : RotaApp()

    data object FormularioAquario : RotaApp()

    data object FormularioEspecie : RotaApp()

    data object FormularioDispositivoIoT : RotaApp()
}