package com.standuptrack.app.support.service

import com.example.ap.EmailService
import com.standuptrack.app.organization.repository.OrganizationRepository
import com.standuptrack.app.security.model.AuthUserPrincipal
import com.standuptrack.app.user.domain.Role
import com.standuptrack.app.user.repository.UserRepository

class SupportService(
    private val userRepository: UserRepository,
    private val organizationRepository: OrganizationRepository,
    private val emailService: EmailService
) {
    fun sendSupportMessage(principal: AuthUserPrincipal, title: String, message: String): Result<String> {
        val sender = userRepository.findById(principal.userId)
            ?: return Result.failure(Exception("Sender not found"))
        val org = organizationRepository.findById(principal.organizationId)
            ?: return Result.failure(Exception("Organisation not found"))
        val owner = userRepository.findByOrganization(principal.organizationId)
            .firstOrNull { it.role == Role.OWNER }
            ?: return Result.failure(Exception("Owner not found"))

        val subject = "[StandupTrack Support] $title"
        val body = """
            From: ${sender.name} (${sender.email})
            Organisation: ${org.name}
            
            Message:
            $message
        """.trimIndent()

        return emailService.sendGenericEmail(owner.email, subject, body)
            .map { "Your message has been sent successfully" }
    }
}
