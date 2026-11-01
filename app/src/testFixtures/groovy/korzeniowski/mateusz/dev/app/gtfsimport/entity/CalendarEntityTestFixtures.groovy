package korzeniowski.mateusz.dev.app.gtfsimport.entity

import java.time.LocalDate

class CalendarEntityTestFixtures {

    static final CalendarEntity WEEKDAYS = new CalendarEntity(
        "WK", true, true, true, true, true, false, false,
        LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31)
    )

    static final CalendarEntity WEEKENDS = new CalendarEntity(
        "WE", false, false, false, false, false, true, true,
        LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31)
    )

}
