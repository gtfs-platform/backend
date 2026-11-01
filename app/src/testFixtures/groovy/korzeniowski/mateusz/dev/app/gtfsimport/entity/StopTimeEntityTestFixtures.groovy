package korzeniowski.mateusz.dev.app.gtfsimport.entity

import java.time.Duration

class StopTimeEntityTestFixtures {

    static final StopTimeEntity TRAM_1_TO_HELENOWEK_AT_MANUFAKTURA = new StopTimeEntity(
        "T1", Duration.ofSeconds(30600), Duration.ofSeconds(30660),
        "S1", 1, null, 0 as short, 0 as short, 1.5d, 1 as short
    )

    static final StopTimeEntity TRAM_1_TO_HELENOWEK_AT_PIOTRKOWSKA = new StopTimeEntity(
        "T1", Duration.ofSeconds(30780), Duration.ofSeconds(30840),
        "S2", 2, null, 0 as short, 0 as short, 3.2d, 1 as short
    )

    static final StopTimeEntity TRAM_1_TO_CHOCIANOWICE_AT_PIOTRKOWSKA = new StopTimeEntity(
        "T2", Duration.ofSeconds(32400), Duration.ofSeconds(32460),
        "S2", 1, null, 0 as short, 0 as short, 0.0d, 1 as short
    )

}
