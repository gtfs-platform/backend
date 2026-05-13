package korzeniowski.mateusz.dev.infrastructure.gtfs.repository;

import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.StopTimeEntity;
import korzeniowski.mateusz.dev.infrastructure.gtfs.jooq.tables.records.StopTimesRecord;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.jooq.Query;
import org.jooq.types.YearToSecond;
import org.springframework.stereotype.Repository;

import java.util.List;

import static korzeniowski.mateusz.dev.infrastructure.gtfs.jooq.Tables.STOP_TIMES;

@Repository
@RequiredArgsConstructor
public class StopTimeRepository {
    private static final int BATCH_SIZE = 1000;

    private final DSLContext dsl;

    public void saveAll(List<StopTimeEntity> stopTimes) {
        for (int offset = 0; offset < stopTimes.size(); offset += BATCH_SIZE) {
            var chunk = stopTimes.subList(offset, Math.min(offset + BATCH_SIZE, stopTimes.size()));
            dsl.batch(chunk.stream().map(this::upsertQuery).toList()).execute();
        }
    }

    private Query upsertQuery(StopTimeEntity stopTime) {
        var record = toRecord(stopTime);
        return dsl.insertInto(STOP_TIMES)
                .set(record)
                .onConflict(STOP_TIMES.TRIP_ID, STOP_TIMES.STOP_SEQUENCE)
                .doUpdate()
                .set(record);
    }

    private StopTimesRecord toRecord(StopTimeEntity stopTime) {
        var record = new StopTimesRecord();
        record.setTripId(stopTime.tripId());
        record.setArrivalTime(YearToSecond.valueOf(stopTime.arrivalTime()));
        record.setDepartureTime(YearToSecond.valueOf(stopTime.departureTime()));
        record.setStopId(stopTime.stopId());
        record.setStopSequence(stopTime.stopSequence());
        record.setStopHeadsign(stopTime.stopHeadsign());
        record.setPickupType(stopTime.pickupType());
        record.setDropOffType(stopTime.dropOffType());
        record.setShapeDistTraveled(stopTime.shapeDistTraveled());
        record.setTimepoint(stopTime.timepoint());
        return record;
    }
}
