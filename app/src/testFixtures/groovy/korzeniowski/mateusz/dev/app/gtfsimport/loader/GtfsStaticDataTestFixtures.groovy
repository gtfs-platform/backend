package korzeniowski.mateusz.dev.app.gtfsimport.loader

import static korzeniowski.mateusz.dev.app.gtfsimport.entity.AgencyEntityTestFixtures.AGENCY_1
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.CalendarDateEntityTestFixtures.CALENDAR_DATE_1
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.CalendarDateEntityTestFixtures.CALENDAR_DATE_2
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.CalendarEntityTestFixtures.CALENDAR_1
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.CalendarEntityTestFixtures.CALENDAR_2
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.FeedInfoEntityTestFixtures.FEED_INFO_1
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.RouteEntityTestFixtures.ROUTE_1
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.RouteEntityTestFixtures.ROUTE_2
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.ShapeEntityTestFixtures.SHAPE_1
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.ShapeEntityTestFixtures.SHAPE_2
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.ShapeEntityTestFixtures.SHAPE_3
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.StopEntityTestFixtures.STOP_1
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.StopEntityTestFixtures.STOP_2
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.StopEntityTestFixtures.STOP_3
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.StopTimeEntityTestFixtures.STOP_TIME_1
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.StopTimeEntityTestFixtures.STOP_TIME_2
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.StopTimeEntityTestFixtures.STOP_TIME_3
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.TripEntityTestFixtures.TRIP_1
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.TripEntityTestFixtures.TRIP_2
import static korzeniowski.mateusz.dev.app.gtfsimport.entity.TripEntityTestFixtures.TRIP_3

class GtfsStaticDataTestFixtures {

    static final GtfsStaticData STATIC_DATA_1 = new GtfsStaticData(
        [AGENCY_1],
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
