package com.standuptrack.app.security

import com.standuptrack.app.user.domain.Role
import com.standuptrack.app.security.model.AuthUserPrincipal
import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.auth0.jwt.interfaces.JWTVerifier
import io.ktor.server.config.*
import io.ktor.server.auth.jwt.*
import java.util.*

object JwtConfig {
    private lateinit var algorithm: Algorithm
    lateinit var verifier: JWTVerifier
        private set
    lateinit var secret: String
        private set
    lateinit var issuer: String
        private set
    lateinit var audience: String
        private set
    lateinit var realm: String
        private set
    var validityMs: Long = 0L
        private set

    fun init(config: ApplicationConfig) {
        val jwt = config.config("ktor").config("security").config("jwt")
        secret = jwt.property("secret").getString()
        issuer = jwt.property("issuer").getString()
        audience = jwt.property("audience").getString()
        realm = jwt.property("realm").getString()
        validityMs = jwt.property("validityMs").getString().toLong()

        algorithm = Algorithm.HMAC256(secret)
        verifier = JWT.require(algorithm)
            .withIssuer(issuer)
            .withAudience(audience)
            .build()
    }

    /**
     * Validate JWT credential into an AuthUserPrincipal, or null if invalid.
     * Expected claims: uid, org, role
     */
    fun validate(credential: JWTCredential): AuthUserPrincipal? {
        return try {
            val uidStr = credential.payload.getClaim("uid").asString()
            val orgStr = credential.payload.getClaim("org").asString()
            val roleStr = credential.payload.getClaim("role").asString()

            if (uidStr == null || orgStr == null || roleStr == null) {
                null
            } else {
                val uid = UUID.fromString(uidStr)
                val orgId = UUID.fromString(orgStr)
                val role = Role.valueOf(roleStr)
                AuthUserPrincipal(uid, orgId, role)
            }
        } catch (t: Throwable) {
            null
        }
    }

    /**
     * Generate a token string for given user claims.
     * (This is a very simple implementation; later you'll include additional claims and more robust handling.)
     */
    fun generateToken(userId: UUID, organizationId: UUID, role: Role): String {
        val now = Date()
        val exp = Date(now.time + validityMs)
        return JWT.create()
            .withIssuer(issuer)
            .withAudience(audience)
            .withClaim("uid", userId.toString())
            .withClaim("org", organizationId.toString())
            .withClaim("role", role.name)
            .withIssuedAt(now)
            .withExpiresAt(exp)
            .sign(algorithm)
    }
}
