package com.example.standuptrackapp.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ApiError(
    @SerializedName("error") val error: String
)