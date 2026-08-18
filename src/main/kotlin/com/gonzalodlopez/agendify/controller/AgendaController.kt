package com.gonzalodlopez.agendify.controller

import jakarta.validation.Valid
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.web.bind.annotation.*
import com.gonzalodlopez.agendify.auth.AuthGuard
import com.gonzalodlopez.agendify.dto.*
import com.gonzalodlopez.agendify.service.AgendaService
import java.time.LocalDate
import java.util.UUID

@RestController
@RequestMapping("/agendas")
class AgendaController(
    private val service: AgendaService,
    private val mapper:  Mapper,
    private val authGuard: AuthGuard
) {

    @GetMapping
    fun getAll(): List<AgendaDto> {
        authGuard.requireAdmin()
        return service.findAll().map { mapper.toAgendaDto(it) }
    }

    @GetMapping("/activas")
    fun getActivas(): List<AgendaResumenDto> = service.findActivas().map { mapper.toAgendaResumenDto(it) }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID): AgendaDto {
        authGuard.requireAgendaStaff(id)
        return mapper.toAgendaDto(service.findById(id))
    }

    @GetMapping("/profesional/{profesionalId}")
    fun getByProfesional(@PathVariable profesionalId: Long): List<AgendaDto> {
        authGuard.requireProfesionalOrAssignedAssistant(profesionalId)
        return service.findByProfesional(profesionalId).map { mapper.toAgendaDto(it) }
    }

    @PostMapping
    fun create(@Valid @RequestBody req: AgendaCreateRequest): AgendaDto {
        authGuard.requireProfesional(req.profesionalId)
        return mapper.toAgendaDto(service.create(req))
    }

    @PutMapping("/{id}")
    fun update(@PathVariable id: UUID, @Valid @RequestBody req: AgendaUpdateRequest): AgendaDto {
        authGuard.requireAgendaOwner(id)
        return mapper.toAgendaDto(service.update(id, req))
    }

    @DeleteMapping("/{id}")
    fun darDeBaja(@PathVariable id: UUID) {
        authGuard.requireAgendaOwner(id)
        service.darDeBaja(id)
    }

    // ── Configuración horaria ─────────────────────────────────────────────────

    @PutMapping("/{id}/configuraciones")
    fun reemplazarConfiguraciones(
        @PathVariable id: UUID,
        @Valid @RequestBody items: List<ConfiguracionHorariaDto>
    ): AgendaDto {
        authGuard.requireAgendaStaff(id)
        return mapper.toAgendaDto(service.reemplazarConfiguraciones(id, items))
    }

    @PostMapping("/{id}/configuraciones")
    fun agregarConfiguracion(
        @PathVariable id: UUID,
        @Valid @RequestBody dto: ConfiguracionHorariaDto
    ): AgendaDto {
        authGuard.requireAgendaStaff(id)
        return mapper.toAgendaDto(service.agregarConfiguracion(id, dto))
    }

    @DeleteMapping("/{id}/configuraciones/{configId}")
    fun eliminarConfiguracion(
        @PathVariable id: UUID,
        @PathVariable configId: UUID
    ): AgendaDto {
        authGuard.requireAgendaStaff(id)
        return mapper.toAgendaDto(service.eliminarConfiguracion(id, configId))
    }

    // ── Excepciones ───────────────────────────────────────────────────────────

    @PostMapping("/{id}/excepciones")
    fun agregarExcepcion(
        @PathVariable id: UUID,
        @Valid @RequestBody dto: ExcepcionAgendaDto
    ): AgendaDto {
        authGuard.requireAgendaOwner(id)
        return mapper.toAgendaDto(service.agregarExcepcion(id, dto))
    }

    @DeleteMapping("/{id}/excepciones/{excepcionId}")
    fun eliminarExcepcion(
        @PathVariable id: UUID,
        @PathVariable excepcionId: UUID
    ): AgendaDto {
        authGuard.requireAgendaOwner(id)
        return mapper.toAgendaDto(service.eliminarExcepcion(id, excepcionId))
    }

    // ── Slots disponibles ─────────────────────────────────────────────────────

    @GetMapping("/{id}/slots")
    fun slotsDisponibles(
        @PathVariable id: UUID,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) fecha: LocalDate
    ): List<SlotDto> = service.slotsDisponibles(id, fecha)
}
