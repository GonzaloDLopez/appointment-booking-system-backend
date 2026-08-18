package com.gonzalodlopez.agendify.repository

import com.gonzalodlopez.agendify.domain.Agenda
import com.gonzalodlopez.agendify.domain.EstadoTurno
import com.gonzalodlopez.agendify.domain.PerfilCliente
import com.gonzalodlopez.agendify.domain.PerfilProfesional
import com.gonzalodlopez.agendify.domain.Turno
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.time.LocalDateTime
import java.util.UUID

@Repository
interface TurnoRepository : JpaRepository<Turno, UUID> {
    fun findByCliente(cliente: PerfilCliente): List<Turno>
    fun findByAgenda(agenda: Agenda): List<Turno>
    fun findByAgendaProfesional(profesional: PerfilProfesional): List<Turno>
    fun findByClienteAndEstadoAndIniciaEnBefore(cliente: PerfilCliente, estado: EstadoTurno, iniciaEn: LocalDateTime): List<Turno>
    fun findByAgendaAndEstadoNotAndIniciaEnLessThan(
        agenda: Agenda,
        estado: EstadoTurno,
        fin: LocalDateTime
    ): List<Turno>
}
