package com.standuptrack.app.auth.route

import com.standuptrack.app.auth.dto.*
import com.standuptrack.app.auth.dto.request.ForgotPasswordRequest
import com.standuptrack.app.auth.dto.request.LoginRequest
import com.standuptrack.app.auth.dto.request.RegisterRequest
import com.standuptrack.app.auth.dto.request.ResetPasswordRequest
import com.standuptrack.app.auth.dto.otp.VerifyOtpRequest
import com.standuptrack.app.auth.service.AuthService
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import java.util.UUID

fun Route.authRoutes(authService: AuthService) {

    route("/auth") {
        post("/register") {
            try {
                val request = call.receive<RegisterRequest>()

                authService.register(request)
                    .onSuccess { response ->
                        call.respond(HttpStatusCode.Created, response)
                    }
                    .onFailure { error ->
                        call.respond(
                            HttpStatusCode.BadRequest,
                            mapOf("error" to (error.message ?: "Registration failed"))
                        )
                    }
            } catch (e: Exception) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "Invalid request body")
                )
            }
        }

        post("/login") {
            try {
                val request = call.receive<LoginRequest>()

                authService.login(request)
                    .onSuccess { response ->
                        call.respond(HttpStatusCode.OK, response)
                    }
                    .onFailure { error ->
                        call.respond(
                            HttpStatusCode.Unauthorized,
                            mapOf("error" to (error.message ?: "Invalid credentials"))
                        )
                    }
            } catch (e: Exception) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "Invalid request body")
                )
            }
        }

        authenticate("auth-jwt") {  // ✅ Add authentication for logout
            post("/logout") {
                try {
                    // Get user ID from JWT claims (NOT UserIdPrincipal)
                    val principal = call.principal<JWTPrincipal>()

                    if (principal == null) {
                        call.respond(
                            HttpStatusCode.Unauthorized,
                            mapOf("error" to "Not authenticated")
                        )
                        return@post
                    }

                    // Extract user ID from JWT subject claim
                    val userIdString = principal.subject

                    if (userIdString == null) {
                        call.respond(
                            HttpStatusCode.Unauthorized,
                            mapOf("error" to "Invalid token - no user ID")
                        )
                        return@post
                    }

                    // Convert to UUID
                    val userId = try {
                        UUID.fromString(userIdString)
                    } catch (e: IllegalArgumentException) {
                        call.respond(
                            HttpStatusCode.BadRequest,
                            mapOf("error" to "Invalid user ID format")
                        )
                        return@post
                    }

                    authService.logout(userId)
                        .onSuccess { message ->
                            call.respond(HttpStatusCode.OK, mapOf("message" to message))
                        }
                        .onFailure { error ->
                            call.respond(
                                HttpStatusCode.InternalServerError,
                                mapOf("error" to (error.message ?: "Logout failed"))
                            )
                        }
                } catch (e: Exception) {
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to "Logout failed")
                    )
                }
            }
        }

        post("/forgot-password") {
            try {
                val request = call.receive<ForgotPasswordRequest>()

                authService.forgotPassword(request.email)
                    .onSuccess { message ->
                        val otpData = authService.getLastGeneratedOtpForEmail(request.email)

                        if (otpData != null) {
                            println("=================================")
                            println("OTP for ${request.email}: ${otpData.otp}")
                            println("OTP Key: ${otpData.otpKey}")
                            println("=================================")

                            call.respond(HttpStatusCode.OK, mapOf(
                                "message" to message,
                                "otpKey" to otpData.otpKey,
                                "otp" to otpData.otp
                            ))
                        } else {
                            call.respond(HttpStatusCode.OK, mapOf("message" to message))
                        }
                    }
                    .onFailure { error ->
                        call.respond(
                            HttpStatusCode.NotFound,
                            mapOf("error" to (error.message ?: "User not found"))
                        )
                    }
            } catch (e: Exception) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "Invalid request body")
                )
            }
        }

        post("/verify-otp") {
            try {
                val request = call.receive<VerifyOtpRequest>()

                authService.verifyOtp(request.otpKey, request.otp)
                    .onSuccess { message ->
                        call.respond(HttpStatusCode.OK, mapOf("message" to message))
                    }
                    .onFailure { error ->
                        call.respond(
                            HttpStatusCode.BadRequest,
                            mapOf("error" to (error.message ?: "Invalid OTP"))
                        )
                    }
            } catch (e: Exception) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "Invalid request body")
                )
            }
        }

        post("/reset-password") {
            try {
                val request = call.receive<ResetPasswordRequest>()

                authService.resetPassword(request.otpKey, request.otp, request.newPassword)
                    .onSuccess { message ->
                        call.respond(HttpStatusCode.OK, mapOf("message" to message))
                    }
                    .onFailure { error ->
                        call.respond(
                            HttpStatusCode.BadRequest,
                            mapOf("error" to (error.message ?: "Failed to reset password"))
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