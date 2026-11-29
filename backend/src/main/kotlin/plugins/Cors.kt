package com.standuptrack.app.plugins

import io.ktor.server.application.*
import io.ktor.server.plugins.cors.routing.*

fun Application.configureCors() {
    install(CORS) {
        // Allow any origin so the web app works whether served from localhost,
        // a live-server port, or opened directly from the filesystem (file://).
        anyHost()
        allowHeader("Authorization")
        allowHeader("Content-Type")
        allowMethod(io.ktor.http.HttpMethod.Get)
        allowMethod(io.ktor.http.HttpMethod.Post)
        allowMethod(io.ktor.http.HttpMethod.Put)
        allowMethod(io.ktor.http.HttpMethod.Delete)
        allowMethod(io.ktor.http.HttpMethod.Options)
        allowNonSimpleContentTypes = true
        // Note: allowCredentials must NOT be set when using anyHost()
        // The app uses Bearer tokens (not cookies) so credentials flag is not needed
    }
}
