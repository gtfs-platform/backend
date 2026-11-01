package korzeniowski.mateusz.dev.service.gtfs.parser;

import com.google.transit.realtime.GtfsRealtime;
import korzeniowski.mateusz.dev.domain.gtfs.stop.StopId;
import korzeniowski.mateusz.dev.domain.gtfs.trip.TripDelay;
import korzeniowski.mateusz.dev.domain.gtfs.trip.TripId;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
public class ProtobufGtfsRtParser implements GtfsRtParser {
    @Override
    public List<TripDelay> parse(byte[] bytes) {
        GtfsRealtime.FeedMessage feed;
        try {
            feed = GtfsRealtime.FeedMessage.parseFrom(bytes);
        } catch (IOException exception) {
            throw new RuntimeException("Failed to parse GTFS-RT feed", exception);
        }

        List<TripDelay> delays = new ArrayList<>();
        for (var entity : feed.getEntityList()) {
            if (!entity.hasTripUpdate()) {
                continue;
            }
            var tripUpdate = entity.getTripUpdate();
            var tripId = new TripId(tripUpdate.getTrip().getTripId());

            for (var stopTimeUpdate : tripUpdate.getStopTimeUpdateList()) {
                if (!stopTimeUpdate.hasDeparture() || !stopTimeUpdate.getDeparture().hasDelay()) {
                    continue;
                }
                delays.add(new TripDelay(
                        tripId,
                        new StopId(stopTimeUpdate.getStopId()),
                        stopTimeUpdate.getDeparture().getDelay()
                ));
            }
        }
        return delays;
    }

}
