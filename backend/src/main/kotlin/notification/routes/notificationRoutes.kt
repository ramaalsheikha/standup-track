package com.standuptrack.app.notification.routes

import com.standuptrack.app.notification.dto.SendCredentialsRequest
import com.standuptrack.app.notification.service.NotificationService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

/**
 * Notification routes - should be called INSIDE authenticate { } block
 */
fun Route.notificationRoutes(notificationService: NotificationService) {

    route("/notifications") {

        /**
         * POST /api/notifications/send-credentials
         * Send credentials email to newly created user
         */
        post("/send-credentials") {
            try {
                val request = call.receive<SendCredentialsRequest>()

                // Validate request
                if (request.recipientEmail.isBlank()) {
                    return@post call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "Recipient email is required")
                    )
                }

                if (request.recipientName.isBlank()) {
                    return@post call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "Recipient name is required")
                    )
                }

                if (request.temporaryPassword.isBlank()) {
                    return@post call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "Temporary password is required")
                    )
                }

                // Send credentials email
                notificationService.sendCredentialsEmail(request).fold(
                    onSuccess = { response ->
                        call.respond(HttpStatusCode.OK, response)
                    },
                    onFailure = { error ->
                        call.respond(
                            HttpStatusCode.InternalServerError,
                            mapOf("error" to (error.message ?: "Failed to send email"))
                        )
                    }
                )

            } catch (e: Exception) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "Invalid request body")
                )
            }
        }
    }
}