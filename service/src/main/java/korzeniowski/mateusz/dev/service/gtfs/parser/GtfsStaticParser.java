package korzeniowski.mateusz.dev.service.gtfs.parser;

import korzeniowski.mateusz.dev.infrastructure.gtfs.loader.GtfsStaticData;

public interface GtfsStaticParser {
    GtfsStaticData parse(byte[] zipBytes);

}
