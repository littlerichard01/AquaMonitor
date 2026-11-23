package projeto.integrador.sexto.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class EspecimeResponseDto(
    val id: Long,
    val identificacao: String,
    val preco: Double,
    val status: String,
    val observacoes: String? = null,
    val dataEntrada: String,
    val especieId: Long,
    val aquarioId: Long? = null
)
