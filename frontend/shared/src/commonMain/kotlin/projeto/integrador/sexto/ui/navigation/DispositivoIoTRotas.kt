package projeto.integrador.sexto.ui.navigation

import kotlinx.serialization.Serializable

sealed interface DispositivoIoTRotas : RotaApp {

    @Serializable
    object listagem : DispositivoIoTRotas

    @Serializable
    object formulario : DispositivoIoTRotas

    @Serializable
    data class edicao(val id: Long) : DispositivoIoTRotas
}
