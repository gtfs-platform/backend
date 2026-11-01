package korzeniowski.mateusz.dev.app.gtfsimport.entity;

import java.time.LocalDate;

public record CalendarDateEntity(
        String serviceId,
        LocalDate date,
        Short exceptionType
) {
}
