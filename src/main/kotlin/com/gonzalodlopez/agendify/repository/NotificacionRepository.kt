package com.gonzalodlopez.agendify.repository

import com.gonzalodlopez.agendify.domain.Notificacion
import com.gonzalodlopez.agendify.domain.Usuario
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface NotificacionRepository : JpaRepository<Notificacion, UUID> {
    fun findByUsuario(usuario: Usuario): List<Notificacion>
    fun findByUsuarioOrderByEnviadaEnDesc(usuario: Usuario): List<Notificacion>
    fun findByUsuarioAndLeidaFalse(usuario: Usuario): List<Notificacion>
    fun existsByUsuarioAndRecursoTipoAndRecursoId(usuario: Usuario, recursoTipo: String, recursoId: UUID?): Boolean
    fun findByUsuarioAndRecursoTipoAndRecursoId(usuario: Usuario, recursoTipo: String, recursoId: UUID?): List<Notificacion>
}
