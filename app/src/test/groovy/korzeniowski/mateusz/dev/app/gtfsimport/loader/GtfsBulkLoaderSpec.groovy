package korzeniowski.mateusz.dev.app.gtfsimport.loader

import korzeniowski.mateusz.dev.app.PostgresSpec
import spock.lang.Shared
import spock.lang.Subject

import static korzeniowski.mateusz.dev.app.gtfsimport.entity.AgencyEntityTestFixtures.MPK_LODZ
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.AgencyEntityTestFixtures.ZTM_WARSAW
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.CalendarDateEntityTestFixtures.WEEKDAYS_ADDED_ON_MAY_DAY
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.CalendarDateEntityTestFixtures.WEEKDAYS_REMOVED_ON_CHRISTMAS
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.CalendarEntityTestFixtures.WEEKDAYS
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.CalendarEntityTestFixtures.WEEKENDS
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.FeedInfoEntityTestFixtures.MPK_LODZ_FEED_INFO
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.RouteEntityTestFixtures.TRAM_1
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.RouteEntityTestFixtures.BUS_50
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.ShapeEntityTestFixtures.TRAM_1_SHAPE_START
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.ShapeEntityTestFixtures.TRAM_1_SHAPE_MIDDLE
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.ShapeEntityTestFixtures.TRAM_1_SHAPE_END
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.StopEntityTestFixtures.MANUFAKTURA
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.StopEntityTestFixtures.PIOTRKOWSKA_CENTRUM
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.StopEntityTestFixtures.LODZ_FABRYCZNA
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.StopTimeEntityTestFixtures.TRAM_1_TO_HELENOWEK_AT_MANUFAKTURA
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.StopTimeEntityTestFixtures.TRAM_1_TO_HELENOWEK_AT_PIOTRKOWSKA
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.StopTimeEntityTestFixtures.TRAM_1_TO_CHOCIANOWICE_AT_PIOTRKOWSKA
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.TripEntityTestFixtures.TRAM_1_TO_HELENOWEK
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.TripEntityTestFixtures.TRAM_1_TO_CHOCIANOWICE
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.TripEntityTestFixtures.BUS_50_TO_RETKINIA
import static korzeniowski.mateusz.dev.gtfsdb.jooq.Tables.AGENCY
import static korzeniowski.mateusz.dev.gtfsdb.jooq.Tables.ROUTES
import static korzeniowski.mateusz.dev.gtfsdb.jooq.Tables.STOPS
import static korzeniowski.mateusz.dev.gtfsdb.jooq.Tables.TRIPS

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
        underTest.replace(new GtfsStaticData([MPK_LODZ], [], [], [], [], [], [], [], []))

        then:
        dsl.fetchCount(AGENCY) == 1
        dsl.fetchCount(ROUTES) == 0
        dsl.fetchCount(TRIPS) == 0
        dsl.fetchCount(STOPS) == 0
    }

    private static GtfsStaticData fullData() {
        new GtfsStaticData(
            [MPK_LODZ, ZTM_WARSAW],
            [TRAM_1, BUS_50],
            [TRAM_1_TO_HELENOWEK, TRAM_1_TO_CHOCIANOWICE, BUS_50_TO_RETKINIA],
            [MANUFAKTURA, PIOTRKOWSKA_CENTRUM, LODZ_FABRYCZNA],
            [TRAM_1_TO_HELENOWEK_AT_MANUFAKTURA, TRAM_1_TO_HELENOWEK_AT_PIOTRKOWSKA, TRAM_1_TO_CHOCIANOWICE_AT_PIOTRKOWSKA],
            [WEEKDAYS, WEEKENDS],
            [WEEKDAYS_ADDED_ON_MAY_DAY, WEEKDAYS_REMOVED_ON_CHRISTMAS],
            [TRAM_1_SHAPE_START, TRAM_1_SHAPE_MIDDLE, TRAM_1_SHAPE_END],
            [MPK_LODZ_FEED_INFO]
        )
    }
}
