package com.gonzalodlopez.agendify.repository

import com.gonzalodlopez.agendify.domain.Factura
import com.gonzalodlopez.agendify.domain.PerfilCliente
import com.gonzalodlopez.agendify.domain.PerfilProfesional
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface FacturaRepository : JpaRepository<Factura, UUID> {
    fun findByCliente(cliente: PerfilCliente): List<Factura>
    fun findByProfesional(profesional: PerfilProfesional): List<Factura>
}
