package korzeniowski.mateusz.dev.app.departure;

import korzeniowski.mateusz.dev.app.departure.domain.CalendarException;
import korzeniowski.mateusz.dev.app.departure.domain.ServiceCalendar;

import java.time.LocalDate;
import java.util.List;

public interface CalendarRepository {
    List<ServiceCalendar> findCoveringDate(LocalDate date);

    List<CalendarException> findExceptionsForDate(LocalDate date);

}
