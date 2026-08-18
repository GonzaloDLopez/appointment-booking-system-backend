package com.gonzalodlopez.agendify.repository

import com.gonzalodlopez.agendify.domain.HistorialTurno
import com.gonzalodlopez.agendify.domain.Turno
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface HistorialTurnoRepository : JpaRepository<HistorialTurno, UUID> {
    fun findByTurno(turno: Turno): List<HistorialTurno>
}
