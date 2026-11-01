package korzeniowski.mateusz.dev.app.departure.persistence;

import korzeniowski.mateusz.dev.app.departure.CalendarRepository;
import korzeniowski.mateusz.dev.app.departure.domain.CalendarException;
import korzeniowski.mateusz.dev.app.departure.domain.ExceptionType;
import korzeniowski.mateusz.dev.app.departure.domain.ServiceCalendar;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

import static korzeniowski.mateusz.dev.gtfsdb.jooq.tables.Calendar.CALENDAR;
import static korzeniowski.mateusz.dev.gtfsdb.jooq.tables.CalendarDates.CALENDAR_DATES;

@Repository
@RequiredArgsConstructor
public class JooqCalendarRepository implements CalendarRepository {
    private final DSLContext dsl;

    @Override
    public List<ServiceCalendar> findCoveringDate(LocalDate date) {
        return dsl
                .select(CALENDAR.SERVICE_ID,
                        CALENDAR.MONDAY, CALENDAR.TUESDAY, CALENDAR.WEDNESDAY,
                        CALENDAR.THURSDAY, CALENDAR.FRIDAY, CALENDAR.SATURDAY, CALENDAR.SUNDAY,
                        CALENDAR.START_DATE, CALENDAR.END_DATE)
                .from(CALENDAR)
                .where(CALENDAR.START_DATE.le(date))
                .and(CALENDAR.END_DATE.ge(date))
                .fetch(record -> new ServiceCalendar(
                        record.get(CALENDAR.SERVICE_ID),
                        record.get(CALENDAR.MONDAY),
                        record.get(CALENDAR.TUESDAY),
                        record.get(CALENDAR.WEDNESDAY),
                        record.get(CALENDAR.THURSDAY),
                        record.get(CALENDAR.FRIDAY),
                        record.get(CALENDAR.SATURDAY),
                        record.get(CALENDAR.SUNDAY),
                        record.get(CALENDAR.START_DATE),
                        record.get(CALENDAR.END_DATE)
                ));
    }

    @Override
    public List<CalendarException> findExceptionsForDate(LocalDate date) {
        return dsl
                .select(CALENDAR_DATES.SERVICE_ID, CALENDAR_DATES.DATE, CALENDAR_DATES.EXCEPTION_TYPE)
                .from(CALENDAR_DATES)
                .where(CALENDAR_DATES.DATE.eq(date))
                .fetch(record -> new CalendarException(
                        record.get(CALENDAR_DATES.SERVICE_ID),
                        record.get(CALENDAR_DATES.DATE),
                        ExceptionType.fromCode(record.get(CALENDAR_DATES.EXCEPTION_TYPE))
                ));
    }

}
