package com.standuptrack.app.profile.dto

data class UpdateProfileRequest(
    val name: String?,
    val avatarUrl: String?,
    val organizationName: String? = null
)