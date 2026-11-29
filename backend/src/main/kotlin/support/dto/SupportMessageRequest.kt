package com.standuptrack.app.support.dto

import kotlinx.serialization.Serializable

@Serializable
data class SupportMessageRequest(
    val title: String,
    val message: String
)
