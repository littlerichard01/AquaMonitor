package projeto.integrador.sexto.ui.navigation


import kotlinx.serialization.Serializable


sealed interface ProgramacaoAlimentacaoRotas : RotaApp {


    @Serializable
    object formulario : ProgramacaoAlimentacaoRotas
}
