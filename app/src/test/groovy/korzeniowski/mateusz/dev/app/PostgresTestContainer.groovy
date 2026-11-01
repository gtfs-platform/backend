package korzeniowski.mateusz.dev.app

import org.flywaydb.core.Flyway
import org.testcontainers.postgresql.PostgreSQLContainer
import org.testcontainers.utility.DockerImageName

/**
 * One migrated PostgreSQL per test JVM, shared by {@link PostgresSpec} and the Spring context
 * from {@link TestContainersConfig}. Testcontainers' Ryuk removes it when the JVM exits.
 */
final class PostgresTestContainer {
    static final PostgreSQLContainer INSTANCE = start()

    private PostgresTestContainer() {
    }

    private static PostgreSQLContainer start() {
        def container = new PostgreSQLContainer(DockerImageName.parse("postgres:17-alpine"))
        container.start()
        Flyway.configure()
            .dataSource(container.jdbcUrl, container.username, container.password)
            .load()
            .migrate()
        container
    }

}
