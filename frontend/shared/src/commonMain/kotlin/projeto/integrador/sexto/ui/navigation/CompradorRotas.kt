package projeto.integrador.sexto.ui.navigation


import kotlinx.serialization.Serializable

sealed interface CompradorRotas : RotaApp {

    @Serializable
    object formulario : CompradorRotas
}
