package korzeniowski.mateusz.dev.app.stop.domain

class StopTestFixtures {
    static final Stop MANUFAKTURA = new Stop(
            new StopId("S1"),
            "0001",
            "Manufaktura",
            51.7769d,
            19.4547d,
            WheelchairBoarding.NO_INFO
    )

    static final Stop PIOTRKOWSKA_CENTRUM = new Stop(
            new StopId("S2"),
            "0002",
            "Piotrkowska Centrum",
            51.7592d,
            19.4560d,
            WheelchairBoarding.NO_INFO
    )

    static final Stop LODZ_FABRYCZNA = new Stop(
            new StopId("S3"),
            "0003",
            "Łódź Fabryczna",
            51.7687d,
            19.4710d,
            WheelchairBoarding.ACCESSIBLE
    )

}
