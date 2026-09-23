package com.example.backend.service

import com.example.backend.config.CriptografiaUtil
import com.example.backend.dto.UsuarioCadastroRequest
import com.example.backend.dto.UsuarioLoginRequest
import com.example.backend.dto.UsuarioResponse
import com.example.backend.entity.Usuario
import com.example.backend.repository.UsuarioRepository
import com.example.backend.config.TokenUtil
import com.example.backend.dto.LoginResponse
import com.example.backend.exception.CredenciaisIncorretasException
import com.example.backend.exception.EmailJaCadastradoException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UsuarioService(
    private val usuarioRepository: UsuarioRepository,
    private val criptografiaUtil: CriptografiaUtil,
    private val tokenUtil: TokenUtil
) {

    @Transactional
    fun cadastrar(request: UsuarioCadastroRequest): UsuarioResponse {
        val emailTratado = request.email.trim().lowercase()

        //Validar se o e-mail já está em uso
        if (usuarioRepository.existsByEmail(emailTratado)) {
            throw EmailJaCadastradoException("Este e-mail já está cadastrado no sistema.")
        }

        val senhaCriptografada = criptografiaUtil.criptografar(request.senha)

        //Transformar o DTO na Entidade
        val novoUsuario = Usuario(
            nome = request.nome.trim(),
            email = emailTratado,
            senha = senhaCriptografada
        )

        val usuarioSalvo = usuarioRepository.save(novoUsuario)

        return UsuarioResponse.de(usuarioSalvo)
    }

    fun login(request: UsuarioLoginRequest): LoginResponse {
        val emailTratado = request.email.trim().lowercase()

        //Buscar o usuário pelo e-mail
        val usuario = usuarioRepository.findByEmail(emailTratado)
            ?: throw CredenciaisIncorretasException("E-mail ou senha incorretos.")

        //Verificar a senha
        if (!criptografiaUtil.verificar(request.senha, usuario.senha)) {
            throw CredenciaisIncorretasException("E-mail ou senha incorretos.")
        }

        val token = tokenUtil.gerarToken(usuario.email)
        return LoginResponse(token = token)
    }
}
