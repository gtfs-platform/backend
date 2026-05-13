package korzeniowski.mateusz.dev.infrastructure.gtfs.repository;

import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.StopEntity;
import korzeniowski.mateusz.dev.infrastructure.gtfs.jooq.tables.records.StopsRecord;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.jooq.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

import static korzeniowski.mateusz.dev.infrastructure.gtfs.jooq.Tables.STOPS;

@Repository
@RequiredArgsConstructor
public class StopRepository {
    private static final int BATCH_SIZE = 500;

    private final DSLContext dsl;

    public void saveAll(List<StopEntity> stops) {
        for (int offset = 0; offset < stops.size(); offset += BATCH_SIZE) {
            var chunk = stops.subList(offset, Math.min(offset + BATCH_SIZE, stops.size()));
            dsl.batch(chunk.stream().map(this::upsertQuery).toList()).execute();
        }
    }

    private Query upsertQuery(StopEntity stop) {
        var record = toRecord(stop);
        return dsl.insertInto(STOPS)
                .set(record)
                .onConflict(STOPS.STOP_ID)
                .doUpdate()
                .set(record);
    }

    private StopsRecord toRecord(StopEntity stop) {
        var record = new StopsRecord();
        record.setStopId(stop.stopId());
        record.setStopCode(stop.stopCode());
        record.setStopName(stop.stopName());
        record.setStopDesc(stop.stopDesc());
        record.setStopLat(stop.stopLat());
        record.setStopLon(stop.stopLon());
        record.setZoneId(stop.zoneId());
        record.setStopUrl(stop.stopUrl());
        record.setLocationType(stop.locationType());
        record.setParentStation(stop.parentStation());
        record.setStopTimezone(stop.stopTimezone());
        record.setWheelchairBoarding(stop.wheelchairBoarding());
        return record;
    }
}
