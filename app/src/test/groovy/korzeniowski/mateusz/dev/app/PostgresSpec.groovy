package korzeniowski.mateusz.dev.app

import org.jooq.DSLContext
import org.jooq.SQLDialect
import org.jooq.impl.DSL
import spock.lang.Shared
import spock.lang.Specification

import java.sql.Connection
import java.sql.DriverManager

abstract class PostgresSpec extends Specification {
    @Shared
    Connection connection

    @Shared
    DSLContext dsl

    def setupSpec() {
        def container = PostgresTestContainer.INSTANCE
        connection = DriverManager.getConnection(container.jdbcUrl, container.username, container.password)
        dsl = DSL.using(connection, SQLDialect.POSTGRES)
    }

    def cleanupSpec() {
        connection.close()
    }

}
