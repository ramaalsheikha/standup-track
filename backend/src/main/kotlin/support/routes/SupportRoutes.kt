package com.standuptrack.app.support.routes

import com.standuptrack.app.security.model.AuthUserPrincipal
import com.standuptrack.app.support.dto.SupportMessageRequest
import com.standuptrack.app.support.service.SupportService
import io.ktor.http.HttpStatusCode
import io.ktor.server.auth.principal
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import io.ktor.server.routing.route

fun Route.supportRoutes(supportService: SupportService) {
    route("/support") {
        post("/message") {
            val principal = call.principal<AuthUserPrincipal>()
                ?: return@post call.respond(HttpStatusCode.Unauthorized, mapOf("error" to "Unauthorized"))
            val request = try {
                call.receive<SupportMessageRequest>()
            } catch (_: Exception) {
                return@post call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid request body"))
            }

            supportService.sendSupportMessage(principal, request.title, request.message)
                .onSuccess {
                    call.respond(HttpStatusCode.OK, mapOf("message" to it))
                }
                .onFailure {
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to (it.message ?: "Failed to send support message"))
                    )
                }
        }
    }
}
