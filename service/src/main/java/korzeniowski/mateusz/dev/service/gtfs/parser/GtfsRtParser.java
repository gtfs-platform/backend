package korzeniowski.mateusz.dev.service.gtfs.parser;

import korzeniowski.mateusz.dev.domain.gtfs.trip.TripDelay;

import java.util.List;

public interface GtfsRtParser {
    List<TripDelay> parse(byte[] bytes);

}
