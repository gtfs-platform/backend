package korzeniowski.mateusz.dev.infrastructure.gtfs.repository;

import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.CalendarEntity;
import korzeniowski.mateusz.dev.infrastructure.gtfs.jooq.tables.records.CalendarRecord;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.jooq.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

import static korzeniowski.mateusz.dev.infrastructure.gtfs.jooq.Tables.CALENDAR;

@Repository
@RequiredArgsConstructor
public class CalendarRepository {
    private static final int BATCH_SIZE = 500;

    private final DSLContext dsl;

    public void saveAll(List<CalendarEntity> calendars) {
        for (int offset = 0; offset < calendars.size(); offset += BATCH_SIZE) {
            var chunk = calendars.subList(offset, Math.min(offset + BATCH_SIZE, calendars.size()));
            dsl.batch(chunk.stream().map(this::upsertQuery).toList()).execute();
        }
    }

    private Query upsertQuery(CalendarEntity calendar) {
        var record = toRecord(calendar);
        return dsl.insertInto(CALENDAR)
                .set(record)
                .onConflict(CALENDAR.SERVICE_ID)
                .doUpdate()
                .set(record);
    }

    private CalendarRecord toRecord(CalendarEntity calendar) {
        var record = new CalendarRecord();
        record.setServiceId(calendar.serviceId());
        record.setMonday(calendar.monday());
        record.setTuesday(calendar.tuesday());
        record.setWednesday(calendar.wednesday());
        record.setThursday(calendar.thursday());
        record.setFriday(calendar.friday());
        record.setSaturday(calendar.saturday());
        record.setSunday(calendar.sunday());
        record.setStartDate(calendar.startDate());
        record.setEndDate(calendar.endDate());
        return record;
    }
}
