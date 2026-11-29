package com.standuptrack.app.analytics.dto

data class UserStreakResponse(
    val currentStreak: Int,
    val longestStreak: Int,
    val thisWeekCount: Int,
    val totalReports: Int
)
