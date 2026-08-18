package com.gonzalodlopez.agendify.auth

import org.springframework.context.annotation.Configuration
import org.springframework.beans.factory.annotation.Value
import org.springframework.web.servlet.config.annotation.InterceptorRegistry
import org.springframework.web.servlet.config.annotation.CorsRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

@Configuration
class WebConfig(
    private val authInterceptor: AuthInterceptor,
    private val rateLimitInterceptor: RateLimitInterceptor,
    @Value("\${agendify.cors.allowed-origins:http://localhost:5173}") allowedOrigins: String
) : WebMvcConfigurer {
    private val corsAllowedOrigins = allowedOrigins.split(',').map(String::trim).filter(String::isNotBlank).toTypedArray()

    override fun addInterceptors(registry: InterceptorRegistry) {
        registry.addInterceptor(rateLimitInterceptor)
            .addPathPatterns("/auth/login", "/auth/registro", "/auth/google", "/chatbot/messages")
        registry.addInterceptor(authInterceptor)
    }

    override fun addCorsMappings(registry: CorsRegistry) {
        registry.addMapping("/**")
            .allowedOrigins(*corsAllowedOrigins)
            .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
            .allowedHeaders("Authorization", "Content-Type")
            .maxAge(3600)
    }
}
