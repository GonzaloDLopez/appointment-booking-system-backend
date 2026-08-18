package com.gonzalodlopez.agendify.controller

import jakarta.validation.Valid
import org.springframework.web.bind.annotation.*
import com.gonzalodlopez.agendify.auth.AuthGuard
import com.gonzalodlopez.agendify.dto.Mapper
import com.gonzalodlopez.agendify.dto.ProfesionalDto
import com.gonzalodlopez.agendify.dto.ProfesionalSummaryDto
import com.gonzalodlopez.agendify.dto.ProfesionalUpdateRequest
import com.gonzalodlopez.agendify.service.PerfilProfesionalService
import java.time.LocalDate

@RestController
@RequestMapping("/profesionales")
class PerfilProfesionalController(
    private val service: PerfilProfesionalService,
    private val mapper:  Mapper,
    private val authGuard: AuthGuard
) {

    @GetMapping
    fun buscar(
        @RequestParam(required = false) query: String?,
        @RequestParam(required = false) especialidad: String?,
        @RequestParam(required = false) localidad: String?,
        @RequestParam(required = false) fechaDeseada: LocalDate?
    ): List<ProfesionalSummaryDto> =
        service.buscar(query, especialidad, localidad, fechaDeseada).map { mapper.toProfesionalSummaryDto(it) }

    @GetMapping("/destacados")
    fun destacados(): List<ProfesionalSummaryDto> =
        service.findDestacados().map { mapper.toProfesionalSummaryDto(it) }

    @GetMapping("/{id}")
    fun detalle(@PathVariable id: Long): ProfesionalDto {
        val perfil  = service.findById(id)
        val agendas = service.agendasDe(id)
        return mapper.toProfesionalDto(perfil, agendas)
    }

    @PutMapping("/{id}")
    fun actualizar(@PathVariable id: Long, @Valid @RequestBody req: ProfesionalUpdateRequest): ProfesionalDto {
        authGuard.requireProfesional(id)
        val perfil  = service.update(id, req)
        val agendas = service.agendasDe(id)
        return mapper.toProfesionalDto(perfil, agendas)
    }
}
