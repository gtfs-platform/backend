package korzeniowski.mateusz.dev.app.realtime;

import korzeniowski.mateusz.dev.app.realtime.domain.TripDelay;

import java.util.List;

public interface GtfsRtParser {
    List<TripDelay> parse(byte[] bytes);

}
