package korzeniowski.mateusz.dev.app.gtfsimport.loader

import static korzeniowski.mateusz.dev.app.gtfsimport.entity.AgencyEntityTestFixtures.MPK_LODZ
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.CalendarDateEntityTestFixtures.WEEKDAYS_ADDED_ON_MAY_DAY
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.CalendarDateEntityTestFixtures.WEEKDAYS_REMOVED_ON_CHRISTMAS
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.CalendarEntityTestFixtures.WEEKDAYS
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.CalendarEntityTestFixtures.WEEKENDS
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.FeedInfoEntityTestFixtures.MPK_LODZ_FEED_INFO
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.RouteEntityTestFixtures.BUS_50
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.RouteEntityTestFixtures.TRAM_1
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.ShapeEntityTestFixtures.TRAM_1_SHAPE_END
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.ShapeEntityTestFixtures.TRAM_1_SHAPE_MIDDLE
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.ShapeEntityTestFixtures.TRAM_1_SHAPE_START
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.StopEntityTestFixtures.LODZ_FABRYCZNA
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.StopEntityTestFixtures.MANUFAKTURA
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.StopEntityTestFixtures.PIOTRKOWSKA_CENTRUM
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.StopTimeEntityTestFixtures.TRAM_1_TO_CHOCIANOWICE_AT_PIOTRKOWSKA
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.StopTimeEntityTestFixtures.TRAM_1_TO_HELENOWEK_AT_MANUFAKTURA
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.StopTimeEntityTestFixtures.TRAM_1_TO_HELENOWEK_AT_PIOTRKOWSKA
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.TripEntityTestFixtures.BUS_50_TO_RETKINIA
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.TripEntityTestFixtures.TRAM_1_TO_CHOCIANOWICE
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.TripEntityTestFixtures.TRAM_1_TO_HELENOWEK

class GtfsStaticDataTestFixtures {

    static final GtfsStaticData COMPLETE_FEED = new GtfsStaticData(
        [MPK_LODZ],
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
