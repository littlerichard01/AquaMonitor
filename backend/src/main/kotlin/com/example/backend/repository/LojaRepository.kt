package com.example.backend.repository

import com.example.backend.entity.Loja
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface LojaRepository : JpaRepository<Loja, Long> {

    fun findByEmail(email: String): Loja?

    fun existsByEmail(email: String): Boolean
}
