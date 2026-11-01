package korzeniowski.mateusz.dev.app.stop.persistence;

import korzeniowski.mateusz.dev.app.stop.StopRepository;
import korzeniowski.mateusz.dev.app.route.domain.RouteId;
import korzeniowski.mateusz.dev.app.stop.domain.Stop;
import korzeniowski.mateusz.dev.app.stop.domain.StopId;
import korzeniowski.mateusz.dev.app.stop.domain.WheelchairBoarding;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static korzeniowski.mateusz.dev.gtfsdb.jooq.tables.Stops.STOPS;
import static korzeniowski.mateusz.dev.gtfsdb.jooq.tables.Trips.TRIPS;
import static korzeniowski.mateusz.dev.gtfsdb.jooq.tables.StopTimes.STOP_TIMES;

@Repository
@RequiredArgsConstructor
public class JooqStopRepository implements StopRepository {
    private final DSLContext dsl;

    @Override
    public List<Stop> findAll() {
        return dsl
                .select(STOPS.STOP_ID, STOPS.STOP_CODE, STOPS.STOP_NAME, STOPS.STOP_LAT, STOPS.STOP_LON, STOPS.WHEELCHAIR_BOARDING)
                .from(STOPS)
                .where(STOPS.STOP_LAT.isNotNull().and(STOPS.STOP_LON.isNotNull()))
                .fetch(record -> new Stop(
                        new StopId(record.get(STOPS.STOP_ID)),
                        record.get(STOPS.STOP_CODE),
                        record.get(STOPS.STOP_NAME),
                        record.get(STOPS.STOP_LAT),
                        record.get(STOPS.STOP_LON),
                        WheelchairBoarding.fromCode(record.get(STOPS.WHEELCHAIR_BOARDING))
                ));
    }

    @Override
    public Map<StopId, List<RouteId>> findRouteIdsByStop() {
        return dsl
                .selectDistinct(STOP_TIMES.STOP_ID, TRIPS.ROUTE_ID)
                .from(STOP_TIMES)
                .join(TRIPS).using(STOP_TIMES.TRIP_ID)
                .fetchGroups(STOP_TIMES.STOP_ID, TRIPS.ROUTE_ID)
                .entrySet().stream()
                .collect(Collectors.toMap(
                        entry -> new StopId(entry.getKey()),
                        entry -> entry.getValue().stream().map(RouteId::new).toList()
                ));
    }

}
