package com.gonzalodlopez.agendify.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import com.gonzalodlopez.agendify.domain.EstadoAsignacionAsistente
import com.gonzalodlopez.agendify.domain.PerfilProfesional
import com.gonzalodlopez.agendify.domain.ProfesionalAsistente
import com.gonzalodlopez.agendify.domain.Turno
import com.gonzalodlopez.agendify.dto.TurnoCreateRequest
import com.gonzalodlopez.agendify.dto.TurnoUpdateRequest
import com.gonzalodlopez.agendify.errors.BusinessException
import com.gonzalodlopez.agendify.errors.ConflictException
import com.gonzalodlopez.agendify.errors.NotFoundException
import com.gonzalodlopez.agendify.repository.AgendaRepository
import com.gonzalodlopez.agendify.repository.PerfilProfesionalRepository
import com.gonzalodlopez.agendify.repository.ProfesionalAsistenteRepository
import com.gonzalodlopez.agendify.repository.TurnoRepository
import com.gonzalodlopez.agendify.repository.UsuarioRepository
import java.util.UUID

@Service
class AsistenteService(
    private val profesionalAsistenteRepository: ProfesionalAsistenteRepository,
    private val perfilProfesionalRepository:    PerfilProfesionalRepository,
    private val usuarioRepository:              UsuarioRepository,
    private val turnoRepository:                TurnoRepository,
    private val agendaRepository:               AgendaRepository,
    private val turnoService:                   TurnoService
) {

    fun profesionalesDe(asistenteId: Long): List<ProfesionalAsistente> {
        val asistente = usuarioRepository.findById(asistenteId)
            .orElseThrow { NotFoundException("Usuario asistente no encontrado con id: $asistenteId") }
        if (!asistente.esAsistente()) {
            throw BusinessException("El usuario no tiene rol ASISTENTE")
        }
        return profesionalAsistenteRepository.findByAsistente(asistente)
    }

    fun asistentesDe(profesionalId: Long): List<ProfesionalAsistente> {
        val perfil = perfilProfesionalRepository.findById(profesionalId)
            .orElseThrow { NotFoundException("Profesional no encontrado con id: $profesionalId") }
        return profesionalAsistenteRepository.findByProfesional(perfil)
    }

    fun turnosDeAsistente(asistenteId: Long): List<Turno> {
        val asignaciones = profesionalesAceptadosDe(asistenteId)
        return asignaciones.flatMap { turnoRepository.findByAgendaProfesional(it.profesional) }
    }

    @Transactional
    fun reservarTurno(asistenteId: Long, req: TurnoCreateRequest): Turno {
        val agenda = agendaRepository.findById(req.agendaId)
            .orElseThrow { NotFoundException("Agenda no encontrada con id: ${req.agendaId}") }
        validarProfesionalAsignado(asistenteId, agenda.profesional)
        return turnoService.reservar(req)
    }

    @Transactional
    fun modificarTurno(asistenteId: Long, turnoId: UUID, req: TurnoUpdateRequest): Turno {
        val turno = turnoService.findById(turnoId)
        validarProfesionalAsignado(asistenteId, turno.agenda.profesional)
        return turnoService.modificar(turnoId, req)
    }

    @Transactional
    fun actualizarNotasTurno(asistenteId: Long, turnoId: UUID, notas: String): Turno {
        val turno = turnoService.findById(turnoId)
        validarProfesionalAsignado(asistenteId, turno.agenda.profesional)
        return turnoService.actualizarNotas(turnoId, notas)
    }

    @Transactional
    fun cancelarTurno(asistenteId: Long, turnoId: UUID, motivo: String? = null): Turno {
        val turno = turnoService.findById(turnoId)
        validarProfesionalAsignado(asistenteId, turno.agenda.profesional)
        return turnoService.cancelar(turnoId, motivo)
    }

    @Transactional
    fun asignar(profesionalId: Long, asistenteEmail: String): ProfesionalAsistente {
        val profesional = perfilProfesionalRepository.findById(profesionalId)
            .orElseThrow { NotFoundException("Profesional no encontrado con id: $profesionalId") }
        val asistente = usuarioRepository.findByEmail(asistenteEmail.trim())
            ?: throw NotFoundException("No encontramos un asistente registrado con ese email")
        if (!asistente.esAsistente()) {
            throw BusinessException("El email ingresado no corresponde a un usuario con rol ASISTENTE")
        }
        val existente = profesionalAsistenteRepository.findByProfesionalAndAsistente(profesional, asistente)
        if (existente != null) {
            if (existente.estado == EstadoAsignacionAsistente.RECHAZADA) {
                existente.estado = EstadoAsignacionAsistente.PENDIENTE
                return profesionalAsistenteRepository.save(existente)
            }
            throw ConflictException("Ya existe una invitacion para ese asistente")
        }
        return profesionalAsistenteRepository.save(
            ProfesionalAsistente(profesional = profesional, asistente = asistente)
        )
    }

    @Transactional
    fun aceptar(asistenteId: Long, asignacionId: UUID): ProfesionalAsistente {
        val asignacion = asignacionDelAsistente(asistenteId, asignacionId)
        asignacion.estado = EstadoAsignacionAsistente.ACEPTADA
        return profesionalAsistenteRepository.save(asignacion)
    }

    @Transactional
    fun rechazar(asistenteId: Long, asignacionId: UUID): ProfesionalAsistente {
        val asignacion = asignacionDelAsistente(asistenteId, asignacionId)
        asignacion.estado = EstadoAsignacionAsistente.RECHAZADA
        return profesionalAsistenteRepository.save(asignacion)
    }

    @Transactional
    fun desasignar(id: UUID) {
        val asignacion = profesionalAsistenteRepository.findById(id)
            .orElseThrow { NotFoundException("Asignación no encontrada con id: $id") }
        profesionalAsistenteRepository.delete(asignacion)
    }

    private fun validarProfesionalAsignado(asistenteId: Long, profesional: PerfilProfesional) {
        val asignado = profesionalesAceptadosDe(asistenteId).any { it.profesional.id == profesional.id }
        if (!asignado) {
            throw BusinessException("El asistente no tiene asignada esta agenda")
        }
    }

    private fun profesionalesAceptadosDe(asistenteId: Long): List<ProfesionalAsistente> {
        val asistente = usuarioRepository.findById(asistenteId)
            .orElseThrow { NotFoundException("Usuario asistente no encontrado con id: $asistenteId") }
        if (!asistente.esAsistente()) {
            throw BusinessException("El usuario no tiene rol ASISTENTE")
        }
        return profesionalAsistenteRepository.findByAsistenteAndEstado(asistente, EstadoAsignacionAsistente.ACEPTADA)
    }

    private fun asignacionDelAsistente(asistenteId: Long, asignacionId: UUID): ProfesionalAsistente {
        val asistente = usuarioRepository.findById(asistenteId)
            .orElseThrow { NotFoundException("Usuario asistente no encontrado con id: $asistenteId") }
        val asignacion = profesionalAsistenteRepository.findById(asignacionId)
            .orElseThrow { NotFoundException("Asignacion no encontrada con id: $asignacionId") }
        if (asignacion.asistente.id != asistente.id) {
            throw BusinessException("No podes responder una invitacion de otro asistente")
        }
        return asignacion
    }
}
