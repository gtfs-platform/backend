package korzeniowski.mateusz.dev.infrastructure.gtfs.repository;

import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.TripEntity;
import korzeniowski.mateusz.dev.infrastructure.gtfs.jooq.tables.records.TripsRecord;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.jooq.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

import static korzeniowski.mateusz.dev.infrastructure.gtfs.jooq.Tables.TRIPS;

@Repository
@RequiredArgsConstructor
public class TripRepository {
    private static final int BATCH_SIZE = 500;

    private final DSLContext dsl;

    public void saveAll(List<TripEntity> trips) {
        for (int offset = 0; offset < trips.size(); offset += BATCH_SIZE) {
            var chunk = trips.subList(offset, Math.min(offset + BATCH_SIZE, trips.size()));
            dsl.batch(chunk.stream().map(this::upsertQuery).toList()).execute();
        }
    }

    private Query upsertQuery(TripEntity trip) {
        var record = toRecord(trip);
        return dsl.insertInto(TRIPS)
                .set(record)
                .onConflict(TRIPS.TRIP_ID)
                .doUpdate()
                .set(record);
    }

    private TripsRecord toRecord(TripEntity trip) {
        var record = new TripsRecord();
        record.setTripId(trip.tripId());
        record.setRouteId(trip.routeId());
        record.setServiceId(trip.serviceId());
        record.setTripHeadsign(trip.tripHeadsign());
        record.setTripShortName(trip.tripShortName());
        record.setDirectionId(trip.directionId());
        record.setBlockId(trip.blockId());
        record.setShapeId(trip.shapeId());
        record.setWheelchairAccessible(trip.wheelchairAccessible());
        record.setBikesAllowed(trip.bikesAllowed());
        return record;
    }
}
