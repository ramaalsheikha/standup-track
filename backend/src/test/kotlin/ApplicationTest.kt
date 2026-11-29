package com.standuptrack.app

import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.server.config.*
import io.ktor.server.testing.*
import kotlin.test.Test
import kotlin.test.assertEquals

class ApplicationTest {

    // Real application.conf, with the database swapped for in-memory H2 so tests need no Postgres.
    private val testConfig = ApplicationConfig("application.conf").mergeWith(
        MapApplicationConfig(
            "ktor.db.url" to "jdbc:h2:mem:standuptrack;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
            "ktor.db.driver" to "org.h2.Driver",
            "ktor.db.user" to "sa",
            "ktor.db.password" to "",
        )
    )

    @Test
    fun healthReturnsOk() = testApplication {
        environment { config = testConfig }
        assertEquals(HttpStatusCode.OK, client.get("/health").status)
    }

    @Test
    fun loginWithUnknownUserIsUnauthorized() = testApplication {
        environment { config = testConfig }
        val response = client.post("/api/auth/login") {
            contentType(ContentType.Application.Json)
            setBody("""{"email":"nobody@example.com","password":"wrong-password"}""")
        }
        assertEquals(HttpStatusCode.Unauthorized, response.status)
    }
}
