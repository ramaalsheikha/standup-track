package com.standuptrack.app.plugins

import com.standuptrack.app.security.JwtConfig
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.plugins.cors.routing.*
import io.ktor.server.response.*

fun Application.configureSecurity() {
    // Initialize JWT configuration
    JwtConfig.init(environment.config)

    // Install JWT Authentication
    install(Authentication) {
        jwt("auth-jwt") {
            realm = JwtConfig.realm
            verifier(JwtConfig.verifier)
            validate { credential ->
                JwtConfig.validate(credential)
            }
            challenge { _, _ ->
                call.respondText(
                    """{"error":"Token is invalid or expired"}""",
                    ContentType.Application.Json,
                    HttpStatusCode.Unauthorized
                )
            }
        }
    }
}