package com.standuptrack.app.user.service
import java.util.concurrent.ConcurrentHashMap

object TestPasswordStore {
    private val passwords = ConcurrentHashMap<String, String>() // email -> password

    fun store(email: String, password: String) {
        if (System.getenv("APP_ENV") == "development") {
            passwords[email] = password
            println("🔑 TEST PASSWORD STORED for $email: $password")
        }
    }

    fun get(email: String): String? = passwords[email]

    fun getAll(): Map<String, String> = passwords.toMap()

    fun printAll() {
        if (passwords.isEmpty()) {
            println("📋 No test passwords stored yet")
            return
        }

        println("\n" + "=".repeat(60))
        println("🔑 TEST USER CREDENTIALS (Development Only)")
        println("=".repeat(60))
        passwords.forEach { (email, password) ->
            println("Email:    $email")
            println("Password: $password")
            println("-".repeat(60))
        }
        println("=".repeat(60) + "\n")
    }
}