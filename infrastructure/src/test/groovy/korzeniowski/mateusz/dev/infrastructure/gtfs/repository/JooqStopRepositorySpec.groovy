package korzeniowski.mateusz.dev.infrastructure.gtfs.repository

import korzeniowski.mateusz.dev.domain.gtfs.stop.WheelchairBoarding
import korzeniowski.mateusz.dev.infrastructure.PostgresSpec
import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.StopEntity
import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.StopEntityTestFixtures
import spock.lang.Shared
import spock.lang.Subject

import static korzeniowski.mateusz.dev.infrastructure.gtfs.jooq.tables.Stops.STOPS

class JooqStopRepositorySpec extends PostgresSpec {
    @Subject
    @Shared
    JooqStopRepository underTest

    def setupSpec() {
        underTest = new JooqStopRepository(dsl)
    }

    def setup() {
        dsl.truncate(STOPS).execute()
    }

    def "should return all stops"() {
        given:
        insert(StopEntityTestFixtures.STOP_1)
        insert(StopEntityTestFixtures.STOP_2)

        when:
        def result = underTest.findAll()

        then:
        result.size() == 2
        result*.id()*.value() as Set == ["S1", "S2"] as Set
    }

    def "should map stop fields correctly"() {
        given:
        insert(StopEntityTestFixtures.STOP_1)

        when:
        def stop = underTest.findAll().first()

        then:
        stop.id().value() == "S1"
        stop.code() == "0001"
        stop.name() == "Manufaktura"
        stop.latitude() == 51.7769d
        stop.longitude() == 19.4547d
        stop.wheelchairBoarding() == WheelchairBoarding.NO_INFO
    }

    def "should exclude stops with null coordinates"() {
        given:
        insert(StopEntityTestFixtures.STOP_1)
        dsl.insertInto(STOPS)
                .set(STOPS.STOP_ID, "no_coords")
                .set(STOPS.STOP_NAME, "No Coordinates Stop")
                .execute()

        when:
        def result = underTest.findAll()

        then:
        result.size() == 1
        result.first().id().value() == "S1"
    }

    def "should map wheelchair boarding to correct enum value"() {
        given:
        dsl.insertInto(STOPS)
                .set(STOPS.STOP_ID, "wb_stop")
                .set(STOPS.STOP_NAME, "Wheelchair Stop")
                .set(STOPS.STOP_LAT, 51.76d)
                .set(STOPS.STOP_LON, 19.45d)
                .set(STOPS.WHEELCHAIR_BOARDING, wheelchairBoarding as Short)
                .execute()

        when:
        def stop = underTest.findAll().first()

        then:
        stop.wheelchairBoarding() == expected

        where:
        wheelchairBoarding | expected
        1                  | WheelchairBoarding.ACCESSIBLE
        2                  | WheelchairBoarding.NOT_ACCESSIBLE
    }

    def "should return empty list when no stops exist"() {
        when:
        def result = underTest.findAll()

        then:
        result.isEmpty()
    }

    private void insert(StopEntity entity) {
        dsl.insertInto(STOPS)
                .set(STOPS.STOP_ID, entity.stopId())
                .set(STOPS.STOP_CODE, entity.stopCode())
                .set(STOPS.STOP_NAME, entity.stopName())
                .set(STOPS.STOP_LAT, entity.stopLat())
                .set(STOPS.STOP_LON, entity.stopLon())
                .set(STOPS.WHEELCHAIR_BOARDING, entity.wheelchairBoarding())
                .execute()
    }

}
