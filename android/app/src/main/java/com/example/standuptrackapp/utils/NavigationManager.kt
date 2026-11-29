package com.example.standuptrackapp.utils

import com.example.standuptrackapp.R
import com.google.android.material.bottomnavigation.BottomNavigationView

/**
 * Manager for handling dynamic bottom navigation based on user role
 *
 * Usage:
 * val userRole = NavigationManager.roleFromString("OWNER")
 * NavigationManager.setupBottomNavigation(bottomNavView, userRole)
 */
object NavigationManager {

    /**
     * User roles that determine navigation structure
     */
    enum class UserRole {
        OWNER,
        TEAM_LEAD,
        TEAM_MEMBER // Trainee
    }

    /**
     * Configure bottom navigation based on user role
     *
     * @param bottomNav The BottomNavigationView to configure
     * @param userRole The current user's role
     */
    fun setupBottomNavigation(bottomNav: BottomNavigationView, userRole: UserRole) {
        // Clear existing menu
        bottomNav.menu.clear()

        when (userRole) {
            UserRole.OWNER, UserRole.TEAM_LEAD -> {
                // Show all 4 tabs for Owner and Team Lead
                bottomNav.inflateMenu(R.menu.bottom_nav_admin)
            }
            UserRole.TEAM_MEMBER -> {
                // Show only 3 tabs for Team Members (no Users tab)
                bottomNav.inflateMenu(R.menu.bottom_nav_member)
            }
        }
    }

    /**
     * Convert role string from API to UserRole enum
     *
     * @param role Role string from API (e.g., "OWNER", "TEAM_LEAD", "TEAM_MEMBER")
     * @return UserRole enum value
     */
    fun roleFromString(role: String): UserRole {
        return when (role.uppercase()) {
            "OWNER" -> UserRole.OWNER
            "TEAM_LEAD" -> UserRole.TEAM_LEAD
            "TEAM_MEMBER" -> UserRole.TEAM_MEMBER
            "TRAINEE" -> UserRole.TEAM_MEMBER // Alias for TEAM_MEMBER
            else -> UserRole.TEAM_MEMBER // Default to most restricted role
        }
    }

    /**
     * Convert UserRole enum to string
     *
     * @param userRole UserRole enum value
     * @return Role string
     */
    fun roleToString(userRole: UserRole): String {
        return when (userRole) {
            UserRole.OWNER -> "OWNER"
            UserRole.TEAM_LEAD -> "TEAM_LEAD"
            UserRole.TEAM_MEMBER -> "TEAM_MEMBER"
        }
    }
}