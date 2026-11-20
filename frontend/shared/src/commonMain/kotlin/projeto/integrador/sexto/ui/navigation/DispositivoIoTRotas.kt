package projeto.integrador.sexto.ui.navigation

import kotlinx.serialization.Serializable

sealed interface DispositivoIoTRotas : RotaApp {

    @Serializable
    object formulario : DispositivoIoTRotas
}
