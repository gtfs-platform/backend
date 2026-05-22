package korzeniowski.mateusz.dev.infrastructure.gtfs.repository;

import korzeniowski.mateusz.dev.infrastructure.gtfs.GtfsImportState;

import java.util.Optional;

public interface GtfsImportStateRepository {
    Optional<GtfsImportState> findByFeedPath(String feedPath);

    void upsert(String feedPath, String etag, String lastModified);

}
