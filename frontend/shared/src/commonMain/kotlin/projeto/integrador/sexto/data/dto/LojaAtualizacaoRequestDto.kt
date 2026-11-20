package projeto.integrador.sexto.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class LojaAtualizacaoRequestDto(
    val nome: String,
    val email: String,
    val senha: String? = null,
    val ativo: Boolean? = null
)
