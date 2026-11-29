package com.standuptrack.app.analytics.dto

data class DashboardOverview(
    val totalUsers: Int,
    val usersAddedThisWeek: Int,
    val teamLeads: Int,
    val teamLeadsAddedThisMonth: Int,
    val trainees: Int,
    val traineesAddedThisWeek: Int,
    val reportsToday: Int,
    val reportCompletionRate: Double
)