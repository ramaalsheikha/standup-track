package com.standuptrack.app.plugins

import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import io.ktor.serialization.jackson.*
import io.ktor.server.application.*
import io.ktor.server.plugins.contentnegotiation.*

fun Application.configureSerialization() {
    install(ContentNegotiation) {
        jackson {
            // ✅ CRITICAL: Serialize dates as ISO-8601 strings, NOT arrays
            disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            disable(SerializationFeature.WRITE_DATE_TIMESTAMPS_AS_NANOSECONDS)

            // Enable enum conversion from strings (case-insensitive)
            enable(DeserializationFeature.READ_ENUMS_USING_TO_STRING)
            enable(SerializationFeature.WRITE_ENUMS_USING_TO_STRING)

            // Don't fail on unknown properties
            disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)

            // ✅ Register Java Time module for LocalDateTime, LocalDate etc.
            registerModule(JavaTimeModule())

            // Pretty print for debugging (can disable in production)
            enable(SerializationFeature.INDENT_OUTPUT)
        }
    }
}