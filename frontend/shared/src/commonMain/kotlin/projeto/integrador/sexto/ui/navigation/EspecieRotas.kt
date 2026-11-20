package projeto.integrador.sexto.ui.navigation

import kotlinx.serialization.Serializable

sealed interface EspecieRotas : RotaApp {

    @Serializable
    object formulario : EspecieRotas
}
