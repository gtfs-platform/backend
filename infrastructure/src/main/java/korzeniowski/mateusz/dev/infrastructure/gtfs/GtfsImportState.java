package korzeniowski.mateusz.dev.infrastructure.gtfs;

public record GtfsImportState(
        String etag,
        String lastModified
) {
}
