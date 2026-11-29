package com.example.standuptrackapp.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ReportCommentRequest(
    @SerializedName("content") val content: String
)
