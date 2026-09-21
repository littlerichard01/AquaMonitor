package com.example.backend.entity

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "usuarios")
class Usuario(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(name = "nome", nullable = false)
    var nome: String,

    @Column(name = "email", nullable = false, unique = true)
    var email: String,

    @Column(name = "senha", nullable = false)
    var senha: String,

    @Enumerated(EnumType.STRING)
    @Column(name = "permissao", nullable = false, length = 20)
    var permissao: PermissaoUsuario = PermissaoUsuario.USER,

    @Column(name = "criado_em", nullable = false, updatable = false)
    var criadoEm: LocalDateTime = LocalDateTime.now(),

    @Column(name = "atualizado_em", nullable = false)
    var atualizadoEm: LocalDateTime = LocalDateTime.now()
) {

    @PreUpdate
    fun preAtualizar() {
        atualizadoEm = LocalDateTime.now()
    }
}

enum class PermissaoUsuario {
    USER,
    ADMIN
}
