package com.standuptrack.app.user.domain

import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonValue

enum class Role {
    OWNER,
    TEAM_LEAD,
    TEAM_MEMBER;  // This is the canonical name

    companion object {
        @JvmStatic
        @JsonCreator
        fun fromString(value: String): Role {
            return try {
                // ✅ Handle both TRAINEE (from old mobile app) and TEAM_MEMBER
                when (value.uppercase()) {
                    "TRAINEE" -> TEAM_MEMBER  // ✅ Map TRAINEE to TEAM_MEMBER
                    "TEAM_MEMBER" -> TEAM_MEMBER
                    "TEAM_LEAD" -> TEAM_LEAD
                    "OWNER" -> OWNER
                    else -> throw IllegalArgumentException("Invalid role: $value")
                }
            } catch (e: IllegalArgumentException) {
                throw IllegalArgumentException(
                    "Invalid role: $value. Must be one of: OWNER, TEAM_LEAD, TEAM_MEMBER (or TRAINEE)"
                )
            }
        }
    }

    @JsonValue
    fun toJson(): String {
        return this.name
    }
}