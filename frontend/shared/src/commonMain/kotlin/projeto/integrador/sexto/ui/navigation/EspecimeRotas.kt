package projeto.integrador.sexto.ui.navigation

import kotlinx.serialization.Serializable

sealed interface EspecimeRotas : RotaApp {

    @Serializable
    object listagem : EspecimeRotas

    @Serializable
    object formulario : EspecimeRotas

    @Serializable
    data class edicao(val id: Long) : EspecimeRotas
}