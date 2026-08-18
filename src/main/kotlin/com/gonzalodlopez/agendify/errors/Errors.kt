package com.gonzalodlopez.agendify.errors

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ResponseStatus

@ResponseStatus(HttpStatus.BAD_REQUEST)
class BusinessException(msg: String) : RuntimeException(msg)

@ResponseStatus(HttpStatus.NOT_FOUND)
class NotFoundException(msg: String) : RuntimeException(msg)

@ResponseStatus(HttpStatus.UNAUTHORIZED)
class UnauthorizedException(msg: String = "No autorizado") : RuntimeException(msg)

@ResponseStatus(HttpStatus.FORBIDDEN)
class ForbiddenException(msg: String = "No permitido") : RuntimeException(msg)

@ResponseStatus(HttpStatus.CONFLICT)
class ConflictException(msg: String) : RuntimeException(msg)
