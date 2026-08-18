package com.gonzalodlopez.agendify.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import com.gonzalodlopez.agendify.domain.PerfilProfesional
import com.gonzalodlopez.agendify.domain.ResenaProfesional
import com.gonzalodlopez.agendify.domain.Turno
import java.util.UUID

@Repository
interface ResenaProfesionalRepository : JpaRepository<ResenaProfesional, UUID> {
    fun findByProfesionalOrderByCreadaEnDesc(profesional: PerfilProfesional): List<ResenaProfesional>
    fun existsByTurno(turno: Turno): Boolean
}
