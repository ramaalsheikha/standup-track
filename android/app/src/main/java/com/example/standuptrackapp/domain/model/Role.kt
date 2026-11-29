package com.example.standuptrackapp.domain.model

import android.content.Context
import com.example.standuptrackapp.R

enum class Role {
    OWNER,
    TEAM_LEAD,
    TEAM_MEMBER;

    companion object {
        fun fromString(value: String?): Role = when (value?.uppercase()?.trim()) {
            "OWNER"       -> OWNER
            "TEAM_LEAD"   -> TEAM_LEAD
            "TEAM_MEMBER" -> TEAM_MEMBER
            "TRAINEE"     -> TEAM_MEMBER
            else          -> TEAM_MEMBER
        }
    }

    /** Localized label — use this in all UI display. */
    fun displayName(context: Context): String = when (this) {
        OWNER       -> context.getString(R.string.role_owner)
        TEAM_LEAD   -> context.getString(R.string.role_team_lead)
        TEAM_MEMBER -> context.getString(R.string.role_team_member)
    }

    /** Non-localized fallback — only for API values or logging. */
    fun displayName(): String = when (this) {
        OWNER       -> "Owner"
        TEAM_LEAD   -> "Team Lead"
        TEAM_MEMBER -> "Team Member"
    }
}