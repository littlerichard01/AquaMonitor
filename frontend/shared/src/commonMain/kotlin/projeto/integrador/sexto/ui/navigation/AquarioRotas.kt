package projeto.integrador.sexto.ui.navigation

import kotlinx.serialization.Serializable

sealed interface AquarioRotas : RotaApp {

    @Serializable
    object formulario : AquarioRotas

    @Serializable
    data class edicao(val id: Long) : AquarioRotas

    @Serializable
    object meusAquarios : AquarioRotas
}