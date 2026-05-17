package korzeniowski.mateusz.dev.infrastructure.gtfs.entity

import java.time.Duration

class StopTimeEntityTestFixtures {

    static final StopTimeEntity STOP_TIME_1 = new StopTimeEntity(
        "T1", Duration.ofSeconds(30600), Duration.ofSeconds(30660),
        "S1", 1, null, 0 as short, 0 as short, 1.5d, 1 as short
    )

    static final StopTimeEntity STOP_TIME_2 = new StopTimeEntity(
        "T1", Duration.ofSeconds(30780), Duration.ofSeconds(30840),
        "S2", 2, null, 0 as short, 0 as short, 3.2d, 1 as short
    )

    static final StopTimeEntity STOP_TIME_3 = new StopTimeEntity(
        "T2", Duration.ofSeconds(32400), Duration.ofSeconds(32460),
        "S2", 1, null, 0 as short, 0 as short, 0.0d, 1 as short
    )

}
