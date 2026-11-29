package com.standuptrack.app.config

import com.standuptrack.app.persistence.tables.ActivitiesTable
import com.standuptrack.app.persistence.tables.DailyReportsTable
import com.standuptrack.app.persistence.tables.OrganizationsTable
import com.standuptrack.app.persistence.tables.ReportCommentsTable
import com.standuptrack.app.persistence.tables.UsersTable
import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import io.ktor.server.config.*
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction
import org.slf4j.LoggerFactory

object DatabaseFactory {
    private val logger = LoggerFactory.getLogger(DatabaseFactory::class.java)
    private var hikariDataSource: HikariDataSource? = null

    fun init(appConfig: ApplicationConfig) {
        val dbConfig = appConfig.config("ktor.db")

        val jdbcUrl = dbConfig.property("url").getString()
        val driver = dbConfig.property("driver").getString()
        val user = dbConfig.property("user").getString()
        val password = dbConfig.property("password").getString()

        val hikariConfig = HikariConfig().apply {
            this.jdbcUrl = jdbcUrl
            this.driverClassName = driver
            this.username = user
            this.password = password

            maximumPoolSize = 10
            minimumIdle = 2
            isAutoCommit = false
            transactionIsolation = "TRANSACTION_REPEATABLE_READ"
            validate()
        }

        hikariDataSource = HikariDataSource(hikariConfig)

        Database.connect(hikariDataSource!!)

        // Create schema if missing (safe operation - only creates if not exists)
        transaction {
            SchemaUtils.createMissingTablesAndColumns(
                OrganizationsTable,
                UsersTable,
                DailyReportsTable,
                ActivitiesTable,
                ReportCommentsTable    // was missing — caused "Failed to add comment"
            )
        }

        logger.info("Database initialized successfully with all tables")
    }

    fun getDataSource(): HikariDataSource = hikariDataSource
        ?: error("Database not initialized")

    /**
     * Close database connections and connection pool
     * Call this during application shutdown
     */
    fun close() {
        hikariDataSource?.let { dataSource ->
            try {
                logger.info("Closing database connection pool...")
                dataSource.close()
                hikariDataSource = null
                logger.info("Database connection pool closed successfully")
            } catch (e: Exception) {
                logger.error("Error closing database connection pool", e)
            }
        } ?: run {
            logger.warn("Database connection pool was not initialized or already closed")
        }
    }
}