package korzeniowski.mateusz.dev.infrastructure.gtfs.entity

import java.time.LocalDate

class CalendarEntityTestFixtures {

    static final CalendarEntity CALENDAR_1 = new CalendarEntity(
        "WK", true, true, true, true, true, false, false,
        LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31)
    )

    static final CalendarEntity CALENDAR_2 = new CalendarEntity(
        "WE", false, false, false, false, false, true, true,
        LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31)
    )

}
