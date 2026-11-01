package korzeniowski.mateusz.dev.app.departure.persistence;

import korzeniowski.mateusz.dev.app.departure.DepartureRepository;
import korzeniowski.mateusz.dev.app.departure.domain.Departure;
import korzeniowski.mateusz.dev.app.departure.domain.GtfsTime;
import korzeniowski.mateusz.dev.app.route.domain.RouteId;
import korzeniowski.mateusz.dev.app.stop.domain.StopId;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.jooq.types.DayToSecond;
import org.jooq.types.YearToSecond;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

import static korzeniowski.mateusz.dev.gtfsdb.jooq.tables.StopTimes.STOP_TIMES;
import static korzeniowski.mateusz.dev.gtfsdb.jooq.tables.Trips.TRIPS;

@Repository
@RequiredArgsConstructor
public class JooqDepartureRepository implements DepartureRepository {
    private final DSLContext dsl;

    @Override
    public List<Departure> findByStopAndServices(StopId stopId, Set<String> serviceIds) {
        if (serviceIds.isEmpty()) {
            return List.of();
        }
        return dsl
                .select(STOP_TIMES.TRIP_ID, STOP_TIMES.DEPARTURE_TIME, TRIPS.ROUTE_ID, TRIPS.TRIP_HEADSIGN)
                .from(STOP_TIMES)
                .join(TRIPS).using(STOP_TIMES.TRIP_ID)
                .where(STOP_TIMES.STOP_ID.eq(stopId.value()))
                .and(TRIPS.SERVICE_ID.in(serviceIds))
                .orderBy(STOP_TIMES.DEPARTURE_TIME)
                .fetch(record -> new Departure(
                        record.get(STOP_TIMES.TRIP_ID),
                        new RouteId(record.get(TRIPS.ROUTE_ID)),
                        record.get(TRIPS.TRIP_HEADSIGN),
                        toGtfsTime(record.get(STOP_TIMES.DEPARTURE_TIME))
                ));
    }

    private static GtfsTime toGtfsTime(YearToSecond interval) {
        DayToSecond dts = interval.getDayToSecond();
        int total = dts.getDays() * 86400 + dts.getHours() * 3600 + dts.getMinutes() * 60 + (int) dts.getSeconds();
        return new GtfsTime(total);
    }

}
