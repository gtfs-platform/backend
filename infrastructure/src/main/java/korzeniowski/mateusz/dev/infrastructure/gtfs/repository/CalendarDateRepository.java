package korzeniowski.mateusz.dev.infrastructure.gtfs.repository;

import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.CalendarDateEntity;
import korzeniowski.mateusz.dev.infrastructure.gtfs.jooq.tables.records.CalendarDatesRecord;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.jooq.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

import static korzeniowski.mateusz.dev.infrastructure.gtfs.jooq.Tables.CALENDAR_DATES;

@Repository
@RequiredArgsConstructor
public class CalendarDateRepository {
    private static final int BATCH_SIZE = 500;

    private final DSLContext dsl;

    public void saveAll(List<CalendarDateEntity> calendarDates) {
        for (int offset = 0; offset < calendarDates.size(); offset += BATCH_SIZE) {
            var chunk = calendarDates.subList(offset, Math.min(offset + BATCH_SIZE, calendarDates.size()));
            dsl.batch(chunk.stream().map(this::upsertQuery).toList()).execute();
        }
    }

    private Query upsertQuery(CalendarDateEntity calendarDate) {
        var record = toRecord(calendarDate);
        return dsl.insertInto(CALENDAR_DATES)
                .set(record)
                .onConflict(CALENDAR_DATES.SERVICE_ID, CALENDAR_DATES.DATE)
                .doUpdate()
                .set(record);
    }

    private CalendarDatesRecord toRecord(CalendarDateEntity calendarDate) {
        var record = new CalendarDatesRecord();
        record.setServiceId(calendarDate.serviceId());
        record.setDate(calendarDate.date());
        record.setExceptionType(calendarDate.exceptionType());
        return record;
    }
}
