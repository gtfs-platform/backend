package korzeniowski.mateusz.dev.app.gtfsimport.state;

import korzeniowski.mateusz.dev.app.gtfsimport.state.GtfsImportState;

import java.util.Optional;

public interface GtfsImportStateRepository {
    Optional<GtfsImportState> findByFeedPath(String feedPath);

    void upsert(String feedPath, String etag, String lastModified);

}
