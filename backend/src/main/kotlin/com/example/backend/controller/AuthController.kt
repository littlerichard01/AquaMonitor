package com.example.backend.controller

import com.example.backend.dto.UsuarioCadastroRequest
import com.example.backend.dto.UsuarioLoginRequest
import com.example.backend.dto.UsuarioResponse
import com.example.backend.service.UsuarioService
import com.example.backend.dto.LoginResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*


@RestController
@RequestMapping("/api/auth")
@Tag(
    name = "Autenticação", description = "Endpoints para cadastro e login de usuários"
)
class AuthController(
    private val usuarioService: UsuarioService
) {

    @PostMapping("/cadastrar")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastrar um novo usuário no sistema")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "201", description = "Usuário cadastrado com sucesso"),
            ApiResponse(responseCode = "400", description = "Dados inválidos ou e-mail já cadastrado")
        ]
    )
    fun cadastrar(@Valid @RequestBody request: UsuarioCadastroRequest): UsuarioResponse {
        return usuarioService.cadastrar(request)
    }

    @PostMapping("/login")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Realizar o login do usuário")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "Login realizado com sucesso"),
            ApiResponse(responseCode = "401", description = "E-mail ou senha incorretos")
        ]
    )
    fun login(@Valid @RequestBody request: UsuarioLoginRequest): LoginResponse { 
        return usuarioService.login(request)
    }
}
