package projeto.integrador.sexto.ui.navigation


import kotlinx.serialization.Serializable

sealed interface CompradorRotas : RotaApp {

    @Serializable
    object listagem : CompradorRotas

    @Serializable
    object formulario : CompradorRotas

    @Serializable
    data class edicao(val id: Long) : CompradorRotas
}
