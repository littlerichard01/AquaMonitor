package com.example.backend.service

import com.example.backend.dto.UsuarioCadastroRequest
import com.example.backend.dto.UsuarioLoginRequest
import com.example.backend.dto.UsuarioResponse
import com.example.backend.entity.Usuario
import com.example.backend.repository.UsuarioRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UsuarioService(
    private val usuarioRepository: UsuarioRepository
) {

    @Transactional
    fun cadastrar(request: UsuarioCadastroRequest): UsuarioResponse {
        val emailTratado = request.email.trim().lowercase()

        //Validar se o e-mail já está em uso
        if (usuarioRepository.existsByEmail(emailTratado)) {
            throw RuntimeException("Este e-mail já está cadastrado no sistema.")
        }

        //Transformar o DTO na Entidade
        val novoUsuario = Usuario(
            nome = request.nome.trim(),
            email = emailTratado,
            senha = request.senha // TODO: Criptografar no futuro!
        )

        val usuarioSalvo = usuarioRepository.save(novoUsuario)

        return UsuarioResponse.de(usuarioSalvo)
    }

    fun login(request: UsuarioLoginRequest): String {
        val emailTratado = request.email.trim().lowercase()

        //Buscar o usuário pelo e-mail
        val usuario = usuarioRepository.findByEmail(emailTratado)
            ?: throw RuntimeException("E-mail ou senha incorretos.")

        //Verificar a senha
        if (usuario.senha != request.senha) {
            throw RuntimeException("E-mail ou senha incorretos.")
        }

        return "Login realizado com sucesso! Bem-vindo, ${usuario.nome}."
    }
}
