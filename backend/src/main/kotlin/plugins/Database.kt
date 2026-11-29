package com.standuptrack.app.plugins

import com.standuptrack.app.config.DatabaseFactory
import io.ktor.server.application.*

fun Application.configureDatabase() {
    // Initialize database connection and create schema
    DatabaseFactory.init(environment.config)
}