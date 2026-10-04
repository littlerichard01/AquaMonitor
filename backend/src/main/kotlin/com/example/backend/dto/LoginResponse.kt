package com.example.backend.dto

import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "Resposta contendo o token de acesso apos login da Loja.")
data class LoginResponse(
    @Schema(description = "Token JWT de acesso", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    val token: String,

    @Schema(description = "Tipo do token (padrao de mercado Bearer)", example = "Bearer")
    val tipo: String = "Bearer"
)
