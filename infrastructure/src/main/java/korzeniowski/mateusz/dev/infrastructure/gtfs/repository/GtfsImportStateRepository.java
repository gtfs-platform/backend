package korzeniowski.mateusz.dev.infrastructure.gtfs.repository;

import korzeniowski.mateusz.dev.infrastructure.gtfs.entity.GtfsImportStateEntity;

import java.util.Optional;

public interface GtfsImportStateRepository {
    Optional<GtfsImportStateEntity> findByFeedPath(String feedPath);

    void upsert(String feedPath, String etag, String lastModified);

}
