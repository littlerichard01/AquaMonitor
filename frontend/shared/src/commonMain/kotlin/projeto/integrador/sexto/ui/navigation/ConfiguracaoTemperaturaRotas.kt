package projeto.integrador.sexto.ui.navigation

import kotlinx.serialization.Serializable

sealed interface ConfiguracaoTemperaturaRotas : RotaApp {

    @Serializable
    object listagem : ConfiguracaoTemperaturaRotas

    @Serializable
    object formulario : ConfiguracaoTemperaturaRotas

    @Serializable
    data class edicao(val id: Long) : ConfiguracaoTemperaturaRotas
}