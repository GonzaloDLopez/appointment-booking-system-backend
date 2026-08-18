package com.gonzalodlopez.agendify.repository

import com.gonzalodlopez.agendify.domain.DocumentoCliente
import com.gonzalodlopez.agendify.domain.PerfilCliente
import com.gonzalodlopez.agendify.domain.PerfilProfesional
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface DocumentoClienteRepository : JpaRepository<DocumentoCliente, UUID> {
    fun findByCliente(cliente: PerfilCliente): List<DocumentoCliente>
    fun findByProfesional(profesional: PerfilProfesional): List<DocumentoCliente>
}
