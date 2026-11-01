package korzeniowski.mateusz.dev.app.gtfsimport.loader;

import korzeniowski.mateusz.dev.app.gtfsimport.entity.AgencyEntity;
import korzeniowski.mateusz.dev.app.gtfsimport.entity.CalendarDateEntity;
import korzeniowski.mateusz.dev.app.gtfsimport.entity.CalendarEntity;
import korzeniowski.mateusz.dev.app.gtfsimport.entity.FeedInfoEntity;
import korzeniowski.mateusz.dev.app.gtfsimport.entity.RouteEntity;
import korzeniowski.mateusz.dev.app.gtfsimport.entity.ShapeEntity;
import korzeniowski.mateusz.dev.app.gtfsimport.entity.StopEntity;
import korzeniowski.mateusz.dev.app.gtfsimport.entity.StopTimeEntity;
import korzeniowski.mateusz.dev.app.gtfsimport.entity.TripEntity;

import java.util.List;

public record GtfsStaticData(
        List<AgencyEntity> agencies,
        List<RouteEntity> routes,
        List<TripEntity> trips,
        List<StopEntity> stops,
        List<StopTimeEntity> stopTimes,
        List<CalendarEntity> calendars,
        List<CalendarDateEntity> calendarDates,
        List<ShapeEntity> shapes,
        List<FeedInfoEntity> feedInfos
) {
}
