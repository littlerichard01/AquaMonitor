package projeto.integrador.sexto.ui.navigation

import kotlinx.serialization.Serializable

sealed interface MonitoramentoRotas : RotaApp {
    @Serializable
    object listagem : MonitoramentoRotas
}
