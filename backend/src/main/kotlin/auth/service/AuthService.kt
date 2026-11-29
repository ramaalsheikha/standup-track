package com.standuptrack.app.auth.service

import com.standuptrack.app.auth.dto.otp.OtpData
import com.standuptrack.app.auth.dto.otp.OtpInfo
import com.standuptrack.app.auth.dto.response.AuthResponse
import com.standuptrack.app.auth.dto.request.LoginRequest
import com.standuptrack.app.auth.dto.request.RegisterRequest
import com.standuptrack.app.organization.repository.OrganizationRepository
import com.standuptrack.app.security.JwtConfig
import com.standuptrack.app.security.PasswordHasher
import com.standuptrack.app.user.domain.Role
import com.standuptrack.app.user.repository.UserRepository
import kotlin.random.Random
import java.time.LocalDateTime
import java.util.UUID
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class AuthService(
    private val userRepository: UserRepository,
    private val organizationRepository: OrganizationRepository
) : AutoCloseable {

    private val otpStorage = mutableMapOf<String, OtpData>()
    private val emailToOtpKey = mutableMapOf<String, String>()
    private val scheduler = Executors.newScheduledThreadPool(1)

    init {
        scheduler.scheduleAtFixedRate(
            { cleanupExpiredOtps() },
            5, 5, TimeUnit.MINUTES
        )
    }

    private fun cleanupExpiredOtps() {
        val now = LocalDateTime.now()
        val iterator = otpStorage.iterator()

        while (iterator.hasNext()) {
            val (key, otpData) = iterator.next()
            if (now.isAfter(otpData.expiresAt)) {
                iterator.remove()
                emailToOtpKey.remove(otpData.email)
            }
        }
    }

    fun register(request: RegisterRequest): Result<AuthResponse> {
        return try {
            if (userRepository.findByEmail(request.email) != null) {
                return Result.failure(Exception("Email already registered"))
            }

            val organization = organizationRepository.create(request.organizationName)
            val passwordHash = PasswordHasher.hash(request.password)

            val user = userRepository.create(
                email = request.email,
                passwordHash = passwordHash,
                name = request.name,
                role = Role.OWNER,
                organizationId = organization.id
            )

            val token = JwtConfig.generateToken(user.id, organization.id, Role.OWNER)

            Result.success(
                AuthResponse(
                    token = token,
                    userId = user.id,
                    email = user.email,
                    name = user.name,
                    role = user.role,
                    organizationId = organization.id,
                    organizationName = organization.name  // ✅ Added
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun login(request: LoginRequest): Result<AuthResponse> {
        return try {
            val user = userRepository.findByEmail(request.email)
                ?: return Result.failure(Exception("Invalid email or password"))

            if (!PasswordHasher.verify(request.password, user.passwordHash)) {
                return Result.failure(Exception("Invalid email or password"))
            }

            // ✅ Fetch organization name
            val organization = organizationRepository.findById(user.organizationId)
                ?: return Result.failure(Exception("Organization not found"))

            val token = JwtConfig.generateToken(user.id, user.organizationId, user.role)

            Result.success(
                AuthResponse(
                    token = token,
                    userId = user.id,
                    email = user.email,
                    name = user.name,
                    role = user.role,
                    organizationId = user.organizationId,
                    organizationName = organization.name  // ✅ Added
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun forgotPassword(email: String): Result<String> {
        return try {
            cleanupExpiredOtps()

            val user = userRepository.findByEmail(email)
                ?: return Result.failure(Exception("User not found"))

            val otp = Random.nextInt(10000, 99999).toString()
            val otpKey = UUID.randomUUID().toString()

            otpStorage[otpKey] = OtpData(
                otp = otp,
                email = email,
                expiresAt = LocalDateTime.now().plusMinutes(10)
            )

            emailToOtpKey[email] = otpKey

            println("DEBUG - OTP for $email: $otp (Key: $otpKey)")

            Result.success("Password reset email sent")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getLastGeneratedOtpForEmail(email: String): OtpInfo? {
        val otpKey = emailToOtpKey[email] ?: return null
        val otpData = otpStorage[otpKey] ?: return null
        return OtpInfo(otp = otpData.otp, otpKey = otpKey)
    }

    fun verifyOtp(otpKey: String, otp: String): Result<String> {
        return try {
            cleanupExpiredOtps()

            val otpData = otpStorage[otpKey]
                ?: return Result.failure(Exception("Invalid or expired OTP"))

            if (LocalDateTime.now().isAfter(otpData.expiresAt)) {
                otpStorage.remove(otpKey)
                emailToOtpKey.remove(otpData.email)
                return Result.failure(Exception("OTP has expired"))
            }

            if (otpData.otp != otp) {
                return Result.failure(Exception("Invalid OTP"))
            }

            Result.success("OTP verified successfully")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun resetPassword(otpKey: String, otp: String, newPassword: String): Result<String> {
        return try {
            cleanupExpiredOtps()

            val otpData = otpStorage[otpKey]
                ?: return Result.failure(Exception("Invalid or expired OTP"))

            if (LocalDateTime.now().isAfter(otpData.expiresAt)) {
                otpStorage.remove(otpKey)
                emailToOtpKey.remove(otpData.email)
                return Result.failure(Exception("OTP has expired"))
            }

            if (otpData.otp != otp) {
                return Result.failure(Exception("Invalid OTP"))
            }

            val user = userRepository.findByEmail(otpData.email)
                ?: return Result.failure(Exception("User not found"))

            val newPasswordHash = PasswordHasher.hash(newPassword)
            val updated = userRepository.updatePassword(user.id, newPasswordHash)

            if (!updated) {
                return Result.failure(Exception("Failed to update password"))
            }

            otpStorage.remove(otpKey)
            emailToOtpKey.remove(otpData.email)

            Result.success("Password reset successfully")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun logout(userId: UUID): Result<String> {
        return try {
            println("User $userId logged out successfully")
            Result.success("Logged out successfully")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun close() {
        println("Shutting down AuthService...")

        scheduler.shutdown()
        try {
            if (!scheduler.awaitTermination(10, TimeUnit.SECONDS)) {
                scheduler.shutdownNow()
            }
        } catch (e: InterruptedException) {
            scheduler.shutdownNow()
            Thread.currentThread().interrupt()
        }

        otpStorage.clear()
        emailToOtpKey.clear()
        println("AuthService shutdown complete")
    }
}