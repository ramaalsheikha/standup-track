package com.standuptrack.app.security

import org.mindrot.jbcrypt.BCrypt

object PasswordHasher {
    /**
     * Hash a raw password using BCrypt.
     * Uses BCrypt.gensalt() default strength (10). Increase workload if you need stronger hashing.
     */
    fun hash(password: String): String {
        require(password.isNotEmpty()) { "Password must not be empty" }
        return BCrypt.hashpw(password, BCrypt.gensalt())
    }

    /**
     * Verify a raw password against an existing BCrypt hash.
     * Returns true if match, false otherwise.
     */
    fun verify(password: String, hash: String): Boolean {
        if (password.isEmpty() || hash.isEmpty()) return false
        return try {
            BCrypt.checkpw(password, hash)
        } catch (t: Exception) {
            // If hash format is invalid, treat as non-match
            false
        }
    }
}
