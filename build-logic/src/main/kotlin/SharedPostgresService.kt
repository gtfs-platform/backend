import org.gradle.api.Project
import org.gradle.api.provider.Property
import org.gradle.api.provider.Provider
import org.gradle.api.services.BuildService
import org.gradle.api.services.BuildServiceParameters
import org.testcontainers.postgresql.PostgreSQLContainer
import org.testcontainers.utility.DockerImageName

abstract class SharedPostgresService : BuildService<SharedPostgresService.Params>, AutoCloseable {

    interface Params : BuildServiceParameters {
        val imageTag: Property<String>
    }

    private var container: PostgreSQLContainer? = null

    @Synchronized
    private fun container(): PostgreSQLContainer {
        if (container == null) {
            container = PostgreSQLContainer(DockerImageName.parse(parameters.imageTag.get())).apply {
                start()
            }
        }
        return container!!
    }

    val jdbcUrl: String get() = container().jdbcUrl
    val username: String get() = container().username
    val password: String get() = container().password

    override fun close() {
        container?.stop()
        container = null
    }

    companion object {
        const val SERVICE_NAME = "sharedPostgres"
        const val DEFAULT_IMAGE = "postgres:17-alpine"

        fun register(project: Project): Provider<SharedPostgresService> =
            project.gradle.sharedServices.registerIfAbsent(SERVICE_NAME, SharedPostgresService::class.java) {
                parameters.imageTag.set(DEFAULT_IMAGE)
            }
    }
}
