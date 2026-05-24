package korzeniowski.mateusz.dev.infrastructure.gtfs.repository

import korzeniowski.mateusz.dev.domain.gtfs.stop.StopId
import korzeniowski.mateusz.dev.domain.gtfs.stop.WheelchairBoarding
import korzeniowski.mateusz.dev.infrastructure.PostgresSpec
import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.StopEntity
import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.StopEntityTestFixtures
import org.jooq.types.DayToSecond
import org.jooq.types.YearToMonth
import org.jooq.types.YearToSecond
import spock.lang.Shared
import spock.lang.Subject

import static korzeniowski.mateusz.dev.infrastructure.gtfs.jooq.tables.Routes.ROUTES
import static korzeniowski.mateusz.dev.infrastructure.gtfs.jooq.tables.StopTimes.STOP_TIMES
import static korzeniowski.mateusz.dev.infrastructure.gtfs.jooq.tables.Stops.STOPS
import static korzeniowski.mateusz.dev.infrastructure.gtfs.jooq.tables.Trips.TRIPS

class JooqStopRepositorySpec extends PostgresSpec {
    @Subject
    @Shared
    JooqStopRepository underTest

    def setupSpec() {
        underTest = new JooqStopRepository(dsl)
    }

    def setup() {
        dsl.truncate(STOP_TIMES).execute()
        dsl.truncate(TRIPS).execute()
        dsl.truncate(ROUTES).execute()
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

    def "should return route IDs grouped by stop"() {
        given:
        insertRoute("R1")
        insertTrip("T1", "R1")
        insertStopTime("T1", "S1", 1)
        insertStopTime("T1", "S2", 2)

        when:
        def result = underTest.findRouteIdsByStop()

        then:
        result.size() == 2
        result[new StopId("S1")]*.value() == ["R1"]
        result[new StopId("S2")]*.value() == ["R1"]
    }

    def "should return distinct route IDs when multiple trips of same route serve a stop"() {
        given:
        insertRoute("R1")
        insertTrip("T1", "R1")
        insertTrip("T2", "R1")
        insertStopTime("T1", "S1", 1)
        insertStopTime("T2", "S1", 1)

        when:
        def result = underTest.findRouteIdsByStop()

        then:
        result[new StopId("S1")]*.value() == ["R1"]
    }

    def "should return multiple routes for a single stop"() {
        given:
        insertRoute("R1")
        insertRoute("R2")
        insertTrip("T1", "R1")
        insertTrip("T3", "R2")
        insertStopTime("T1", "S1", 1)
        insertStopTime("T3", "S1", 1)

        when:
        def result = underTest.findRouteIdsByStop()

        then:
        result[new StopId("S1")]*.value() as Set == ["R1", "R2"] as Set
    }

    def "should return empty map when no stop times exist"() {
        when:
        def result = underTest.findRouteIdsByStop()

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

    private void insertRoute(String routeId) {
        dsl.insertInto(ROUTES)
                .set(ROUTES.ROUTE_ID, routeId)
                .set(ROUTES.ROUTE_SHORT_NAME, routeId)
                .set(ROUTES.ROUTE_TYPE, 0 as short)
                .execute()
    }

    private void insertTrip(String tripId, String routeId) {
        dsl.insertInto(TRIPS)
                .set(TRIPS.TRIP_ID, tripId)
                .set(TRIPS.ROUTE_ID, routeId)
                .set(TRIPS.SERVICE_ID, "WK")
                .execute()
    }

    private void insertStopTime(String tripId, String stopId, int sequence) {
        dsl.insertInto(STOP_TIMES)
                .set(STOP_TIMES.TRIP_ID, tripId)
                .set(STOP_TIMES.STOP_ID, stopId)
                .set(STOP_TIMES.STOP_SEQUENCE, sequence)
                .set(STOP_TIMES.ARRIVAL_TIME, new YearToSecond(new YearToMonth(), new DayToSecond(0, 8, 30, 0)))
                .set(STOP_TIMES.DEPARTURE_TIME, new YearToSecond(new YearToMonth(), new DayToSecond(0, 8, 31, 0)))
                .execute()
    }

}
