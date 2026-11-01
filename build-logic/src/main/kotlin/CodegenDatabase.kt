import org.flywaydb.core.Flyway
import org.gradle.api.services.BuildService
import org.gradle.api.services.BuildServiceParameters
import org.testcontainers.postgresql.PostgreSQLContainer
import org.testcontainers.utility.DockerImageName
import java.io.File

/**
 * Throwaway PostgreSQL used only to generate jOOQ sources. Started on first use and stopped
 * by Gradle when the build finishes, so a build that skips code generation never starts it.
 */
abstract class CodegenDatabase : BuildService<BuildServiceParameters.None>, AutoCloseable {
    private var container: PostgreSQLContainer? = null

    @Synchronized
    fun migrated(migrations: File): PostgreSQLContainer {
        container?.let { return it }
        val started = PostgreSQLContainer(DockerImageName.parse("postgres:17-alpine")).also { it.start() }
        Flyway.configure()
            .dataSource(started.jdbcUrl, started.username, started.password)
            .locations("filesystem:${migrations.absolutePath}")
            .load()
            .migrate()
        container = started
        return started
    }

    override fun close() {
        container?.stop()
    }

}
