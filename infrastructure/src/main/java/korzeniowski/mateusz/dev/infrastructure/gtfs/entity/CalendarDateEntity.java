package korzeniowski.mateusz.dev.infrastructure.gtfs.entity;

import java.time.LocalDate;

public record CalendarDateEntity(
        String serviceId,
        LocalDate date,
        Integer exceptionType
) {
}
