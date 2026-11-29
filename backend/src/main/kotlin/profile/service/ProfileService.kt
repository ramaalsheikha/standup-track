package com.standuptrack.app.profile.service

import com.standuptrack.app.organization.repository.OrganizationRepository
import com.standuptrack.app.profile.dto.ProfileResponse
import com.standuptrack.app.profile.dto.UpdateProfileRequest
import com.standuptrack.app.user.domain.Role
import com.standuptrack.app.user.repository.UserRepository
import java.util.UUID

class ProfileService(
    private val userRepository: UserRepository,
    private val organizationRepository: OrganizationRepository
) {

    fun getProfile(userId: UUID): Result<ProfileResponse> {
        val user = userRepository.findById(userId)
            ?: return Result.failure(Exception("User not found"))

        return Result.success(
            ProfileResponse(
                id = user.id,
                email = user.email,
                name = user.name,
                role = user.role,
                organizationId = user.organizationId,
                avatarUrl = user.avatarUrl
            )
        )
    }

    // Helper method for URL validation (add this)
    private fun isValidUrl(url: String): Boolean {
        return url.startsWith("http://") || url.startsWith("https://") ||
                url.startsWith("/") || // relative URL
                url.startsWith("data:image") // base64 image
    }

    fun updateProfile(userId: UUID, request: UpdateProfileRequest): Result<ProfileResponse> {
        return try {
            if (request.name.isNullOrBlank() && request.avatarUrl.isNullOrBlank() && request.organizationName.isNullOrBlank()) {
                return Result.failure(Exception("No fields to update"))
            }

            // Validate name length
            request.name?.let { name ->
                if (name.trim().length < 2) {
                    return Result.failure(Exception("Name must be at least 2 characters"))
                }
                if (name.trim().length > 100) {
                    return Result.failure(Exception("Name cannot exceed 100 characters"))
                }
            }

            // Validate avatar URL format
            request.avatarUrl?.let { url ->
                if (!isValidUrl(url)) {
                    return Result.failure(Exception("Invalid avatar URL format"))
                }
            }
            // ✅ VALIDATION ENDS HERE

            val user = userRepository.findById(userId)
                ?: return Result.failure(Exception("User not found"))

            if (!request.organizationName.isNullOrBlank() && user.role == Role.OWNER) {
                val trimmedOrgName = request.organizationName.trim()
                if (trimmedOrgName.length < 2) return Result.failure(Exception("Company name must be at least 2 characters"))
                if (trimmedOrgName.length > 100) return Result.failure(Exception("Company name is too long"))
                organizationRepository.update(user.organizationId, trimmedOrgName)
            }

            if (!request.name.isNullOrBlank() || !request.avatarUrl.isNullOrBlank()) {
                if (!userRepository.updateProfile(userId, request.name, request.avatarUrl)) {
                    return Result.failure(Exception("Failed to update profile"))
                }
            }

            getProfile(userId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}