package korzeniowski.mateusz.dev.infrastructure.gtfs.repository;

import korzeniowski.mateusz.dev.domain.gtfs.calendar.CalendarException;
import korzeniowski.mateusz.dev.domain.gtfs.calendar.ServiceCalendar;

import java.time.LocalDate;
import java.util.List;

public interface CalendarRepository {
    List<ServiceCalendar> findCoveringDate(LocalDate date);

    List<CalendarException> findExceptionsForDate(LocalDate date);

}
