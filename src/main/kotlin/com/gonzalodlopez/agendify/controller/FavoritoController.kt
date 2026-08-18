package com.gonzalodlopez.agendify.controller

import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import com.gonzalodlopez.agendify.auth.AuthGuard
import com.gonzalodlopez.agendify.dto.FavoritoDto
import com.gonzalodlopez.agendify.dto.FavoritoToggleRequest
import com.gonzalodlopez.agendify.dto.Mapper
import com.gonzalodlopez.agendify.service.FavoritoService

@RestController
@RequestMapping("/favoritos")
class FavoritoController(
    private val service: FavoritoService,
    private val mapper:  Mapper,
    private val authGuard: AuthGuard
) {

    @GetMapping("/cliente/{clienteId}")
    fun listar(@PathVariable clienteId: Long): List<FavoritoDto> {
        authGuard.requireCliente(clienteId)
        return service.findByCliente(clienteId).map { mapper.toFavoritoDto(it) }
    }

    @PostMapping("/toggle")
    fun toggle(@Valid @RequestBody req: FavoritoToggleRequest): ResponseEntity<FavoritoDto> {
        authGuard.requireCliente(req.clienteId)
        val favorito = service.toggle(req.clienteId, req.profesionalId)
        return if (favorito != null) ResponseEntity.ok(mapper.toFavoritoDto(favorito))
        else                         ResponseEntity.noContent().build()
    }
}
