package projeto.integrador.sexto.ui.navigation

import kotlinx.serialization.Serializable

sealed interface EspecieRotas : RotaApp {

    @Serializable
    object minhasEspecies : EspecieRotas

    @Serializable
    object formulario : EspecieRotas

    @Serializable
    data class edicao(val id: Long) : EspecieRotas
}