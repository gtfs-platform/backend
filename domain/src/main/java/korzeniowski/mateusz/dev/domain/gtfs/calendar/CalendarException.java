package korzeniowski.mateusz.dev.domain.gtfs.calendar;

import java.time.LocalDate;

public record CalendarException(
        String serviceId,
        LocalDate date,
        ExceptionType type
) {
}
