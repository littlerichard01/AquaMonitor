package projeto.integrador.sexto.ui.navigation

import kotlinx.serialization.Serializable

sealed interface EspecimeRotas : RotaApp {

    @Serializable
    object formulario : EspecimeRotas

}