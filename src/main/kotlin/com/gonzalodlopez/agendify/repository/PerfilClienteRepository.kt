package com.gonzalodlopez.agendify.repository

import com.gonzalodlopez.agendify.domain.PerfilCliente
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface PerfilClienteRepository : JpaRepository<PerfilCliente, Long> {
    fun findByUsuarioEmailIgnoreCase(email: String): PerfilCliente?
}
