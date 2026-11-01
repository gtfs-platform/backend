package korzeniowski.mateusz.dev.app.gtfsimport.state;

import java.util.Optional;

public interface GtfsImportStateRepository {
    Optional<GtfsImportState> findByFeedPath(String feedPath);

    void upsert(String feedPath, String etag, String lastModified);

}
