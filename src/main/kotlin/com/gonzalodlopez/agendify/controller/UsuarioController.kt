package com.gonzalodlopez.agendify.controller

import jakarta.validation.Valid
import org.springframework.web.bind.annotation.*
import com.gonzalodlopez.agendify.auth.AuthGuard
import com.gonzalodlopez.agendify.dto.Mapper
import com.gonzalodlopez.agendify.dto.UsuarioDto
import com.gonzalodlopez.agendify.dto.UsuarioUpdateRequest
import com.gonzalodlopez.agendify.service.UsuarioService

@RestController
@RequestMapping("/usuarios")
class UsuarioController(
    private val usuarioService: UsuarioService,
    private val mapper:         Mapper,
    private val authGuard: AuthGuard
) {

    @GetMapping
    fun getAll(@RequestParam(required = false) rol: String?): List<UsuarioDto> {
        val usuario = authGuard.requireAuthenticated()
        if (!usuario.esAdmin()) {
            val rolNormalizado = rol?.uppercase()
            if (!(usuario.esProfesional() && rolNormalizado == "ASISTENTE")) {
                throw com.gonzalodlopez.agendify.errors.ForbiddenException("No tienes permiso para consultar esta lista")
            }
        }
        return (rol?.let { usuarioService.findByRol(it) } ?: usuarioService.findAll()).map { mapper.toUsuarioDto(it) }
    }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: Long): UsuarioDto {
        authGuard.requireUser(id)
        return mapper.toUsuarioDto(usuarioService.findById(id))
    }

    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @Valid @RequestBody req: UsuarioUpdateRequest): UsuarioDto {
        authGuard.requireUser(id)
        return mapper.toUsuarioDto(usuarioService.updatePerfil(id, req))
    }

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long) {
        authGuard.requireAdmin()
        usuarioService.delete(id)
    }
}
