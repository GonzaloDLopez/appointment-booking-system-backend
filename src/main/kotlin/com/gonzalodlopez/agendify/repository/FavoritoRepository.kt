package com.gonzalodlopez.agendify.repository

import com.gonzalodlopez.agendify.domain.Favorito
import com.gonzalodlopez.agendify.domain.PerfilCliente
import com.gonzalodlopez.agendify.domain.PerfilProfesional
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface FavoritoRepository : JpaRepository<Favorito, UUID> {
    fun findByCliente(cliente: PerfilCliente): List<Favorito>
    fun findByClienteId(clienteId: Long): List<Favorito>
    fun existsByClienteAndProfesional(cliente: PerfilCliente, profesional: PerfilProfesional): Boolean
    fun findByClienteAndProfesional(cliente: PerfilCliente, profesional: PerfilProfesional): Favorito?
    fun findByClienteIdAndProfesionalId(clienteId: Long, profesionalId: Long): Favorito?
}
