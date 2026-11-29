package com.standuptrack.app.security.model

import com.standuptrack.app.user.domain.Role
import io.ktor.server.auth.Principal
import java.util.*

data class AuthUserPrincipal(
    val userId: UUID,
    val organizationId: UUID,
    val role: Role,
    val email: String? = null
) : Principal
