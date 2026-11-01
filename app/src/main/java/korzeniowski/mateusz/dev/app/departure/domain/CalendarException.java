package korzeniowski.mateusz.dev.app.departure.domain;

import java.time.LocalDate;

public record CalendarException(
        String serviceId,
        LocalDate date,
        ExceptionType type
) {
}
