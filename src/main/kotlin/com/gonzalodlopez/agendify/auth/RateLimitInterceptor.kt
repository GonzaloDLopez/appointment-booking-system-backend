package com.gonzalodlopez.agendify.auth

import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.servlet.HandlerInterceptor
import java.time.Clock
import java.util.concurrent.ConcurrentHashMap

@Component
class RateLimitInterceptor(
    private val objectMapper: ObjectMapper
) : HandlerInterceptor {
    private val clock = Clock.systemUTC()
    private data class Window(var startedAtMillis: Long, var requests: Int)
    private val windows = ConcurrentHashMap<String, Window>()
    private val windowMillis = 60_000L
    private val maxRequests = 30

    override fun preHandle(request: HttpServletRequest, response: HttpServletResponse, handler: Any): Boolean {
        val key = "${clientIp(request)}:${request.requestURI}"
        val now = clock.millis()
        val allowed = windows.compute(key) { _, current ->
            if (current == null || now - current.startedAtMillis >= windowMillis) Window(now, 1)
            else current.apply { requests += 1 }
        }!!.requests <= maxRequests

        if (allowed) return true
        response.status = 429
        response.contentType = MediaType.APPLICATION_JSON_VALUE
        response.writer.write(objectMapper.writeValueAsString(mapOf("status" to 429, "error" to "Too Many Requests", "message" to "Demasiadas solicitudes. Intenta nuevamente en un minuto", "path" to request.requestURI)))
        return false
    }

    private fun clientIp(request: HttpServletRequest): String = request.remoteAddr ?: "unknown"
}
