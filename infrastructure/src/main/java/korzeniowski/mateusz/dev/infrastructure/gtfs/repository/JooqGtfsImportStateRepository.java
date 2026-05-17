package korzeniowski.mateusz.dev.infrastructure.gtfs.repository;

import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.GtfsImportStateEntity;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

import java.util.Optional;

import static korzeniowski.mateusz.dev.infrastructure.gtfs.jooq.Tables.GTFS_IMPORT_STATE;

@Repository
@RequiredArgsConstructor
public class JooqGtfsImportStateRepository implements GtfsImportStateRepository {
    private final DSLContext dsl;

    @Override
    public Optional<GtfsImportStateEntity> findByFeedPath(String feedPath) {
        return dsl.select(GTFS_IMPORT_STATE.ETAG, GTFS_IMPORT_STATE.LAST_MODIFIED)
                .from(GTFS_IMPORT_STATE)
                .where(GTFS_IMPORT_STATE.FEED_PATH.eq(feedPath))
                .fetchOptional(record -> new GtfsImportStateEntity(
                        record.get(GTFS_IMPORT_STATE.ETAG),
                        record.get(GTFS_IMPORT_STATE.LAST_MODIFIED)
                ));
    }

    @Override
    public void upsert(String feedPath, String etag, String lastModified) {
        dsl.insertInto(GTFS_IMPORT_STATE)
                .set(GTFS_IMPORT_STATE.FEED_PATH, feedPath)
                .set(GTFS_IMPORT_STATE.ETAG, etag)
                .set(GTFS_IMPORT_STATE.LAST_MODIFIED, lastModified)
                .onConflict(GTFS_IMPORT_STATE.FEED_PATH)
                .doUpdate()
                .set(GTFS_IMPORT_STATE.ETAG, etag)
                .set(GTFS_IMPORT_STATE.LAST_MODIFIED, lastModified)
                .execute();
    }

}
