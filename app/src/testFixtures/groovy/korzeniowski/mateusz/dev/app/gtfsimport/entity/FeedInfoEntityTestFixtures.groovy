package korzeniowski.mateusz.dev.app.gtfsimport.entity

import java.time.LocalDate

class FeedInfoEntityTestFixtures {

    static final FeedInfoEntity MPK_LODZ_FEED_INFO = new FeedInfoEntity(
        "MPK Łódź", "http://mpk.lodz.pl", "pl",
        LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31),
        "1.0", null, null
    )

}
