package projeto.integrador.sexto.ui.navigation

// Rotas do app representadas como uma hierarquia de sealed class.
// Vantagens sobre strings: compilador valida todas as rotas, nao ha typo.
// Cada subclasse representa uma tela, com seus argumentos tipados no construtor.
sealed class RotaApp {

    // Tela de Login (sem argumentos).
    data object Login : RotaApp()

    // Tela de Registo / Cadastro (sem argumentos).
    data object Cadastro : RotaApp()

    // Tela principal apos o login, recebe o nome do usuario como argumento.
    data class Home(val nomeUsuario: String = VALOR_PADRAO_NOME_USUARIO) : RotaApp()

    data object FormularioLoja : RotaApp()

    data object FormularioAquario : RotaApp()

    companion object {
        const val VALOR_PADRAO_NOME_USUARIO = "Usuario"
    }
}