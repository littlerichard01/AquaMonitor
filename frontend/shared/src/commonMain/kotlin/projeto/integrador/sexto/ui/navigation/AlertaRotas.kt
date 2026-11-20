package projeto.integrador.sexto.ui.navigation

import kotlinx.serialization.Serializable

sealed interface AlertaRotas : RotaApp {

    @Serializable
    object formulario : AlertaRotas

}