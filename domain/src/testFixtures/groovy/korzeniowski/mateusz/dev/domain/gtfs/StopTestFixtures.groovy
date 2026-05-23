package korzeniowski.mateusz.dev.domain.gtfs

class StopTestFixtures {
    static final Stop STOP_1 = new Stop(
            new StopId("stop_001"),
            "A01",
            "Plac Wolności",
            51.7592,
            19.4560,
            WheelchairBoarding.ACCESSIBLE
    )

    static final Stop STOP_2 = new Stop(
            new StopId("stop_002"),
            "B02",
            "Kościuszki",
            51.7600,
            19.4570,
            WheelchairBoarding.NO_INFO
    )

    static final Stop STOP_3 = new Stop(
            new StopId("stop_003"),
            null,
            "Piotrkowska Centrum",
            51.7680,
            19.4560,
            WheelchairBoarding.NOT_ACCESSIBLE
    )

}
