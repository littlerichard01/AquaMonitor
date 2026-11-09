package com.example.backend.config

import io.jsonwebtoken.ExpiredJwtException
import io.jsonwebtoken.JwtException
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.Date
import javax.crypto.SecretKey

@Configuration
class SegurancaConfig {

    @Bean
    fun tokenUtil(): TokenUtil {
        return TokenUtil()
    }

    @Bean
    fun passwordEncoder(): PasswordEncoder {
        return BCryptPasswordEncoder()
    }
}

class TokenUtil {

    @Value("\${jwt.secret}")
    private lateinit var chaveSecreta: String

    @Value("\${jwt.issuer:backend-aquario}")
    private lateinit var emissor: String

    private val chave: SecretKey by lazy {
        // A jjwt exige chave de 256 bits (32 bytes) para HS256. O segredo do .env
        // pode ser mais curto, entao derivamos 32 bytes deterministicos via SHA-256.
        val bytes = MessageDigest.getInstance("SHA-256")
            .digest(chaveSecreta.toByteArray(StandardCharsets.UTF_8))
        Keys.hmacShaKeyFor(bytes)
    }

    fun gerarToken(email: String): String {
        val agora = Instant.now()
        return Jwts.builder()
            .issuer(emissor)
            .subject(email)
            .issuedAt(Date.from(agora))
            .expiration(Date.from(agora.plus(2, ChronoUnit.HOURS)))
            .signWith(chave)
            .compact()
    }

    fun validarToken(token: String): Boolean {
        return try {
            Jwts.parser()
                .verifyWith(chave)
                .requireIssuer(emissor)
                .build()
                .parseSignedClaims(token)
            true
        } catch (ex: JwtException) {
            false
        } catch (ex: IllegalArgumentException) {
            false
        }
    }

    fun extrairEmailDoToken(token: String): String? {
        return try {
            Jwts.parser()
                .verifyWith(chave)
                .requireIssuer(emissor)
                .build()
                .parseSignedClaims(token)
                .payload
                .subject
        } catch (ex: ExpiredJwtException) {
            null
        } catch (ex: JwtException) {
            null
        } catch (ex: IllegalArgumentException) {
            null
        }
    }
}
