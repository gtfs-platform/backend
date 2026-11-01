package korzeniowski.mateusz.dev.app.gtfsimport.entity;

import java.time.LocalDate;

public record CalendarEntity(
        String serviceId,
        Boolean monday,
        Boolean tuesday,
        Boolean wednesday,
        Boolean thursday,
        Boolean friday,
        Boolean saturday,
        Boolean sunday,
        LocalDate startDate,
        LocalDate endDate
) {
}
