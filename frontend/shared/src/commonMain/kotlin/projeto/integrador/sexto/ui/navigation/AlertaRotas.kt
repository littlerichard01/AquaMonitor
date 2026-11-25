package projeto.integrador.sexto.ui.navigation

import kotlinx.serialization.Serializable

sealed interface AlertaRotas : RotaApp {

    @Serializable
    object listagem : AlertaRotas

    @Serializable
    object formulario : AlertaRotas

    @Serializable
    data class edicao(val id: Long) : AlertaRotas

}