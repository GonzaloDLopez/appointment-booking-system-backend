package com.gonzalodlopez.agendify.controller

import jakarta.validation.Valid
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import com.gonzalodlopez.agendify.dto.ActivarRolRequest
import com.gonzalodlopez.agendify.auth.AuthGuard
import com.gonzalodlopez.agendify.dto.AuthResponse
import com.gonzalodlopez.agendify.dto.GoogleLoginRequest
import com.gonzalodlopez.agendify.dto.LoginRequest
import com.gonzalodlopez.agendify.dto.RegistroRequest
import com.gonzalodlopez.agendify.dto.SeleccionRolRequest
import com.gonzalodlopez.agendify.service.AuthService

@RestController
@RequestMapping("/auth")
class AuthController(
    private val authService: AuthService,
    private val authGuard: AuthGuard
) {

    @PostMapping("/login")
    fun login(@Valid @RequestBody req: LoginRequest): AuthResponse =
        authService.login(req)

    @PostMapping("/registro")
    fun registro(@Valid @RequestBody req: RegistroRequest): AuthResponse =
        authService.registrar(req)

    @PostMapping("/google")
    fun google(@Valid @RequestBody req: GoogleLoginRequest): AuthResponse =
        authService.loginConGoogle(req)

    @GetMapping("/me")
    fun me(): AuthResponse =
        authService.me(authGuard.requireAuthenticated(allowPendingRole = true).id!!)

    @PostMapping("/select-role")
    fun selectRole(@Valid @RequestBody req: SeleccionRolRequest): AuthResponse =
        authService.seleccionarRol(authGuard.requireAuthenticated(allowPendingRole = true).id!!, req)

    @PostMapping("/activate-role")
    fun activateRole(@Valid @RequestBody req: ActivarRolRequest): AuthResponse =
        authService.activarRol(authGuard.requireAuthenticated().id!!, req)
}
