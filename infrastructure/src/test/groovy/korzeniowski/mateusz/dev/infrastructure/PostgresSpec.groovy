package korzeniowski.mateusz.dev.infrastructure

import org.flywaydb.core.Flyway
import org.jooq.DSLContext
import org.jooq.SQLDialect
import org.jooq.impl.DSL
import org.testcontainers.postgresql.PostgreSQLContainer
import org.testcontainers.utility.DockerImageName
import spock.lang.Shared
import spock.lang.Specification

import java.sql.DriverManager

abstract class PostgresSpec extends Specification {
    @Shared
    PostgreSQLContainer container = new PostgreSQLContainer(DockerImageName.parse("postgres:17-alpine"))

    @Shared
    DSLContext dsl

    def setupSpec() {
        container.start()
        Flyway.configure()
            .dataSource(container.jdbcUrl, container.username, container.password)
            .load()
            .migrate()
        dsl = DSL.using(DriverManager.getConnection(container.jdbcUrl, container.username, container.password), SQLDialect.POSTGRES)
    }

    def cleanupSpec() {
        container.stop()
    }
}
