package com.standuptrack.app.auth.dto.request

data class RegisterRequest(
    val email: String,
    val password: String,
    val name: String,
    val organizationName: String
)