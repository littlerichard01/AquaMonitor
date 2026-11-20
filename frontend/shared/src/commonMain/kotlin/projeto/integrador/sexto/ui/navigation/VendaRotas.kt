package projeto.integrador.sexto.ui.navigation


import kotlinx.serialization.Serializable


sealed interface VendaRotas : RotaApp {


    @Serializable
    object formulario : VendaRotas
}
