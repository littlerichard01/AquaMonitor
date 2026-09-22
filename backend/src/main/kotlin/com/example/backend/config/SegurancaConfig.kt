package com.example.backend.config

import org.mindrot.jbcrypt.BCrypt
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class SegurancaConfig {

    @Bean
    fun criptografiaSenha(): CriptografiaUtil {
        return CriptografiaUtil()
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
