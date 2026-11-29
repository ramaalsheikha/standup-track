package com.example.ap

import org.slf4j.LoggerFactory
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class EmailService : AutoCloseable {
    private val logger = LoggerFactory.getLogger(EmailService::class.java)

    // If you add background email sending threads in the future
    private var emailExecutor: ExecutorService? = null

    init {
        // If you implement async email sending, initialize thread pool here
        // emailExecutor = Executors.newFixedThreadPool(3)
        // logger.info("EmailService initialized with thread pool")
    }

    /**
     * Send a verification email to the user
     */
    fun sendVerificationEmail(email: String, verificationToken: String): Result<Unit> {
        return try {
            // TODO: Implement actual email sending
            logger.info("Sending verification email to: $email")
            logger.info("Verification token: $verificationToken")
            logger.info("Verification link: http://localhost:8080/api/auth/verify?token=$verificationToken")

            Result.success(Unit)
        } catch (e: Exception) {
            logger.error("Failed to send verification email to $email", e)
            Result.failure(e)
        }
    }

    /**
     * Send a password reset email to the user
     */
    fun sendPasswordResetEmail(email: String, resetToken: String): Result<Unit> {
        return try {
            logger.info("Sending password reset email to: $email")
            logger.info("Reset token: $resetToken")
            logger.info("Reset link: http://localhost:8080/api/auth/reset-password?token=$resetToken")

            Result.success(Unit)
        } catch (e: Exception) {
            logger.error("Failed to send password reset email to $email", e)
            Result.failure(e)
        }
    }

    /**
     * Send a welcome email to new users
     */
    fun sendWelcomeEmail(email: String, name: String): Result<Unit> {
        return try {
            logger.info("Sending welcome email to: $email (Name: $name)")
            Result.success(Unit)
        } catch (e: Exception) {
            logger.error("Failed to send welcome email to $email", e)
            Result.failure(e)
        }
    }

    fun sendGenericEmail(email: String, subject: String, body: String): Result<Unit> {
        return try {
            logger.info("Sending email to: $email")
            logger.info("Subject: $subject")
            logger.info("Body:\n$body")
            Result.success(Unit)
        } catch (e: Exception) {
            logger.error("Failed to send email to $email", e)
            Result.failure(e)
        }
    }

    /**
     * Clean up resources
     * Call this during application shutdown
     */
    override fun close() {
        logger.info("Shutting down EmailService...")

        emailExecutor?.let { executor ->
            try {
                executor.shutdown()
                if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                    executor.shutdownNow()
                }
                logger.info("EmailService thread pool closed")
            } catch (e: InterruptedException) {
                executor.shutdownNow()
                Thread.currentThread().interrupt()
                logger.error("Error shutting down EmailService thread pool", e)
            }
        } ?: run {
            logger.info("EmailService shutdown complete (no resources to clean)")
        }
    }
}