package com.example.standuptrackapp.data.remote.dto

import com.google.gson.annotations.SerializedName
data class UserResponse(
    @SerializedName("id")             val id: String,
    @SerializedName("email")          val email: String,
    @SerializedName("name")           val name: String,
    @SerializedName("role")           val role: String,
    @SerializedName("organizationId") val organizationId: String,
    @SerializedName("avatarUrl")      val avatarUrl: String?,
    /** Returned by backend as ISO-8601 datetime, e.g. "2025-01-15T10:30:00". Null-safe. */
    @SerializedName("joinedAt")       val joinedAt: String? = null,
    @SerializedName("addedByName")    val addedByName: String? = null,
    @SerializedName("addedByRole")    val addedByRole: String? = null,
    @SerializedName("createdByName")  val createdByName: String? = null,
    @SerializedName("createdByRole")  val createdByRole: String? = null,
    @SerializedName("teamLeadId")     val teamLeadId: String? = null,
    @SerializedName("createdBy")      val createdBy: String? = null
)