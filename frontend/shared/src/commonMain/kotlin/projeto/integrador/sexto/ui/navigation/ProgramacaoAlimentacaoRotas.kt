package projeto.integrador.sexto.ui.navigation


import kotlinx.serialization.Serializable


sealed interface ProgramacaoAlimentacaoRotas : RotaApp {

    @Serializable
    object listagem : ProgramacaoAlimentacaoRotas

    @Serializable
    object formulario : ProgramacaoAlimentacaoRotas

    @Serializable
    data class edicao(val id: Long) : ProgramacaoAlimentacaoRotas
}
