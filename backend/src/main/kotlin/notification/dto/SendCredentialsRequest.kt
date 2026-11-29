package com.standuptrack.app.notification.dto

data class SendCredentialsRequest(
    val recipientEmail: String,
    val recipientName: String,
    val temporaryPassword: String
)
