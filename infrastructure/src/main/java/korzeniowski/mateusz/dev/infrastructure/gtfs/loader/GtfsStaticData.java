package korzeniowski.mateusz.dev.infrastructure.gtfs.loader;

import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.AgencyEntity;
import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.CalendarDateEntity;
import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.CalendarEntity;
import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.FeedInfoEntity;
import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.RouteEntity;
import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.ShapeEntity;
import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.StopEntity;
import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.StopTimeEntity;
import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.TripEntity;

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
