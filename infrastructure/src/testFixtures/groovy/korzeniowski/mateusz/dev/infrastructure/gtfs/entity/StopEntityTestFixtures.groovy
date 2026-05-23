package korzeniowski.mateusz.dev.infrastructure.gtfs.entity

class StopEntityTestFixtures {

    static final StopEntity STOP_1 = new StopEntity(
        "S1", "0001", "Manufaktura", null,
        51.7769d, 19.4547d, "1", null,
        0 as short, null, null, 0 as short
    )

    static final StopEntity STOP_2 = new StopEntity(
        "S2", "0002", "Piotrkowska Centrum", null,
        51.7592d, 19.4560d, "1", null,
        0 as short, null, null, 0 as short
    )

    static final StopEntity STOP_3 = new StopEntity(
        "S3", "0003", "Łódź Fabryczna", null,
        51.7687d, 19.4710d, "1", null,
        1 as short, null, null, 0 as short
    )

}
