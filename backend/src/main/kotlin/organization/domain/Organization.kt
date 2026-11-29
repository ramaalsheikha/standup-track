package com.standuptrack.app.organization.domain

import java.time.LocalDateTime
import java.util.UUID

data class Organization(
    val id: UUID,
    val name: String,
    val createdAt: LocalDateTime
)