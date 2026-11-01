package korzeniowski.mateusz.dev.app.gtfsimport.entity

class TripEntityTestFixtures {

    static final TripEntity TRAM_1_TO_HELENOWEK = new TripEntity(
        "R1", "WK", "T1", "Helenówek", null,
        0 as short, null, "SH1", null, null
    )

    static final TripEntity TRAM_1_TO_CHOCIANOWICE = new TripEntity(
        "R1", "WK", "T2", "Chocianowice", null,
        1 as short, null, "SH1", null, null
    )

    static final TripEntity BUS_50_TO_RETKINIA = new TripEntity(
        "R2", "WK", "T3", "Retkinia", null,
        0 as short, null, "SH2", null, null
    )

}
