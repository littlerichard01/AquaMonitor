package com.example.backend.service

import com.example.backend.config.TokenUtil
import com.example.backend.dto.LojaLoginRequest
import com.example.backend.dto.LojaRequest
import com.example.backend.dto.LojaResponse
import com.example.backend.dto.LoginResponse
import com.example.backend.entity.Loja
import com.example.backend.exception.CredenciaisIncorretasException
import com.example.backend.exception.EmailJaCadastradoException
import com.example.backend.exception.ErroValidacaoException
import com.example.backend.repository.LojaRepository
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class LojaService(
    private val lojaRepository: LojaRepository,
    private val passwordEncoder: PasswordEncoder,
    private val tokenUtil: TokenUtil
) {

    @Transactional
    fun cadastrar(request: LojaRequest): LojaResponse {
        val emailTratado = request.email.trim().lowercase()

        if (lojaRepository.existsByEmail(emailTratado)) {
            throw EmailJaCadastradoException("Este email ja esta cadastrado no sistema.")
        }

        val senhaLimpaNaoNula: String? = request.senha
        val senhaLimpa: String = requireNotNull(senhaLimpaNaoNula) { "Senha nao informada." }
        val senhaCriptografadaRaw: CharSequence? = passwordEncoder.encode(senhaLimpa)
        val senhaCriptografada: String = senhaCriptografadaRaw.toString()

        val novaLoja = Loja(
            nome = request.nome.trim(),
            email = emailTratado,
            senha = senhaCriptografada,
            ativo = request.ativo ?: true
        )

        val lojaSalva = lojaRepository.save(novaLoja)
        return LojaResponse.de(lojaSalva)
    }

    fun login(request: LojaLoginRequest): LoginResponse {
        val emailTratado = request.email.trim().lowercase()

        val loja = lojaRepository.findByEmail(emailTratado)
            ?: throw CredenciaisIncorretasException("Email ou senha incorretos.")

        if (!loja.ativo) {
            throw CredenciaisIncorretasException("Conta inativa, contate o suporte.")
        }

        if (!passwordEncoder.matches(request.senha, loja.senha)) {
            throw CredenciaisIncorretasException("Email ou senha incorretos.")
        }

        val token = tokenUtil.gerarToken(loja.email)
        return LoginResponse(token = token)
    }

    fun buscarLojaAutenticada(): Loja {
        val authentication = SecurityContextHolder.getContext().authentication
            ?: throw CredenciaisIncorretasException("Loja nao autenticada.")

        val email = authentication.name
        return lojaRepository.findByEmail(email)
            ?: throw CredenciaisIncorretasException("Loja autenticada nao encontrada.")
    }

    fun buscarPorEmail(email: String): Loja? {
        val emailTratado = email.trim().lowercase()
        return lojaRepository.findByEmail(emailTratado)
    }
}
