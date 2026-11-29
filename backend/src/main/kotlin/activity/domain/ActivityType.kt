package com.standuptrack.app.activity.domain

/**
 * Types of activities that can be logged in the system
 */
enum class ActivityType {
    // User-related activities
    USER_ADDED,           // Generic user added
    TEAM_LEAD_ADDED,      // Specific: Team Lead added
    TRAINEE_ADDED,        // Specific: Trainee/Team Member added
    USER_DELETED,         // User removed from organization
    USER_ROLE_CHANGED,    // User's role was updated

    // Report-related activities
    REPORT_SUBMITTED,     // Daily report submitted
    REPORT_UPDATED,       // Daily report updated

    // Organization-related activities
    ORGANIZATION_JOINED,  // User joined organization
    ORGANIZATION_CREATED, // Organization was created

    // Profile-related activities
    PROFILE_UPDATED
}