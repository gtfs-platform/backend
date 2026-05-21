package korzeniowski.mateusz.dev.infrastructure.gtfs.loader

import korzeniowski.mateusz.dev.infrastructure.PostgresSpec
import spock.lang.Shared
import spock.lang.Subject

import static korzeniowski.mateusz.dev.infrastructure.gtfs.entity.AgencyEntityTestFixtures.AGENCY_1
import static korzeniowski.mateusz.dev.infrastructure.gtfs.entity.AgencyEntityTestFixtures.AGENCY_2
import static korzeniowski.mateusz.dev.infrastructure.gtfs.entity.CalendarDateEntityTestFixtures.CALENDAR_DATE_1
import static korzeniowski.mateusz.dev.infrastructure.gtfs.entity.CalendarDateEntityTestFixtures.CALENDAR_DATE_2
import static korzeniowski.mateusz.dev.infrastructure.gtfs.entity.CalendarEntityTestFixtures.CALENDAR_1
import static korzeniowski.mateusz.dev.infrastructure.gtfs.entity.CalendarEntityTestFixtures.CALENDAR_2
import static korzeniowski.mateusz.dev.infrastructure.gtfs.entity.FeedInfoEntityTestFixtures.FEED_INFO_1
import static korzeniowski.mateusz.dev.infrastructure.gtfs.entity.RouteEntityTestFixtures.ROUTE_1
import static korzeniowski.mateusz.dev.infrastructure.gtfs.entity.RouteEntityTestFixtures.ROUTE_2
import static korzeniowski.mateusz.dev.infrastructure.gtfs.entity.ShapeEntityTestFixtures.SHAPE_1
import static korzeniowski.mateusz.dev.infrastructure.gtfs.entity.ShapeEntityTestFixtures.SHAPE_2
import static korzeniowski.mateusz.dev.infrastructure.gtfs.entity.ShapeEntityTestFixtures.SHAPE_3
import static korzeniowski.mateusz.dev.infrastructure.gtfs.entity.StopEntityTestFixtures.STOP_1
import static korzeniowski.mateusz.dev.infrastructure.gtfs.entity.StopEntityTestFixtures.STOP_2
import static korzeniowski.mateusz.dev.infrastructure.gtfs.entity.StopEntityTestFixtures.STOP_3
import static korzeniowski.mateusz.dev.infrastructure.gtfs.entity.StopTimeEntityTestFixtures.STOP_TIME_1
import static korzeniowski.mateusz.dev.infrastructure.gtfs.entity.StopTimeEntityTestFixtures.STOP_TIME_2
import static korzeniowski.mateusz.dev.infrastructure.gtfs.entity.StopTimeEntityTestFixtures.STOP_TIME_3
import static korzeniowski.mateusz.dev.infrastructure.gtfs.entity.TripEntityTestFixtures.TRIP_1
import static korzeniowski.mateusz.dev.infrastructure.gtfs.entity.TripEntityTestFixtures.TRIP_2
import static korzeniowski.mateusz.dev.infrastructure.gtfs.entity.TripEntityTestFixtures.TRIP_3
import static korzeniowski.mateusz.dev.infrastructure.gtfs.jooq.Tables.AGENCY
import static korzeniowski.mateusz.dev.infrastructure.gtfs.jooq.Tables.ROUTES
import static korzeniowski.mateusz.dev.infrastructure.gtfs.jooq.Tables.STOPS
import static korzeniowski.mateusz.dev.infrastructure.gtfs.jooq.Tables.TRIPS

class GtfsBulkLoaderSpec extends PostgresSpec {

    @Subject
    @Shared
    GtfsBulkLoaderImpl underTest

    def setupSpec() {
        underTest = new GtfsBulkLoaderImpl(dsl)
    }

    def "should load all entities into database"() {
        given:
        def data = fullData()

        when:
        underTest.replace(data)

        then:
        dsl.fetchCount(AGENCY) == 2
        dsl.fetchCount(ROUTES) == 2
        dsl.fetchCount(TRIPS) == 3
        dsl.fetchCount(STOPS) == 3
    }

    def "should truncate existing data before loading"() {
        given:
        underTest.replace(fullData())

        when:
        underTest.replace(new GtfsStaticData([AGENCY_1], [], [], [], [], [], [], [], []))

        then:
        dsl.fetchCount(AGENCY) == 1
        dsl.fetchCount(ROUTES) == 0
        dsl.fetchCount(TRIPS) == 0
        dsl.fetchCount(STOPS) == 0
    }

    private static GtfsStaticData fullData() {
        new GtfsStaticData(
            [AGENCY_1, AGENCY_2],
            [ROUTE_1, ROUTE_2],
            [TRIP_1, TRIP_2, TRIP_3],
            [STOP_1, STOP_2, STOP_3],
            [STOP_TIME_1, STOP_TIME_2, STOP_TIME_3],
            [CALENDAR_1, CALENDAR_2],
            [CALENDAR_DATE_1, CALENDAR_DATE_2],
            [SHAPE_1, SHAPE_2, SHAPE_3],
            [FEED_INFO_1]
        )
    }
}
