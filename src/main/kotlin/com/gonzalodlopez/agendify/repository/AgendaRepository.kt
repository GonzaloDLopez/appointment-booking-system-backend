package com.gonzalodlopez.agendify.repository

import com.gonzalodlopez.agendify.domain.Agenda
import com.gonzalodlopez.agendify.domain.PerfilProfesional
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import org.springframework.data.jpa.repository.Lock
import jakarta.persistence.LockModeType
import java.util.UUID

@Repository
interface AgendaRepository : JpaRepository<Agenda, UUID> {
    fun findByProfesional(profesional: PerfilProfesional): List<Agenda>
    fun findByActivaTrue(): List<Agenda>

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    fun findLockedById(id: UUID): Agenda?
}
