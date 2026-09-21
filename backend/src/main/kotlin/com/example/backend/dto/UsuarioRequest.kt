package com.example.backend.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

@Schema(description = "Requisição para criar um novo usuário")
data class UsuarioCadastroRequest(
    @field:NotBlank(message = "O nome é obrigatório")
    @Schema(description = "Nome completo do usuário", example = "João Silva")
    val nome: String,

    @field:NotBlank(message = "O e-mail é obrigatório")
    @field:Email(message = "O e-mail deve ser válido")
    @Schema(description = "E-mail único do usuário", example = "joao@email.com")
    val email: String,

    @field:NotBlank(message = "A senha é obrigatória")
    @field:Size(min = 6, message = "A senha deve ter no mínimo 6 caracteres")
    @Schema(description = "Senha de acesso", example = "senha123")
    val senha: String
)

@Schema(description = "Requisição para realizar o login")
data class UsuarioLoginRequest(
    @field:NotBlank(message = "O e-mail é obrigatório")
    @field:Email(message = "O e-mail deve ser válido")
    @Schema(description = "E-mail cadastrado", example = "joao@email.com")
    val email: String,

    @field:NotBlank(message = "A senha é obrigatória")
    @Schema(description = "Senha do usuário", example = "senha123")
    val senha: String
)
