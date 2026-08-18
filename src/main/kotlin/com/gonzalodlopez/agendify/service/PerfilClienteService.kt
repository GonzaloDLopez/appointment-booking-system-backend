package com.gonzalodlopez.agendify.service

import org.springframework.stereotype.Service
import com.gonzalodlopez.agendify.domain.PerfilCliente
import com.gonzalodlopez.agendify.errors.NotFoundException
import com.gonzalodlopez.agendify.repository.PerfilClienteRepository
import com.gonzalodlopez.agendify.repository.PerfilProfesionalRepository
import com.gonzalodlopez.agendify.repository.TurnoRepository

@Service
class PerfilClienteService(
    private val perfilClienteRepository:     PerfilClienteRepository,
    private val perfilProfesionalRepository: PerfilProfesionalRepository,
    private val turnoRepository:             TurnoRepository
) {

    fun findById(id: Long): PerfilCliente =
        perfilClienteRepository.findById(id)
            .orElseThrow { NotFoundException("Cliente no encontrado con id: $id") }

    fun findAll(): List<PerfilCliente> = perfilClienteRepository.findAll()

    fun findByEmail(email: String): PerfilCliente {
        return perfilClienteRepository.findByUsuarioEmailIgnoreCase(email.trim())
            ?: throw NotFoundException("Cliente no encontrado con email: $email")
    }

    fun clientesDeProfesional(profesionalId: Long): List<PerfilCliente> {
        val perfil = perfilProfesionalRepository.findById(profesionalId)
            .orElseThrow { NotFoundException("Profesional no encontrado con id: $profesionalId") }
        return turnoRepository.findByAgendaProfesional(perfil)
            .mapNotNull { it.cliente }
            .distinctBy { it.id }
    }
}
