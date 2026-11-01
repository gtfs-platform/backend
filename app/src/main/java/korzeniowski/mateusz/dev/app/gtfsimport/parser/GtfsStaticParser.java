package korzeniowski.mateusz.dev.app.gtfsimport.parser;

import korzeniowski.mateusz.dev.app.gtfsimport.loader.GtfsStaticData;

public interface GtfsStaticParser {
    GtfsStaticData parse(byte[] zipBytes);

}
