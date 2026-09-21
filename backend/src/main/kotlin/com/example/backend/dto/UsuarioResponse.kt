package com.example.backend.dto

import com.example.backend.entity.Usuario
import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "Resposta contendo os dados de um Usuário.")
data class UsuarioResponse(
    @Schema(description = "ID do usuário no banco de dados", example = "1")
    val id: Long,

    @Schema(description = "Nome do usuário", example = "João Silva")
    val nome: String,

    @Schema(description = "E-mail do usuário", example = "joao@email.com")
    val email: String
) {
    companion object {
        fun de(entidade: Usuario): UsuarioResponse {
            return UsuarioResponse(
                id = entidade.id!!,
                nome = entidade.nome,
                email = entidade.email
            )
        }
    }
}
