package com.example.backend.config

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import org.mindrot.jbcrypt.BCrypt
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.time.Instant
import java.time.temporal.ChronoUnit

@Configuration
class SegurancaConfig {

    @Bean
    fun criptografiaSenha(): CriptografiaUtil {
        return CriptografiaUtil()
    }

    @Bean
    fun tokenUtil(): TokenUtil {
        return TokenUtil()
    }
}

class CriptografiaUtil {
    //Transforma a senha em uma hash segura e ilegível
    fun criptografar(senhaLimpa: String): String {
        return BCrypt.hashpw(senhaLimpa, BCrypt.gensalt())
    }

    //Compara se a senha digitada no login bate com a hash salva no banco
    fun verificar(senhaLimpa: String, senhaCriptografada: String): Boolean {
        return BCrypt.checkpw(senhaLimpa, senhaCriptografada)
    }
}

class TokenUtil {

    @Value("\${jwt.secret}")
    private lateinit var chaveSecreta: String

    fun gerarToken(email: String): String {
        val algoritmo = Algorithm.HMAC256(chaveSecreta)

        return JWT.create()
            .withIssuer("backend-aquario")
            .withSubject(email)
            .withExpiresAt(Instant.now().plus(2, ChronoUnit.HOURS)) //O token expira em 2 horas
            .sign(algoritmo)
    }
}