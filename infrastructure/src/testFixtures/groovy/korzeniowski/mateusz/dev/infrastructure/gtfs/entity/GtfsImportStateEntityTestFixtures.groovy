package korzeniowski.mateusz.dev.infrastructure.gtfs.entity

import korzeniowski.mateusz.dev.infrastructure.gtfs.GtfsImportState

class GtfsImportStateEntityTestFixtures {

    static final GtfsImportState IMPORT_STATE_1 = new GtfsImportState(
        '"abc123"', "Wed, 01 Jan 2025 00:00:00 GMT"
    )

    static final GtfsImportState IMPORT_STATE_2 = new GtfsImportState(
        '"def456"', "Thu, 02 Jan 2025 00:00:00 GMT"
    )

}
