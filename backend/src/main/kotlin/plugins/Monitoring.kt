package com.standuptrack.app.plugins

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.plugins.calllogging.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*
import org.slf4j.event.Level

fun Application.configureMonitoring() {
    // Install Call Logging
    install(CallLogging) {
        level = Level.INFO
    }

    // Install Status Pages for error handling
    install(StatusPages) {
        exception<Throwable> { call, cause ->
            call.respondText(
                text = """{"error":"Internal server error","message":"${cause.message ?: "unknown"}"}""",
                contentType = ContentType.Application.Json,
                status = HttpStatusCode.InternalServerError
            )
            this@configureMonitoring.environment.log.error("Unhandled exception", cause)
        }
    }
}