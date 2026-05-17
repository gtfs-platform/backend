package korzeniowski.mateusz.dev.infrastructure.gtfs.entity

import java.time.LocalDate

class CalendarDateEntityTestFixtures {

    static final CalendarDateEntity CALENDAR_DATE_1 = new CalendarDateEntity(
        "WK", LocalDate.of(2025, 5, 1), 1 as short
    )

    static final CalendarDateEntity CALENDAR_DATE_2 = new CalendarDateEntity(
        "WK", LocalDate.of(2025, 12, 25), 2 as short
    )

}
