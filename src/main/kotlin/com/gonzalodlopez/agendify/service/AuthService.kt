package com.gonzalodlopez.agendify.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import com.gonzalodlopez.agendify.auth.AuthTokenService
import com.gonzalodlopez.agendify.auth.GoogleTokenVerifier
import com.gonzalodlopez.agendify.auth.PasswordService
import com.gonzalodlopez.agendify.domain.PerfilCliente
import com.gonzalodlopez.agendify.domain.PerfilProfesional
import com.gonzalodlopez.agendify.domain.ServicioProfesional
import com.gonzalodlopez.agendify.domain.Usuario
import com.gonzalodlopez.agendify.dto.AuthResponse
import com.gonzalodlopez.agendify.dto.ActivarRolRequest
import com.gonzalodlopez.agendify.dto.GoogleLoginRequest
import com.gonzalodlopez.agendify.dto.LoginRequest
import com.gonzalodlopez.agendify.dto.Mapper
import com.gonzalodlopez.agendify.dto.RegistroRequest
import com.gonzalodlopez.agendify.dto.SeleccionRolRequest
import com.gonzalodlopez.agendify.dto.ServicioProfesionalDto
import com.gonzalodlopez.agendify.errors.BusinessException
import com.gonzalodlopez.agendify.errors.ConflictException
import com.gonzalodlopez.agendify.errors.NotFoundException
import com.gonzalodlopez.agendify.errors.UnauthorizedException
import com.gonzalodlopez.agendify.repository.PerfilClienteRepository
import com.gonzalodlopez.agendify.repository.PerfilProfesionalRepository
import com.gonzalodlopez.agendify.repository.RolRepository
import com.gonzalodlopez.agendify.repository.UsuarioRepository

@Service
class AuthService(
    private val usuarioRepository: UsuarioRepository,
    private val rolRepository: RolRepository,
    private val perfilProfesionalRepository: PerfilProfesionalRepository,
    private val perfilClienteRepository: PerfilClienteRepository,
    private val mapper: Mapper,
    private val authTokenService: AuthTokenService,
    private val googleTokenVerifier: GoogleTokenVerifier,
    private val passwordService: PasswordService
) {

    @Transactional
    fun login(req: LoginRequest): AuthResponse {
        val usuario = usuarioRepository.findByEmail(req.email.trim().lowercase())
            ?: throw UnauthorizedException("Credenciales invalidas")
        if (!passwordService.matches(req.password, usuario.contrasenaHash)) {
            throw UnauthorizedException("Credenciales invalidas")
        }
        if (!usuario.activo) throw UnauthorizedException("Usuario deshabilitado")
        if (passwordService.shouldUpgrade(usuario.contrasenaHash)) {
            usuario.contrasenaHash = passwordService.hash(req.password)
            usuarioRepository.save(usuario)
        }
        return buildAuthResponse(usuario)
    }

    @Transactional
    fun registrar(req: RegistroRequest): AuthResponse {
        val email = req.email.trim().lowercase()
        if (usuarioRepository.existsByEmail(email)) {
            throw ConflictException("Ya existe un usuario con ese email")
        }

        val usuario = usuarioRepository.save(
            Usuario(
                email = email,
                contrasenaHash = passwordService.hash(req.password),
                nombreCompleto = req.nombreCompleto.trim(),
                telefono = req.telefono.trim(),
                roles = mutableSetOf(resolveAllowedRole(req.rol))
            )
        )

        ensureProfilesForRole(
            usuario = usuario,
            rolNombre = req.rol.uppercase(),
            especialidad = req.especialidad,
            biografia = req.biografia,
            localidad = req.localidad,
            direccion = req.direccion,
            precio = req.precio,
            servicios = req.servicios,
            serviciosConPrecio = req.serviciosConPrecio
        )
        return buildAuthResponse(usuario)
    }

    @Transactional
    fun loginConGoogle(req: GoogleLoginRequest): AuthResponse {
        if (req.credential.isBlank()) throw UnauthorizedException("Falta la credencial de Google")

        val identity = googleTokenVerifier.verify(req.credential)
        val usuario = usuarioRepository.findByGoogleSub(identity.sub)
            ?: usuarioRepository.findByEmail(identity.email)?.also { existente ->
                if (existente.googleSub != null && existente.googleSub != identity.sub) {
                    throw ConflictException("Ese email ya esta vinculado a otra cuenta de Google")
                }
                existente.googleSub = identity.sub
            }
            ?: createGoogleUser(identity.email, identity.nombreCompleto, identity.sub)

        if (!usuario.activo) throw UnauthorizedException("Usuario deshabilitado")
        if (usuario.googleSub == null) {
            usuario.googleSub = identity.sub
        }
        if (usuario.nombreCompleto.isBlank()) {
            usuario.nombreCompleto = identity.nombreCompleto
        }
        return buildAuthResponse(usuarioRepository.save(usuario))
    }

    @Transactional(readOnly = true)
    fun me(usuarioId: Long): AuthResponse {
        val usuario = usuarioRepository.findById(usuarioId)
            .orElseThrow { UnauthorizedException("La sesion ya no es valida") }
        if (!usuario.activo) throw UnauthorizedException("Usuario deshabilitado")
        return buildAuthResponse(usuario)
    }

    @Transactional
    fun seleccionarRol(usuarioId: Long, req: SeleccionRolRequest): AuthResponse {
        val usuario = usuarioRepository.findById(usuarioId)
            .orElseThrow { UnauthorizedException("La sesion ya no es valida") }

        val rolNombre = req.rol.uppercase()
        val rol = resolveAllowedRole(rolNombre)
        val yaDefinido = usuario.roles.map { it.nombre }.firstOrNull { it != "SIN_DEFINIR" }
        if (yaDefinido != null && yaDefinido != rolNombre) {
            throw ConflictException("El usuario ya tiene un rol definido")
        }

        usuario.roles.removeIf { it.nombre == "SIN_DEFINIR" }
        usuario.roles.removeIf { it.nombre in setOf("CLIENTE", "PROFESIONAL", "ASISTENTE") && it.nombre != rolNombre }
        usuario.roles.add(rol)

        ensureProfilesForRole(
            usuario = usuario,
            rolNombre = rolNombre,
            especialidad = req.especialidad,
            biografia = req.biografia,
            localidad = req.localidad,
            direccion = req.direccion,
            precio = req.precio,
            servicios = req.servicios,
            serviciosConPrecio = req.serviciosConPrecio
        )
        return buildAuthResponse(usuarioRepository.save(usuario))
    }

    @Transactional
    fun activarRol(usuarioId: Long, req: ActivarRolRequest): AuthResponse {
        val usuario = usuarioRepository.findById(usuarioId)
            .orElseThrow { UnauthorizedException("La sesion ya no es valida") }
        if (!usuario.activo) throw UnauthorizedException("Usuario deshabilitado")

        val rolNombre = req.rol.uppercase()
        if (rolNombre !in setOf("CLIENTE", "ASISTENTE")) {
            throw BusinessException("Solo se puede activar perfil cliente o asistente")
        }

        val rol = resolveAllowedRole(rolNombre)
        usuario.roles.removeIf { it.nombre == "SIN_DEFINIR" }
        usuario.roles.add(rol)
        ensureProfilesForRole(usuario, rolNombre, especialidad = null)

        return buildAuthResponse(usuarioRepository.save(usuario))
    }

    private fun buildAuthResponse(usuario: Usuario): AuthResponse =
        AuthResponse(
            token = authTokenService.issueToken(usuario.id!!),
            usuario = mapper.toUsuarioDto(usuario)
        )

    private fun resolveAllowedRole(rolNombre: String) =
        if (rolNombre !in setOf("CLIENTE", "PROFESIONAL", "ASISTENTE")) {
            throw BusinessException("Rol invalido. Usar CLIENTE, PROFESIONAL o ASISTENTE")
        } else {
            rolRepository.findByNombre(rolNombre)
                ?: throw NotFoundException("Rol no encontrado: $rolNombre")
        }

    private fun createGoogleUser(email: String, nombreCompleto: String, googleSub: String): Usuario {
        val rolPendiente = rolRepository.findByNombre("SIN_DEFINIR")
            ?: throw NotFoundException("Rol no encontrado: SIN_DEFINIR")
        return usuarioRepository.save(
            Usuario(
                email = email,
                contrasenaHash = "",
                nombreCompleto = nombreCompleto.trim(),
                telefono = "",
                googleSub = googleSub,
                roles = mutableSetOf(rolPendiente)
            )
        )
    }

    private fun ensureProfilesForRole(
        usuario: Usuario,
        rolNombre: String,
        especialidad: String?,
        biografia: String? = null,
        localidad: String? = null,
        direccion: String? = null,
        precio: BigDecimal? = null,
        servicios: List<String>? = null,
        serviciosConPrecio: List<ServicioProfesionalDto>? = null
    ) {
        when (rolNombre) {
            "CLIENTE" -> if (usuario.perfilCliente == null) {
                val perfil = PerfilCliente(usuario = usuario)
                perfilClienteRepository.save(perfil)
                usuario.perfilCliente = perfil
            }

            "PROFESIONAL" -> {
                val especialidadNormalizada = especialidad?.trim().orEmpty()
                val serviciosNormalizados = servicios.orEmpty()
                    .map { it.trim() }
                    .filter { it.isNotBlank() }
                    .ifEmpty {
                        if (especialidadNormalizada.isNotBlank()) listOf(especialidadNormalizada) else emptyList()
                    }
                val serviciosConPrecioNormalizados = serviciosConPrecio.orEmpty()
                    .map { ServicioProfesional(it.nombre.trim(), it.precio) }
                    .filter { it.nombre.isNotBlank() && it.precio > BigDecimal.ZERO }
                    .ifEmpty {
                        serviciosNormalizados
                            .map { ServicioProfesional(it, precio ?: BigDecimal.ZERO) }
                            .filter { it.precio > BigDecimal.ZERO }
                    }
                val perfil = usuario.perfilProfesional
                if (perfil == null) {
                    val nuevoPerfil = PerfilProfesional(
                        usuario = usuario,
                        especialidad = especialidadNormalizada,
                        biografia = biografia?.trim().orEmpty(),
                        localidad = localidad?.trim().orEmpty(),
                        direccion = direccion?.trim().orEmpty(),
                        precio = precio ?: BigDecimal.ZERO,
                        servicios = serviciosNormalizados.toMutableList(),
                        serviciosConPrecio = serviciosConPrecioNormalizados.toMutableList()
                    )
                    perfilProfesionalRepository.save(nuevoPerfil)
                    usuario.perfilProfesional = nuevoPerfil
                } else {
                    if (perfil.especialidad.isBlank() && especialidadNormalizada.isNotBlank()) {
                        perfil.especialidad = especialidadNormalizada
                    }
                    if (perfil.biografia.isBlank() && !biografia.isNullOrBlank()) {
                        perfil.biografia = biografia.trim()
                    }
                    if (perfil.localidad.isBlank() && !localidad.isNullOrBlank()) {
                        perfil.localidad = localidad.trim()
                    }
                    if (perfil.direccion.isBlank() && !direccion.isNullOrBlank()) {
                        perfil.direccion = direccion.trim()
                    }
                    if (perfil.precio.compareTo(BigDecimal.ZERO) == 0 && precio != null) {
                        perfil.precio = precio
                    }
                    if (perfil.servicios.isEmpty() && serviciosNormalizados.isNotEmpty()) {
                        perfil.servicios.addAll(serviciosNormalizados)
                    }
                    if (perfil.serviciosConPrecio.isEmpty() && serviciosConPrecioNormalizados.isNotEmpty()) {
                        perfil.serviciosConPrecio.addAll(serviciosConPrecioNormalizados)
                    }
                }
            }
        }
    }
}
