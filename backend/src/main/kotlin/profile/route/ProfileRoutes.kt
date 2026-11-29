package com.standuptrack.app.profile.route

import com.standuptrack.app.profile.dto.UpdateProfileRequest
import com.standuptrack.app.profile.service.ProfileService
import com.standuptrack.app.security.model.AuthUserPrincipal
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.profileRoutes(profileService: ProfileService) {  // Inject service
    authenticate("auth-jwt") {
        route("/profile") {
            get {
                val principal = call.principal<AuthUserPrincipal>()!!

                profileService.getProfile(principal.userId)
                    .onSuccess { profile ->
                        call.respond(HttpStatusCode.OK, profile)
                    }
                    .onFailure { error ->
                        call.respond(
                            HttpStatusCode.NotFound,
                            mapOf("error" to (error.message ?: "Profile not found"))
                        )
                    }
            }

            put {
                try {
                    val principal = call.principal<AuthUserPrincipal>()!!
                    val request = call.receive<UpdateProfileRequest>()

                    profileService.updateProfile(principal.userId, request)
                        .onSuccess { profile ->
                            call.respond(HttpStatusCode.OK, profile)
                        }
                        .onFailure { error ->
                            call.respond(
                                HttpStatusCode.BadRequest,
                                mapOf("error" to (error.message ?: "Update failed"))
                            )
                        }
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "Invalid request body")
                    )
                }
            }

            // Optional: Add PATCH endpoint for semantic correctness
            patch {
                try {
                    val principal = call.principal<AuthUserPrincipal>()!!
                    val request = call.receive<UpdateProfileRequest>()

                    profileService.updateProfile(principal.userId, request)
                        .onSuccess { profile ->
                            call.respond(HttpStatusCode.OK, profile)
                        }
                        .onFailure { error ->
                            call.respond(
                                HttpStatusCode.BadRequest,
                                mapOf("error" to (error.message ?: "Update failed"))
                            )
                        }
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "Invalid request body")
                    )
                }
            }
        }
    }
}