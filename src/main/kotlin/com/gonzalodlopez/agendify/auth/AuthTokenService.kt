package com.gonzalodlopez.agendify.auth

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.core.env.Environment
import jakarta.annotation.PostConstruct
import java.nio.charset.StandardCharsets
import java.time.Instant
import java.security.MessageDigest
import java.util.Base64
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

@Service
class AuthTokenService(
    private val objectMapper: ObjectMapper,
    private val environment: Environment,
    @Value("\${agendify.auth.token-secret:agendify-dev-secret}") private val secret: String,
    @Value("\${agendify.auth.token-days:30}") private val tokenDays: Long
) {

    @PostConstruct
    fun validateProductionSecret() {
        if (environment.activeProfiles.contains("prod") &&
            (secret == "agendify-dev-secret" || secret.length < 32)
        ) {
            throw IllegalStateException("AGENDIFY_AUTH_SECRET debe tener al menos 32 caracteres en produccion")
        }
    }

    fun issueToken(userId: Long): String {
        val now = Instant.now()
        val payload = TokenPayload(
            uid = userId,
            iat = now.epochSecond,
            exp = now.plusSeconds(tokenDays * 24 * 60 * 60).epochSecond
        )
        val encodedPayload = encode(objectMapper.writeValueAsBytes(payload))
        val signature = sign(encodedPayload)
        return "$encodedPayload.$signature"
    }

    fun parseUserId(token: String): Long? {
        val parts = token.split('.')
        if (parts.size != 2) return null
        val payload = parts[0]
        val signature = parts[1]
        if (!MessageDigest.isEqual(sign(payload).toByteArray(), signature.toByteArray())) return null
        return runCatching {
            val decoded = Base64.getUrlDecoder().decode(payload)
            val tokenPayload = objectMapper.readValue(decoded, TokenPayload::class.java)
            val now = Instant.now().epochSecond
            if (tokenPayload.uid <= 0 || tokenPayload.iat > now + 60 || tokenPayload.exp <= now) null else tokenPayload.uid
        }.getOrNull()
    }

    private fun sign(payload: String): String {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(secret.toByteArray(StandardCharsets.UTF_8), "HmacSHA256"))
        return encode(mac.doFinal(payload.toByteArray(StandardCharsets.UTF_8)))
    }

    private fun encode(bytes: ByteArray): String =
        Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)

    private data class TokenPayload(
        val uid: Long = 0,
        val iat: Long = 0,
        val exp: Long = 0
    )
}
