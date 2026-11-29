package com.example.standuptrackapp.domain.model

data class User(
    val id: String,
    val email: String,
    val name: String,
    val role: Role,
    val organizationId: String,
    val avatarUrl: String?
)