package korzeniowski.mateusz.dev.infrastructure.gtfs.repository;

import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class StopTimeRepository {
    private final DSLContext dsl;

}
