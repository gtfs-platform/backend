package korzeniowski.mateusz.dev.infrastructure.gtfs.repository;

import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.AgencyEntity;
import korzeniowski.mateusz.dev.infrastructure.gtfs.jooq.tables.records.AgencyRecord;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.jooq.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

import static korzeniowski.mateusz.dev.infrastructure.gtfs.jooq.Tables.AGENCY;

@Repository
@RequiredArgsConstructor
public class AgencyRepository {
    private static final int BATCH_SIZE = 500;

    private final DSLContext dsl;

    public void saveAll(List<AgencyEntity> agencies) {
        for (int offset = 0; offset < agencies.size(); offset += BATCH_SIZE) {
            var chunk = agencies.subList(offset, Math.min(offset + BATCH_SIZE, agencies.size()));
            dsl.batch(chunk.stream().map(this::upsertQuery).toList()).execute();
        }
    }

    private Query upsertQuery(AgencyEntity agency) {
        var record = toRecord(agency);
        return dsl.insertInto(AGENCY)
                .set(record)
                .onConflict(AGENCY.AGENCY_ID)
                .doUpdate()
                .set(record);
    }

    private AgencyRecord toRecord(AgencyEntity agency) {
        var record = new AgencyRecord();
        record.setAgencyId(agency.agencyId());
        record.setAgencyName(agency.agencyName());
        record.setAgencyUrl(agency.agencyUrl());
        record.setAgencyTimezone(agency.agencyTimezone());
        record.setAgencyLang(agency.agencyLang());
        record.setAgencyPhone(agency.agencyPhone());
        record.setAgencyFareUrl(agency.agencyFareUrl());
        record.setAgencyEmail(agency.agencyEmail());
        return record;
    }
}
