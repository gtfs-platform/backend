package korzeniowski.mateusz.dev.infrastructure.gtfs.repository

import korzeniowski.mateusz.dev.infrastructure.PostgresSpec
import spock.lang.Shared
import spock.lang.Subject

import static korzeniowski.mateusz.dev.infrastructure.gtfs.jooq.Tables.GTFS_IMPORT_STATE

class JooqGtfsImportStateRepositorySpec extends PostgresSpec {
    @Subject
    @Shared
    JooqGtfsImportStateRepository underTest

    def setupSpec() {
        underTest = new JooqGtfsImportStateRepository(dsl)
    }

    def setup() {
        dsl.truncate(GTFS_IMPORT_STATE).execute()
    }

    def "should return empty when feed path not found"() {
        when:
        def result = underTest.findByFeedPath("/gtfs/static.zip")

        then:
        result.isEmpty()
    }

    def "should return state after first upsert"() {
        when:
        underTest.upsert("/gtfs/static.zip", '"abc123"', "Wed, 21 Oct 2025 07:28:00 GMT")

        then:
        def result = underTest.findByFeedPath("/gtfs/static.zip")
        result.isPresent()
        result.get().etag() == '"abc123"'
        result.get().lastModified() == "Wed, 21 Oct 2025 07:28:00 GMT"
    }

    def "should update existing state on conflict"() {
        given:
        underTest.upsert("/gtfs/static.zip", '"old-etag"', "old-date")

        when:
        underTest.upsert("/gtfs/static.zip", '"new-etag"', "new-date")

        then:
        def result = underTest.findByFeedPath("/gtfs/static.zip")
        result.isPresent()
        result.get().etag() == '"new-etag"'
        result.get().lastModified() == "new-date"
    }
}
