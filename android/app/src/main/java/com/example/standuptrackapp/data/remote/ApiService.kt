package com.example.standuptrackapp.data.remote

import com.example.standuptrackapp.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ==================== AUTH ====================

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("auth/forgot-password")
    suspend fun forgotPassword(@Body request: Map<String, String>): Response<Map<String, String>>

    @POST("auth/verify-otp")
    suspend fun verifyOtp(@Body request: VerifyOtpRequest): Response<Map<String, String>>

    @POST("auth/reset-password")
    suspend fun resetPassword(@Body request: ResetPasswordRequest): Response<Map<String, String>>

    @POST("auth/logout")
    suspend fun logout(): Response<Map<String, String>>

    // ==================== PROFILE ====================

    @GET("profile")
    suspend fun getProfile(): Response<ProfileResponse>

    @PUT("profile")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): Response<ProfileResponse>

    // ==================== USERS ====================

    @GET("users")
    suspend fun getUsers(): Response<List<UserResponse>>

    @GET("users/{id}")
    suspend fun getUserById(@Path("id") userId: String): Response<UserResponse>

    @POST("users")
    suspend fun createUser(@Body request: CreateUserRequest): Response<UserResponse>

    @PUT("users/{id}")
    suspend fun updateUserInfo(
        @Path("id") userId: String,
        @Body body: Map<String, String>
    ): Response<UserResponse>

    @PUT("users/{user_id}/role")
    suspend fun updateUserRole(
        @Path("user_id") userId: String,
        @Body role: Map<String, String>
    ): Response<Map<String, String>>

    @DELETE("users/{id}")
    suspend fun deleteAccount(@Path("id") id: String): Response<Map<String, String>>

    @DELETE("users/{id}/owner")
    suspend fun deleteOwnerByOwner(@Path("id") id: String): Response<Map<String, String>>

    // ==================== REPORTS ====================

    @POST("reports")
    suspend fun submitDailyReport(@Body request: DailyReportRequest): Response<DailyReportResponse>

    @GET("reports")
    suspend fun getAllReports(): Response<List<DailyReportResponse>>

    // Returns role-filtered reports: OWNER=all, TEAM_LEAD=own+team+owners, TEAM_MEMBER=own+team+lead+owners
    @GET("reports/my-team")
    suspend fun getMyTeamReports(): Response<List<DailyReportResponse>>

    @GET("reports/my-reports")
    suspend fun getMyReports(): Response<List<DailyReportResponse>>

    @GET("reports/{id}")
    suspend fun getReportById(@Path("id") reportId: String): Response<DailyReportResponse>

    // ── Comments ──────────────────────────────────────────────────────────────

    @GET("reports/{id}/comments")
    suspend fun getComments(@Path("id") reportId: String): Response<List<ReportCommentResponse>>

    @POST("reports/{id}/comments")
    suspend fun addComment(
        @Path("id") reportId: String,
        @Body request: ReportCommentRequest
    ): Response<ReportCommentResponse>

    @PUT("reports/{id}/hours")
    suspend fun updateProductiveHours(
        @Path("id") reportId: String,
        @Body hours: Map<String, Double>
    ): Response<DailyReportResponse>

    // FIX #6: Delete report endpoint
    @DELETE("reports/{id}")
    suspend fun deleteReport(@Path("id") reportId: String): Response<Map<String, String>>

    // FIX #6: Update full report endpoint
    @PUT("reports/{id}")
    suspend fun updateReport(
        @Path("id") reportId: String,
        @Body request: DailyReportRequest
    ): Response<DailyReportResponse>

    // ==================== DASHBOARD / ANALYTICS ====================

    @GET("analytics/dashboard")
    suspend fun getDashboardStats(): Response<DashboardStatsResponse>

    @GET("analytics/insights")
    suspend fun getOrganizationInsights(): Response<OrganizationInsightsResponse>

    @GET("analytics/recent-activity")
    suspend fun getRecentActivity(): Response<List<RecentActivityResponse>>

    @GET("analytics/activity-feed")
    suspend fun getActivityFeed(
        @Query("limit") limit: Int? = 50,
        @Query("offset") offset: Int? = 0
    ): Response<ActivityFeedResponse>

    @GET("analytics/my-activity")
    suspend fun getMyActivity(
        @Query("limit") limit: Int? = 50,
        @Query("offset") offset: Int? = 0
    ): Response<List<RecentActivityResponse>>

    @GET("analytics/weekly")
    suspend fun getWeeklyAnalytics(): Response<WeeklyAnalyticsResponse>

    @GET("analytics/monthly")
    suspend fun getMonthlyAnalytics(): Response<MonthlyAnalyticsResponse>

    // ==================== STREAKS ====================

    @GET("analytics/streak")
    suspend fun getUserStreak(): Response<UserStreakResponse>

    // ==================== NOTIFICATIONS ====================

    @POST("notifications/send-credentials")
    suspend fun sendCredentials(@Body request: SendCredentialsRequest): Response<SendCredentialsResponse>

    @POST("support/message")
    suspend fun sendSupportMessage(
        @Body request: Map<String, String>
    ): Response<Map<String, String>>
}