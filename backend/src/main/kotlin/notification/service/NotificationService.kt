package com.standuptrack.app.notification.service

import com.standuptrack.app.notification.dto.SendCredentialsRequest
import com.standuptrack.app.notification.dto.SendCredentialsResponse

class NotificationService {

    /**
     * Send credentials to newly created user via email
     *
     * In production, this would integrate with an email service like:
     * - SendGrid
     * - AWS SES
     * - Mailgun
     * - SMTP server
     *
     * For now, we'll log the credentials and return success
     */
    fun sendCredentialsEmail(request: SendCredentialsRequest): Result<SendCredentialsResponse> {
        return try {
            // TODO: Replace with actual email service integration

            // For development: Log the email that would be sent
            println("""
                ========================================
                EMAIL NOTIFICATION
                ========================================
                To: ${request.recipientEmail}
                Subject: Welcome to StandupTrack – Your Account Details
                
                Dear ${request.recipientName},
                
                You have been added to your organisation on StandupTrack.
                
                Your login details:
                
                Email: ${request.recipientEmail}
                Password: ${request.temporaryPassword}
                
                Please log in and change your password immediately.
                
                Best regards,
                The StandupTrack Team
                ========================================
            """.trimIndent())

            // Simulate email sending
            // In production, you would call your email service here:
            // emailService.send(
            //     to = request.recipientEmail,
            //     subject = "Welcome to StandUp Track - Your Account Credentials",
            //     body = emailBody
            // )

            Result.success(
                SendCredentialsResponse(
                    success = true,
                    message = "Credentials sent to ${request.recipientEmail}"
                )
            )
        } catch (e: Exception) {
            Result.failure(Exception("Failed to send credentials email: ${e.message}"))
        }
    }

    /**
     * Format email body with HTML
     */
    private fun formatEmailBody(request: SendCredentialsRequest): String {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <style>
                    body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                    .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                    .header { background-color: #4CAF50; color: white; padding: 20px; text-align: center; }
                    .content { padding: 20px; background-color: #f9f9f9; }
                    .credentials { background-color: white; padding: 15px; margin: 20px 0; border-left: 4px solid #4CAF50; }
                    .footer { text-align: center; padding: 20px; font-size: 12px; color: #666; }
                    .button { background-color: #4CAF50; color: white; padding: 12px 24px; text-decoration: none; border-radius: 4px; display: inline-block; margin: 20px 0; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h1>Welcome to StandUp Track!</h1>
                    </div>
                    <div class="content">
                        <p>Dear ${request.recipientName},</p>
                        <p>Your account has been successfully created. Here are your login credentials:</p>
                        
                        <div class="credentials">
                            <p><strong>Email:</strong> ${request.recipientEmail}</p>
                            <p><strong>Temporary Password:</strong> ${request.temporaryPassword}</p>
                        </div>
                        
                        <p><strong>Important:</strong> Please log in and change your password immediately for security reasons.</p>
                        
                        <a href="https://standuptrack.app/login" class="button">Log In Now</a>
                        
                        <p>If you have any questions, please contact your administrator.</p>
                    </div>
                    <div class="footer">
                        <p>This is an automated message from StandUp Track. Please do not reply to this email.</p>
                    </div>
                </div>
            </body>
            </html>
        """.trimIndent()
    }
}