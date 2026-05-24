package korzeniowski.mateusz.dev.domain.gtfs.stop

class StopTestFixtures {
    static final Stop STOP_1 = new Stop(
            new StopId("S1"),
            "0001",
            "Manufaktura",
            51.7769d,
            19.4547d,
            WheelchairBoarding.NO_INFO
    )

    static final Stop STOP_2 = new Stop(
            new StopId("S2"),
            "0002",
            "Piotrkowska Centrum",
            51.7592d,
            19.4560d,
            WheelchairBoarding.NO_INFO
    )

    static final Stop STOP_3 = new Stop(
            new StopId("S3"),
            "0003",
            "Łódź Fabryczna",
            51.7687d,
            19.4710d,
            WheelchairBoarding.ACCESSIBLE
    )

}
