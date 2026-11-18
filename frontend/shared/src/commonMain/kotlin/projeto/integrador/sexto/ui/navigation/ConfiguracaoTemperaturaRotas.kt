package projeto.integrador.sexto.ui.navigation

import kotlinx.serialization.Serializable

sealed interface ConfiguracaoTemperaturaRotas : RotaApp {
    @Serializable
    object formulario : ConfiguracaoTemperaturaRotas
}