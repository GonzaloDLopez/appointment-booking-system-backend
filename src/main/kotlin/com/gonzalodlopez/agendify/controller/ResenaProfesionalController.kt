package com.gonzalodlopez.agendify.controller

import jakarta.validation.Valid
import org.springframework.web.bind.annotation.*
import com.gonzalodlopez.agendify.auth.AuthGuard
import com.gonzalodlopez.agendify.dto.Mapper
import com.gonzalodlopez.agendify.dto.ResenaCreateRequest
import com.gonzalodlopez.agendify.dto.ResenaDto
import com.gonzalodlopez.agendify.errors.ForbiddenException
import com.gonzalodlopez.agendify.service.ResenaProfesionalService

@RestController
@RequestMapping("/resenas")
class ResenaProfesionalController(
    private val service: ResenaProfesionalService,
    private val mapper: Mapper,
    private val authGuard: AuthGuard
) {

    @GetMapping("/profesional/{profesionalId}")
    fun getByProfesional(@PathVariable profesionalId: Long): List<ResenaDto> =
        service.findByProfesional(profesionalId).map { mapper.toResenaDto(it) }

    @PostMapping
    fun crear(@Valid @RequestBody req: ResenaCreateRequest): ResenaDto {
        val usuario = authGuard.requireAuthenticated()
        val clienteId = usuario.perfilCliente?.id
            ?: throw ForbiddenException("Solo clientes pueden dejar resenas")
        return mapper.toResenaDto(service.crear(clienteId, req))
    }
}
