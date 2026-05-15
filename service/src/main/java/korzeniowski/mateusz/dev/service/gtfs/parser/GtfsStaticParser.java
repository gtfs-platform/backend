package korzeniowski.mateusz.dev.service.gtfs.parser;

import korzeniowski.mateusz.dev.service.gtfs.GtfsStaticData;

public interface GtfsStaticParser {
    GtfsStaticData parse(byte[] zipBytes);

}
