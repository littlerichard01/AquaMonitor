package projeto.integrador.sexto.ui.navigation

import kotlinx.serialization.Serializable

sealed interface LeituraTemperaturaRotas : RotaApp {
    @Serializable
    object formulario : LeituraTemperaturaRotas

    @Serializable
    data class edicao(val id: Long) : LeituraTemperaturaRotas
}
