package korzeniowski.mateusz.dev.infrastructure.gtfs.repository;

import korzeniowski.mateusz.dev.domain.gtfs.stop.Stop;
import korzeniowski.mateusz.dev.domain.gtfs.stop.StopId;
import korzeniowski.mateusz.dev.domain.gtfs.stop.WheelchairBoarding;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

import static korzeniowski.mateusz.dev.infrastructure.gtfs.jooq.tables.Stops.STOPS;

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
                        WheelchairBoarding.fromGtfs(
                                Optional.ofNullable(record.get(STOPS.WHEELCHAIR_BOARDING))
                                        .map(Short::intValue)
                                        .orElse(0))
                ));
    }

}
