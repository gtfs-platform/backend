package korzeniowski.mateusz.dev.infrastructure.gtfs.entity

class TripEntityTestFixtures {

    static final TripEntity TRIP_1 = new TripEntity(
        "R1", "WK", "T1", "Helenówek", null,
        0 as short, null, "SH1", null, null
    )

    static final TripEntity TRIP_2 = new TripEntity(
        "R1", "WK", "T2", "Chocianowice", null,
        1 as short, null, "SH1", null, null
    )

    static final TripEntity TRIP_3 = new TripEntity(
        "R2", "WK", "T3", "Retkinia", null,
        0 as short, null, "SH2", null, null
    )

}
