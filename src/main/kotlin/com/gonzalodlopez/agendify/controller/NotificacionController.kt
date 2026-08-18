package com.gonzalodlopez.agendify.controller

import org.springframework.web.bind.annotation.*
import com.gonzalodlopez.agendify.auth.AuthGuard
import com.gonzalodlopez.agendify.dto.Mapper
import com.gonzalodlopez.agendify.dto.NotificacionDto
import com.gonzalodlopez.agendify.service.NotificacionService
import java.util.UUID

@RestController
@RequestMapping("/notificaciones")
class NotificacionController(
    private val service: NotificacionService,
    private val mapper:  Mapper,
    private val authGuard: AuthGuard
) {

    @GetMapping("/usuario/{usuarioId}")
    fun listar(@PathVariable usuarioId: Long): List<NotificacionDto> {
        authGuard.requireUser(usuarioId)
        return service.findByUsuario(usuarioId).map { mapper.toNotificacionDto(it) }
    }

    @PatchMapping("/{id}/leer")
    fun marcarLeida(@PathVariable id: UUID): NotificacionDto {
        authGuard.requireNotificationOwner(id)
        return mapper.toNotificacionDto(service.marcarLeida(id))
    }

    @PatchMapping("/usuario/{usuarioId}/leer-todas")
    fun marcarTodasLeidas(@PathVariable usuarioId: Long) {
        authGuard.requireUser(usuarioId)
        service.marcarTodasLeidas(usuarioId)
    }
}
