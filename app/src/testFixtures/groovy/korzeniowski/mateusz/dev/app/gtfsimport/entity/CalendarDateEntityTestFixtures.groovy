package korzeniowski.mateusz.dev.app.gtfsimport.entity

import java.time.LocalDate

class CalendarDateEntityTestFixtures {

    static final CalendarDateEntity WEEKDAYS_ADDED_ON_MAY_DAY = new CalendarDateEntity(
        "WK", LocalDate.of(2025, 5, 1), 1 as short
    )

    static final CalendarDateEntity WEEKDAYS_REMOVED_ON_CHRISTMAS = new CalendarDateEntity(
        "WK", LocalDate.of(2025, 12, 25), 2 as short
    )

}
